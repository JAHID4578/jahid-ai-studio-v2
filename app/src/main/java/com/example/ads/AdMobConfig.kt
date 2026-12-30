package com.example.ads

/**
 * Centralized Google AdMob configuration.
 *
 * SAFETY:
 * - Official Google Mobile Ads TEST IDs are used by default during development.
 * - Live ad unit IDs are NEVER used unless [AdMobSettings.liveAdsEnabled] is explicitly
 *   enabled by an admin AND the configured ID passes strict AdMob format validation.
 * - No real/production AdMob IDs are hardcoded or invented in this codebase.
 */
object AdMobConfig {
    // Official Google Mobile Ads SDK Android TEST IDs
    const val TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"
    const val TEST_BANNER_UNIT_ID = "ca-app-pub-3940256099942544/9214589741"
    const val TEST_NATIVE_UNIT_ID = "ca-app-pub-3940256099942544/2247696110"
    const val TEST_INTERSTITIAL_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    const val TEST_REWARDED_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"

    private val APP_ID_REGEX = Regex("^ca-app-pub-[0-9]{16}~[0-9]{10}$")
    private val AD_UNIT_ID_REGEX = Regex("^ca-app-pub-[0-9]{16}/[0-9]{10}$")

    fun isValidAppId(id: String): Boolean = APP_ID_REGEX.matches(id.trim())

    fun isValidAdUnitId(id: String): Boolean = AD_UNIT_ID_REGEX.matches(id.trim())

    fun resolveAdUnitId(
        configuredId: String,
        fallbackTestId: String,
        liveAdsEnabled: Boolean,
    ): String {
        if (!liveAdsEnabled) return fallbackTestId
        val cleaned = configuredId.trim()
        return if (cleaned.isNotEmpty() && isValidAdUnitId(cleaned)) {
            cleaned
        } else {
            fallbackTestId
        }
    }
}

/**
 * Runtime AdMob settings synchronized from Firestore (`adConfig/main`) and
 * controlled from the Web Admin Panel.
 *
 * Defaults keep live advertising strictly DISABLED (`liveAdsEnabled = false`)
 * and use official Google TEST ad unit IDs.
 */
data class AdMobSettings(
    val liveAdsEnabled: Boolean = false,
    val adsMasterEnabled: Boolean = true,
    val adsInMaintenanceMode: Boolean = false,
    val bannerEnabled: Boolean = true,
    val nativeEnabled: Boolean = true,
    val interstitialEnabled: Boolean = true,
    val rewardedEnabled: Boolean = true,
    val bannerOnHome: Boolean = true,
    val bannerOnPrompts: Boolean = true,
    val nativeOnHome: Boolean = true,
    val nativeInPromptsGallery: Boolean = true,
    val interstitialOnGalleryOpen: Boolean = true,
    val interstitialOnProjectSave: Boolean = true,
    val interstitialCooldownSeconds: Int = 90,
    val interstitialMaxPerSession: Int = 4,
    val interstitialEveryNActions: Int = 3,
    val nativeEveryNItems: Int = 6,
    val admobAppId: String = "",
    val bannerAdUnitId: String = "",
    val nativeAdUnitId: String = "",
    val interstitialAdUnitId: String = "",
    val rewardedAdUnitId: String = "",
) {
    fun shouldShowAds(isMaintenanceMode: Boolean): Boolean {
        if (!adsMasterEnabled) return false
        if (isMaintenanceMode && !adsInMaintenanceMode) return false
        return true
    }

    fun effectiveBannerUnitId(): String = AdMobConfig.resolveAdUnitId(
        configuredId = bannerAdUnitId,
        fallbackTestId = AdMobConfig.TEST_BANNER_UNIT_ID,
        liveAdsEnabled = liveAdsEnabled,
    )

    fun effectiveNativeUnitId(): String = AdMobConfig.resolveAdUnitId(
        configuredId = nativeAdUnitId,
        fallbackTestId = AdMobConfig.TEST_NATIVE_UNIT_ID,
        liveAdsEnabled = liveAdsEnabled,
    )

    fun effectiveInterstitialUnitId(): String = AdMobConfig.resolveAdUnitId(
        configuredId = interstitialAdUnitId,
        fallbackTestId = AdMobConfig.TEST_INTERSTITIAL_UNIT_ID,
        liveAdsEnabled = liveAdsEnabled,
    )

    fun effectiveRewardedUnitId(): String = AdMobConfig.resolveAdUnitId(
        configuredId = rewardedAdUnitId,
        fallbackTestId = AdMobConfig.TEST_REWARDED_UNIT_ID,
        liveAdsEnabled = liveAdsEnabled,
    )

    val isUsingTestMode: Boolean
        get() = !liveAdsEnabled ||
            effectiveBannerUnitId() == AdMobConfig.TEST_BANNER_UNIT_ID ||
            effectiveNativeUnitId() == AdMobConfig.TEST_NATIVE_UNIT_ID ||
            effectiveInterstitialUnitId() == AdMobConfig.TEST_INTERSTITIAL_UNIT_ID ||
            effectiveRewardedUnitId() == AdMobConfig.TEST_REWARDED_UNIT_ID
}
