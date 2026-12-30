package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.vector.ImageVector
import com.squareup.moshi.JsonClass

enum class StudioToolId(val routeArg: String) {
    BG_REMOVER("bg_remover"),
    PHOTO_ENHANCER("photo_enhancer"),
    BG_CHANGER("bg_changer"),
    STYLE_EDITOR("style_editor"),
    PORTRAIT_RELIGHT("portrait_relight"),
    COLOR_GRADE("color_grade"),
    SHADOW_STUDIO("shadow_studio"),
    SMART_CROP("smart_crop");

    companion object {
        fun fromArg(arg: String?): StudioToolId =
            entries.firstOrNull { it.routeArg == arg } ?: STYLE_EDITOR
    }
}

data class StudioTool(
    val id: StudioToolId,
    val title: String,
    val shortDesc: String,
    val categoryLabel: String,
    val isFeatured: Boolean,
    val isPopular: Boolean,
    val badgeText: String?,
    val icon: ImageVector,
    @param:DrawableRes val previewRes: Int? = null,
    val keywords: List<String> = emptyList(),
)

enum class PromptAudience(val label: String, val routeArg: String) {
    BOYS("Boys Prompts", "boys"),
    GIRLS("Girls Prompts", "girls");

    companion object {
        fun fromArg(arg: String?): PromptAudience? =
            entries.firstOrNull { it.routeArg == arg }
    }
}

enum class PromptCategory(val label: String) {
    ALL("All"),
    CINEMATIC_PORTRAIT("Cinematic Portrait"),
    TRADITIONAL_LOOK("Traditional Look"),
    CASUAL_STYLE("Casual Style"),
    WEDDING("Wedding"),
    NATURE("Nature"),
    DSLR_PHOTOGRAPHY("DSLR Photography"),
    COUPLE_PORTRAIT("Couple Portrait"),
    FESTIVAL_LOOK("Festival Look");

    companion object {
        fun fromIdOrLabel(idOrLabel: String?): PromptCategory {
            if (idOrLabel.isNullOrBlank()) return ALL
            val normalized = idOrLabel.trim().lowercase().replace(" ", "_")
            return entries.firstOrNull {
                it.name.lowercase() == normalized || it.label.lowercase() == idOrLabel.trim().lowercase()
            } ?: ALL
        }
    }
}

data class PromptItem(
    val id: String,
    val title: String,
    val promptText: String,
    val audience: PromptAudience,
    val category: PromptCategory,
    val aspectRatio: String,
    val recommendedTool: StudioToolId,
    @param:DrawableRes val previewRes: Int,
    val accentStyleIndex: Int = 0,
    val keywords: List<String> = emptyList(),
    val imageUrl: String? = null,
    val categoryId: String = category.name.lowercase(),
    val categoryLabel: String = category.label,
    val featured: Boolean = false,
    val popular: Boolean = false,
    val sortOrder: Int = 0,
    val language: String = "en",
) {
    val imageModel: Any
        get() = if (!imageUrl.isNullOrBlank()) imageUrl else previewRes

    val displayCategoryLabel: String
        get() = categoryLabel.ifBlank { category.label }
}

data class SyncedCategory(
    val id: String,
    val label: String,
    val audience: String, // "boys" | "girls" | "both"
    val sortOrder: Int = 0,
)

data class SyncedSocialLink(
    val id: String,
    val platform: String,
    val label: String,
    val url: String,
    val sortOrder: Int = 0,
)

data class SyncedDeveloperProfile(
    val name: String = "",
    val title: String = "",
    val photoUrl: String = "",
    val bio: String = "",
    val appDescription: String = "",
)

data class SyncedBanner(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val badgeText: String = "",
    val imageUrl: String = "",
    val ctaLabel: String = "",
    val ctaTarget: String = "",
    val sortOrder: Int = 0,
)

data class SyncedAnnouncement(
    val id: String,
    val title: String,
    val message: String,
    val severity: String = "info",
)

data class SyncedAppSettings(
    val appName: String = "",
    val appLogoUrl: String = "",
    val appVersionDisplay: String = "",
    val appTagline: String = "",
    val defaultLanguage: String = "en",
    val allowUserLanguageSwitch: Boolean = true,
    val fontStyle: String = "space_grotesk",
    val fontScale: Float = 1f,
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
)

@JsonClass(generateAdapter = true)
data class StudioProject(
    val id: String,
    val title: String,
    val imageUri: String,
    val toolIdArg: String,
    val attachedPromptTitle: String? = null,
    val attachedPromptText: String? = null,
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val saturation: Float = 1f,
    val studioTint: Float = 0f,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

data class EditorAdjustments(
    val presetName: String = "Original",
    val brightness: Float = 0f,     // -0.35f .. +0.35f
    val contrast: Float = 1f,       // 0.65f .. 1.55f
    val saturation: Float = 1f,     // 0f .. 1.85f
    val studioTint: Float = 0f,     // 0f .. 0.35f purple studio glow wash
)

data class StylePreset(
    val id: String,
    val label: String,
    val adjustments: EditorAdjustments,
)
