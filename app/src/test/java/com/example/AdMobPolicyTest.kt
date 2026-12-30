package com.example

import com.example.ads.AdFrequencyController
import com.example.ads.AdMobConfig
import com.example.ads.AdMobSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdMobPolicyTest {

    @Test
    fun `defaults keep live ads disabled and use official Google test IDs`() {
        val settings = AdMobSettings()
        assertFalse(settings.liveAdsEnabled)
        assertTrue(settings.isUsingTestMode)
        assertEquals(AdMobConfig.TEST_BANNER_UNIT_ID, settings.effectiveBannerUnitId())
        assertEquals(AdMobConfig.TEST_NATIVE_UNIT_ID, settings.effectiveNativeUnitId())
        assertEquals(AdMobConfig.TEST_INTERSTITIAL_UNIT_ID, settings.effectiveInterstitialUnitId())
        assertEquals(AdMobConfig.TEST_REWARDED_UNIT_ID, settings.effectiveRewardedUnitId())
    }

    @Test
    fun `liveAdsEnabled false forces test IDs even when valid production IDs are present`() {
        val validProdUnit = "ca-app-pub-1234567890123456/1234567890"
        val settings = AdMobSettings(
            liveAdsEnabled = false,
            bannerAdUnitId = validProdUnit,
            nativeAdUnitId = validProdUnit,
            interstitialAdUnitId = validProdUnit,
            rewardedAdUnitId = validProdUnit,
        )
        assertTrue(settings.isUsingTestMode)
        assertEquals(AdMobConfig.TEST_BANNER_UNIT_ID, settings.effectiveBannerUnitId())
        assertEquals(AdMobConfig.TEST_NATIVE_UNIT_ID, settings.effectiveNativeUnitId())
        assertEquals(AdMobConfig.TEST_INTERSTITIAL_UNIT_ID, settings.effectiveInterstitialUnitId())
        assertEquals(AdMobConfig.TEST_REWARDED_UNIT_ID, settings.effectiveRewardedUnitId())
    }

    @Test
    fun `liveAdsEnabled true uses valid IDs and rejects malformed IDs back to test IDs`() {
        val validProdUnit = "ca-app-pub-1234567890123456/1234567890"
        val settings = AdMobSettings(
            liveAdsEnabled = true,
            bannerAdUnitId = validProdUnit,
            nativeAdUnitId = "invalid-unit-id",
            interstitialAdUnitId = "",
            rewardedAdUnitId = "ca-app-pub-123~456",
        )
        assertEquals(validProdUnit, settings.effectiveBannerUnitId())
        assertEquals(AdMobConfig.TEST_NATIVE_UNIT_ID, settings.effectiveNativeUnitId())
        assertEquals(AdMobConfig.TEST_INTERSTITIAL_UNIT_ID, settings.effectiveInterstitialUnitId())
        assertEquals(AdMobConfig.TEST_REWARDED_UNIT_ID, settings.effectiveRewardedUnitId())
        assertTrue(settings.isUsingTestMode)
        assertTrue(AdMobConfig.isValidAppId(AdMobConfig.TEST_APP_ID))
        assertFalse(AdMobConfig.isValidAppId("bad-app-id"))
    }

    @Test
    fun `maintenance mode hides ads unless explicitly allowed`() {
        val defaultCfg = AdMobSettings(adsMasterEnabled = true, adsInMaintenanceMode = false)
        assertTrue(defaultCfg.shouldShowAds(isMaintenanceMode = false))
        assertFalse(defaultCfg.shouldShowAds(isMaintenanceMode = true))

        val masterOff = AdMobSettings(adsMasterEnabled = false, adsInMaintenanceMode = true)
        assertFalse(masterOff.shouldShowAds(isMaintenanceMode = false))
        assertFalse(masterOff.shouldShowAds(isMaintenanceMode = true))
    }

    @Test
    fun `interstitial frequency controller enforces actions, cooldown, and session cap`() {
        val controller = AdFrequencyController()
        val settings = AdMobSettings(
            interstitialEnabled = true,
            interstitialCooldownSeconds = 60,
            interstitialMaxPerSession = 2,
            interstitialEveryNActions = 2,
        )

        controller.recordAction()
        assertFalse(controller.canShowInterstitial(settings, isMaintenanceMode = false, nowMillis = 1_000L))

        controller.recordAction()
        assertTrue(controller.canShowInterstitial(settings, isMaintenanceMode = false, nowMillis = 1_000L))
        controller.recordShown(1_000L)
        assertEquals(1, controller.getSessionShownCount())

        // Even after 2 more actions, cooldown blocks until 60s elapse
        controller.recordAction()
        controller.recordAction()
        assertFalse(controller.canShowInterstitial(settings, isMaintenanceMode = false, nowMillis = 30_000L))
        assertTrue(controller.canShowInterstitial(settings, isMaintenanceMode = false, nowMillis = 62_000L))
        controller.recordShown(62_000L)

        // Session cap reached (2/2)
        controller.recordAction()
        controller.recordAction()
        assertFalse(controller.canShowInterstitial(settings, isMaintenanceMode = false, nowMillis = 200_000L))
    }
}
