package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages preloading and safe policy-compliant display of Interstitial and Rewarded ads.
 * Automatically reloads after dismissal and swallows network/no-fill errors without crashing.
 */
class StudioAdManager(
    private val appContext: Context,
    private val frequencyController: AdFrequencyController = AdFrequencyController(),
) {
    private var interstitialAd: InterstitialAd? = null
    private var interstitialUnitId: String = ""
    private var isLoadingInterstitial: Boolean = false

    private var rewardedAd: RewardedAd? = null
    private var rewardedUnitId: String = ""
    private var isLoadingRewarded: Boolean = false

    private val _isRewardedReady = MutableStateFlow(false)
    val isRewardedReady: StateFlow<Boolean> = _isRewardedReady.asStateFlow()

    fun preloadIfEligible(
        settings: AdMobSettings,
        canRequestAds: Boolean,
        isMaintenanceMode: Boolean,
    ) {
        if (!canRequestAds || !settings.shouldShowAds(isMaintenanceMode)) return

        if (settings.interstitialEnabled) {
            loadInterstitial(settings.effectiveInterstitialUnitId())
        }
        if (settings.rewardedEnabled) {
            loadRewarded(settings.effectiveRewardedUnitId())
        }
    }

    private fun loadInterstitial(unitId: String) {
        if (isLoadingInterstitial) return
        if (interstitialAd != null && interstitialUnitId == unitId) return
        isLoadingInterstitial = true
        interstitialUnitId = unitId

        runCatching {
            InterstitialAd.load(
                appContext,
                unitId,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        isLoadingInterstitial = false
                        interstitialAd = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoadingInterstitial = false
                        interstitialAd = null
                        Log.w(TAG, "Interstitial failed to load (${error.code}): ${error.message}")
                    }
                },
            )
        }.onFailure { error ->
            isLoadingInterstitial = false
            Log.w(TAG, "Interstitial load skipped: ${error.message}")
        }
    }

    private fun loadRewarded(unitId: String) {
        if (isLoadingRewarded) return
        if (rewardedAd != null && rewardedUnitId == unitId) return
        isLoadingRewarded = true
        rewardedUnitId = unitId

        runCatching {
            RewardedAd.load(
                appContext,
                unitId,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        isLoadingRewarded = false
                        rewardedAd = ad
                        _isRewardedReady.value = true
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoadingRewarded = false
                        rewardedAd = null
                        _isRewardedReady.value = false
                        Log.w(TAG, "Rewarded failed to load (${error.code}): ${error.message}")
                    }
                },
            )
        }.onFailure { error ->
            isLoadingRewarded = false
            _isRewardedReady.value = false
            Log.w(TAG, "Rewarded load skipped: ${error.message}")
        }
    }

    /**
     * Records a natural transition action and shows an interstitial ad only if
     * enabled, consented, ready, and permitted by cooldown/session caps.
     */
    fun onNaturalTransition(
        activity: Activity?,
        settings: AdMobSettings,
        placementEnabled: Boolean,
        canRequestAds: Boolean,
        isMaintenanceMode: Boolean,
        onAfterAd: () -> Unit = {},
    ) {
        if (!placementEnabled || !canRequestAds || activity == null) {
            onAfterAd()
            return
        }
        frequencyController.recordAction()
        val now = System.currentTimeMillis()
        val ad = interstitialAd
        if (ad == null || !frequencyController.canShowInterstitial(settings, isMaintenanceMode, now)) {
            if (settings.interstitialEnabled && settings.shouldShowAds(isMaintenanceMode)) {
                loadInterstitial(settings.effectiveInterstitialUnitId())
            }
            onAfterAd()
            return
        }

        val unitId = settings.effectiveInterstitialUnitId()
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                loadInterstitial(unitId)
                onAfterAd()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                Log.w(TAG, "Interstitial failed to show: ${adError.message}")
                interstitialAd = null
                loadInterstitial(unitId)
                onAfterAd()
            }

            override fun onAdShowedFullScreenContent() {
                frequencyController.recordShown(System.currentTimeMillis())
            }
        }
        runCatching {
            ad.show(activity)
        }.onFailure { error ->
            Log.w(TAG, "Interstitial show failed: ${error.message}")
            interstitialAd = null
            onAfterAd()
        }
    }

    /**
     * Shows an optional Rewarded Video ad only after explicit user opt-in.
     */
    fun showRewardedAd(
        activity: Activity?,
        settings: AdMobSettings,
        canRequestAds: Boolean,
        isMaintenanceMode: Boolean,
        onRewardEarned: () -> Unit,
        onUnavailable: () -> Unit,
    ) {
        if (activity == null || !canRequestAds || !settings.shouldShowAds(isMaintenanceMode) || !settings.rewardedEnabled) {
            onUnavailable()
            return
        }
        val ad = rewardedAd
        val unitId = settings.effectiveRewardedUnitId()
        if (ad == null) {
            loadRewarded(unitId)
            onUnavailable()
            return
        }

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                _isRewardedReady.value = false
                loadRewarded(unitId)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                Log.w(TAG, "Rewarded failed to show: ${adError.message}")
                rewardedAd = null
                _isRewardedReady.value = false
                loadRewarded(unitId)
                onUnavailable()
            }
        }

        runCatching {
            ad.show(activity) {
                onRewardEarned()
            }
        }.onFailure { error ->
            Log.w(TAG, "Rewarded show failed: ${error.message}")
            rewardedAd = null
            _isRewardedReady.value = false
            onUnavailable()
        }
    }

    fun release() {
        interstitialAd = null
        rewardedAd = null
        _isRewardedReady.value = false
    }

    companion object {
        private const val TAG = "StudioAdManager"
    }
}
