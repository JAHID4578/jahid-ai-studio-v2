package com.example.data.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FirestorePromptDoc(
    @DocumentId val id: String = "",
    val title: String = "",
    val promptText: String = "",
    val audience: String = "boys",
    val categoryId: String = "cinematic_portrait",
    val categoryLabel: String = "Cinematic Portrait",
    val language: String = "en",
    val aspectRatio: String = "3:4",
    val recommendedTool: String = "style_editor",
    val imageUrl: String = "",
    val accentStyleIndex: Int = 0,
    val keywords: List<String> = emptyList(),
    val sortOrder: Int = 0,
    val published: Boolean = true,
    val featured: Boolean = false,
    val popular: Boolean = false,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreCategoryDoc(
    @DocumentId val id: String = "",
    val label: String = "",
    val audience: String = "both",
    val sortOrder: Int = 0,
    val enabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreSocialLinkDoc(
    @DocumentId val id: String = "",
    val platform: String = "custom",
    val label: String = "",
    val url: String = "",
    val enabled: Boolean = true,
    val sortOrder: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreDeveloperProfileDoc(
    @DocumentId val id: String = "main",
    val name: String = "",
    val title: String = "",
    val photoUrl: String = "",
    val bio: String = "",
    val appDescription: String = "",
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreAppSettingsDoc(
    @DocumentId val id: String = "main",
    val appName: String = "Jahid AI Studio",
    val appLogoUrl: String = "",
    val appVersionDisplay: String = "",
    val appTagline: String = "",
    val defaultLanguage: String = "en",
    val allowUserLanguageSwitch: Boolean = true,
    val fontStyle: String = "space_grotesk",
    val fontScale: Double = 1.0,
    val homeHeading: String = "",
    val homeSubtitle: String = "",
    val promptsHubTitle: String = "",
    val promptsHubSubtitle: String = "",
    val boysSectionTitle: String = "",
    val girlsSectionTitle: String = "",
    val maintenanceMode: Boolean = false,
    val maintenanceMessage: String = "",
    val announcementEnabled: Boolean = false,
    val announcementText: String = "",
    val featuredSectionEnabled: Boolean = true,
    val supportInfo: String = "",
    val privacyPolicyUrl: String = "",
    val privacyPolicyText: String = "",
    val aboutAppText: String = "",
    val toolBgRemoverEnabled: Boolean = true,
    val toolPhotoEnhancerEnabled: Boolean = true,
    val toolBgChangerEnabled: Boolean = true,
    val toolStyleEditorEnabled: Boolean = true,
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreBannerDoc(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val badgeText: String = "",
    val imageUrl: String = "",
    val ctaLabel: String = "",
    val ctaTarget: String = "",
    val sortOrder: Int = 0,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreAnnouncementDoc(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val severity: String = "info",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreUserDoc(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val role: String = "user",
    val active: Boolean = true,
    val blocked: Boolean = false,
    val blockReason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val lastSeenAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreAdConfigDoc(
    @DocumentId val id: String = "main",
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
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)
