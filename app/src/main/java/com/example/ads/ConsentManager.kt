package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.MobileAds
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Manages Google User Messaging Platform (UMP) consent gathering and
 * one-time initialization of the Google Mobile Ads SDK.
 */
class ConsentManager(private val appContext: Context) {

    private val consentInformation: ConsentInformation =
        UserMessagingPlatform.getConsentInformation(appContext)
    private val isMobileAdsInitializeCalled = AtomicBoolean(false)
    private val initScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _canRequestAds = MutableStateFlow(false)
    val canRequestAds: StateFlow<Boolean> = _canRequestAds.asStateFlow()

    private val _isPrivacyOptionsRequired = MutableStateFlow(false)
    val isPrivacyOptionsRequired: StateFlow<Boolean> = _isPrivacyOptionsRequired.asStateFlow()

    init {
        refreshFlags()
    }

    fun requestConsentInfo(
        activity: Activity,
        onReadyForAds: () -> Unit = {},
    ) {
        val params = ConsentRequestParameters.Builder()
            .setTagForUnderAgeOfConsent(false)
            .build()

        runCatching {
            consentInformation.requestConsentInfoUpdate(
                activity,
                params,
                {
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { loadError ->
                        if (loadError != null) {
                            Log.w(TAG, "Consent form error (${loadError.errorCode}): ${loadError.message}")
                        }
                        refreshFlags()
                        if (_canRequestAds.value) {
                            initializeMobileAdsSdk(onReadyForAds)
                        }
                    }
                },
                { requestError ->
                    Log.w(TAG, "Consent update error (${requestError.errorCode}): ${requestError.message}")
                    refreshFlags()
                    if (_canRequestAds.value) {
                        initializeMobileAdsSdk(onReadyForAds)
                    }
                },
            )
        }.onFailure { error ->
            Log.w(TAG, "UMP consent check skipped: ${error.message}")
            refreshFlags()
        }

        // Also allow initialization immediately if prior session already obtained consent
        if (_canRequestAds.value) {
            initializeMobileAdsSdk(onReadyForAds)
        }
    }

    fun showPrivacyOptionsForm(
        activity: Activity,
        onDismissed: (Boolean) -> Unit,
    ) {
        runCatching {
            UserMessagingPlatform.showPrivacyOptionsForm(activity) { formError ->
                if (formError != null) {
                    Log.w(TAG, "Privacy options form error (${formError.errorCode}): ${formError.message}")
                }
                refreshFlags()
                if (_canRequestAds.value) {
                    initializeMobileAdsSdk {}
                }
                onDismissed(formError == null)
            }
        }.onFailure { error ->
            Log.w(TAG, "Could not show privacy options form: ${error.message}")
            onDismissed(false)
        }
    }

    private fun refreshFlags() {
        val canReq = runCatching { consentInformation.canRequestAds() }.getOrDefault(false)
        val privacyRequired = runCatching {
            consentInformation.privacyOptionsRequirementStatus ==
                ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        }.getOrDefault(false)
        _canRequestAds.value = canReq
        _isPrivacyOptionsRequired.value = privacyRequired
    }

    private fun initializeMobileAdsSdk(onInitialized: () -> Unit) {
        if (isMobileAdsInitializeCalled.getAndSet(true)) {
            onInitialized()
            return
        }
        initScope.launch {
            runCatching {
                MobileAds.initialize(appContext) {
                    Log.d(TAG, "Google Mobile Ads SDK initialized (test mode safeguarded)")
                    onInitialized()
                }
            }.onFailure { error ->
                isMobileAdsInitializeCalled.set(false)
                Log.w(TAG, "MobileAds.initialize failed: ${error.message}")
            }
        }
    }

    companion object {
        private const val TAG = "StudioConsentManager"
    }
}
