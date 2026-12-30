package com.example.ads

/**
 * Pure Kotlin frequency cap controller for interstitial ads.
 * Enforces cooldown interval, per-session maximum cap, and action interval.
 */
class AdFrequencyController(
    private var sessionShownCount: Int = 0,
    private var lastShownAtMillis: Long = 0L,
    private var actionCountSinceLastAd: Int = 0,
) {
    fun recordAction() {
        actionCountSinceLastAd += 1
    }

    fun canShowInterstitial(
        settings: AdMobSettings,
        isMaintenanceMode: Boolean,
        nowMillis: Long,
    ): Boolean {
        if (!settings.shouldShowAds(isMaintenanceMode)) return false
        if (!settings.interstitialEnabled) return false

        val maxPerSession = settings.interstitialMaxPerSession.coerceIn(1, 20)
        if (sessionShownCount >= maxPerSession) return false

        val requiredActions = settings.interstitialEveryNActions.coerceIn(1, 20)
        if (actionCountSinceLastAd < requiredActions) return false

        val cooldownMillis = settings.interstitialCooldownSeconds.coerceIn(30, 3600) * 1000L
        if (lastShownAtMillis > 0L && (nowMillis - lastShownAtMillis) < cooldownMillis) {
            return false
        }

        return true
    }

    fun recordShown(nowMillis: Long) {
        sessionShownCount += 1
        lastShownAtMillis = nowMillis
        actionCountSinceLastAd = 0
    }

    fun resetSession() {
        sessionShownCount = 0
        lastShownAtMillis = 0L
        actionCountSinceLastAd = 0
    }

    fun getSessionShownCount(): Int = sessionShownCount
    fun getActionCountSinceLastAd(): Int = actionCountSinceLastAd
}
