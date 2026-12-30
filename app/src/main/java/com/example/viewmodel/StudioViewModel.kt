package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.config.AppStrings
import com.example.config.LocalizedCopy
import com.example.ads.AdMobSettings
import com.example.data.firebase.FirestoreAdConfigDoc
import com.example.data.firebase.FirestoreAnnouncementDoc
import com.example.data.firebase.FirestoreAppSettingsDoc
import com.example.data.firebase.FirestoreBannerDoc
import com.example.data.firebase.FirestoreCategoryDoc
import com.example.data.firebase.FirestoreDeveloperProfileDoc
import com.example.data.firebase.FirestorePromptDoc
import com.example.data.firebase.FirestoreSocialLinkDoc
import com.example.data.firebase.StudioFirestoreRepository
import com.example.data.firebase.UserAccessStatus
import com.example.data.model.EditorAdjustments
import com.example.data.model.PromptAudience
import com.example.data.model.PromptCategory
import com.example.data.model.PromptItem
import com.example.data.model.StudioProject
import com.example.data.model.StudioTool
import com.example.data.model.StudioToolId
import com.example.data.model.StylePreset
import com.example.data.model.SyncedAnnouncement
import com.example.data.model.SyncedAppSettings
import com.example.data.model.SyncedBanner
import com.example.data.model.SyncedCategory
import com.example.data.model.SyncedDeveloperProfile
import com.example.data.model.SyncedSocialLink
import com.example.data.preferences.StudioPreferencesRepository
import com.example.data.repository.StudioCatalog
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private data class CloudSyncState(
    val cloudPrompts: List<PromptItem> = emptyList(),
    val cloudCategories: List<SyncedCategory> = emptyList(),
    val socialLinks: List<SyncedSocialLink> = emptyList(),
    val developerProfile: SyncedDeveloperProfile? = null,
    val appSettings: SyncedAppSettings? = null,
    val banners: List<SyncedBanner> = emptyList(),
    val announcements: List<SyncedAnnouncement> = emptyList(),
    val userStatus: UserAccessStatus = UserAccessStatus(),
    val adConfig: AdMobSettings = AdMobSettings(),
    val isSynced: Boolean = false,
)

data class StudioUiState(
    val isLoading: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.NIGHT,
    val favoritePromptIds: Set<String> = emptySet(),
    val projects: List<StudioProject> = emptyList(),
    val developerPhotoUri: String? = null,
    val homeSearchQuery: String = "",
    val promptSearchQuery: String = "",
    val selectedPromptAudience: PromptAudience? = null,
    val selectedPromptCategory: PromptCategory = PromptCategory.ALL,
    val selectedCategoryFilterId: String = "all",
    val showFavoritesOnly: Boolean = false,
    val selectedToolId: StudioToolId = StudioToolId.STYLE_EDITOR,
    val activeProjectId: String? = null,
    val activePhotoUri: String? = null,
    val activeProjectTitle: String = "",
    val attachedPrompt: PromptItem? = null,
    val adjustments: EditorAdjustments = EditorAdjustments(),
    val defaultAspectRatio: String = "4:5",
    val showStudioGrid: Boolean = true,
    val allTools: List<StudioTool> = StudioCatalog.allTools,
    val featuredTools: List<StudioTool> = StudioCatalog.featuredTools,
    val popularTools: List<StudioTool> = StudioCatalog.popularTools,
    val allPrompts: List<PromptItem> = StudioCatalog.curatedPrompts,
    val snackbarMessage: String? = null,
    val dynamicCategories: List<SyncedCategory> = emptyList(),
    val socialLinks: List<SyncedSocialLink> = emptyList(),
    val developerProfile: SyncedDeveloperProfile? = null,
    val appSettings: SyncedAppSettings? = null,
    val banners: List<SyncedBanner> = emptyList(),
    val announcements: List<SyncedAnnouncement> = emptyList(),
    val cloudSyncActive: Boolean = false,
    val signedInEmail: String? = null,
    val signedInName: String? = null,
    val userAccessStatus: UserAccessStatus = UserAccessStatus(),
    val languageOverride: String? = null,
    val adConfig: AdMobSettings = AdMobSettings(),
    val rewardedPresetsUnlocked: Boolean = false,
) {
    val activeLanguage: String
        get() {
            val allowSwitch = appSettings?.allowUserLanguageSwitch != false
            val defaultLang = appSettings?.defaultLanguage?.takeIf { it == "en" || it == "bn" } ?: "en"
            return if (allowSwitch && (languageOverride == "en" || languageOverride == "bn")) {
                languageOverride
            } else {
                defaultLang
            }
        }

    val activeFontStyle: String
        get() = appSettings?.fontStyle?.takeIf { it.isNotBlank() } ?: "space_grotesk"

    val activeFontScale: Float
        get() = (appSettings?.fontScale ?: 1f).coerceIn(0.8f, 1.35f)

    val copy: LocalizedCopy
        get() = AppStrings.forLanguage(activeLanguage)

    val userAccountActive: Boolean
        get() = userAccessStatus.allowed

    val favoritePrompts: List<PromptItem>
        get() = allPrompts.filter { favoritePromptIds.contains(it.id) }

    val featuredPrompts: List<PromptItem>
        get() = allPrompts.filter { it.featured }

    val popularPrompts: List<PromptItem>
        get() = allPrompts.filter { it.popular }

    val boysPromptCount: Int
        get() = allPrompts.count { it.audience == PromptAudience.BOYS }

    val girlsPromptCount: Int
        get() = allPrompts.count { it.audience == PromptAudience.GIRLS }

    val effectivePrivacyPolicyUrl: String
        get() = appSettings?.privacyPolicyUrl?.takeIf { it.isNotBlank() } ?: ""

    val homeFilteredTools: List<StudioTool>
        get() {
            val q = homeSearchQuery.trim().lowercase()
            if (q.isEmpty()) return emptyList()
            return allTools.filter { tool ->
                tool.title.lowercase().contains(q) ||
                    tool.shortDesc.lowercase().contains(q) ||
                    tool.categoryLabel.lowercase().contains(q) ||
                    tool.keywords.any { it.contains(q) }
            }
        }

    val homeFilteredPrompts: List<PromptItem>
        get() {
            val q = homeSearchQuery.trim().lowercase()
            if (q.isEmpty()) return emptyList()
            return allPrompts.filter { prompt ->
                prompt.title.lowercase().contains(q) ||
                    prompt.promptText.lowercase().contains(q) ||
                    prompt.displayCategoryLabel.lowercase().contains(q) ||
                    prompt.audience.label.lowercase().contains(q) ||
                    prompt.keywords.any { it.contains(q) }
            }
        }

    val homeFilteredProjects: List<StudioProject>
        get() {
            val q = homeSearchQuery.trim().lowercase()
            if (q.isEmpty()) return emptyList()
            return projects.filter { project ->
                project.title.lowercase().contains(q) ||
                    (project.attachedPromptTitle?.lowercase()?.contains(q) == true)
            }
        }

    val filteredLibraryPrompts: List<PromptItem>
        get() {
            val q = promptSearchQuery.trim().lowercase()
            return allPrompts.filter { prompt ->
                val matchesAudience = selectedPromptAudience == null ||
                    prompt.audience == selectedPromptAudience
                val matchesEnumCategory = selectedPromptCategory == PromptCategory.ALL ||
                    prompt.category == selectedPromptCategory
                val matchesDynamicCategory = selectedCategoryFilterId == "all" ||
                    prompt.categoryId.equals(selectedCategoryFilterId, ignoreCase = true) ||
                    prompt.displayCategoryLabel.equals(selectedCategoryFilterId, ignoreCase = true)
                val matchesFav = !showFavoritesOnly || favoritePromptIds.contains(prompt.id)
                val matchesQuery = q.isEmpty() ||
                    prompt.title.lowercase().contains(q) ||
                    prompt.promptText.lowercase().contains(q) ||
                    prompt.displayCategoryLabel.lowercase().contains(q) ||
                    prompt.keywords.any { it.contains(q) }
                matchesAudience && matchesEnumCategory && matchesDynamicCategory && matchesFav && matchesQuery
            }
        }

    fun categoryChipsFor(audience: PromptAudience): List<SyncedCategory> {
        if (dynamicCategories.isNotEmpty()) {
            return dynamicCategories.filter {
                it.audience.equals("both", ignoreCase = true) ||
                    it.audience.equals(audience.routeArg, ignoreCase = true)
            }
        }
        return PromptCategory.entries
            .filter { it != PromptCategory.ALL }
            .mapIndexed { idx, cat ->
                SyncedCategory(
                    id = cat.name.lowercase(),
                    label = cat.label,
                    audience = "both",
                    sortOrder = idx,
                )
            }
    }
}

private data class LocalEditorState(
    val homeSearchQuery: String = "",
    val promptSearchQuery: String = "",
    val selectedPromptAudience: PromptAudience? = null,
    val selectedPromptCategory: PromptCategory = PromptCategory.ALL,
    val selectedCategoryFilterId: String = "all",
    val showFavoritesOnly: Boolean = false,
    val selectedToolId: StudioToolId = StudioToolId.STYLE_EDITOR,
    val activeProjectId: String? = null,
    val activePhotoUri: String? = null,
    val activeProjectTitle: String = "",
    val attachedPrompt: PromptItem? = null,
    val adjustments: EditorAdjustments = EditorAdjustments(),
    val snackbarMessage: String? = null,
    val rewardedPresetsUnlocked: Boolean = false,
)

class StudioViewModel(
    private val preferencesRepository: StudioPreferencesRepository,
    private val firestoreRepository: StudioFirestoreRepository? = null,
    private val signedInUid: String? = null,
    private val signedInEmail: String? = null,
    private val signedInName: String? = null,
) : ViewModel() {

    private val localState = MutableStateFlow(LocalEditorState())

    private val cloudContentFlow: Flow<CloudSyncState> = if (firestoreRepository != null) {
        val statusFlow = if (!signedInUid.isNullOrBlank()) {
            firestoreRepository.observeCurrentUserStatus(signedInUid)
        } else {
            flowOf(UserAccessStatus())
        }

        val groupA = combine(
            firestoreRepository.observePublishedPrompts(),
            firestoreRepository.observeEnabledCategories(),
            firestoreRepository.observeEnabledSocialLinks(),
            firestoreRepository.observeDeveloperProfile(),
        ) { prompts, categories, socialLinks, devProfile ->
            TupleA(prompts, categories, socialLinks, devProfile)
        }

        val groupB = combine(
            firestoreRepository.observeAppSettings(),
            firestoreRepository.observeActiveBanners(),
            firestoreRepository.observeActiveAnnouncements(),
            statusFlow,
            firestoreRepository.observeAdConfig(),
        ) { settings, banners, announcements, status, adCfg ->
            TupleB(settings, banners, announcements, status, adCfg)
        }

        combine(groupA, groupB) { a, b ->
            CloudSyncState(
                cloudPrompts = a.prompts.map { it.toPromptItem() },
                cloudCategories = a.categories.map { it.toSyncedCategory() },
                socialLinks = a.socialLinks.map { it.toSyncedSocialLink() },
                developerProfile = a.devProfile?.toSyncedDeveloperProfile(),
                appSettings = b.settings?.toSyncedSettings(),
                banners = b.banners.map { it.toSyncedBanner() },
                announcements = b.announcements.map { it.toSyncedAnnouncement() },
                userStatus = b.status,
                adConfig = b.adConfig?.toAdMobSettings() ?: AdMobSettings(),
                isSynced = true,
            )
        }
    } else {
        flowOf(CloudSyncState(isSynced = false))
    }

    val uiState: StateFlow<StudioUiState> = combine(
        preferencesRepository.preferencesFlow,
        localState,
        cloudContentFlow,
    ) { prefs, local, cloud ->
        val settings = cloud.appSettings
        val enabledAllTools = StudioCatalog.allTools.filter { tool ->
            when (tool.id) {
                StudioToolId.BG_REMOVER -> settings?.toolBgRemoverEnabled ?: true
                StudioToolId.PHOTO_ENHANCER -> settings?.toolPhotoEnhancerEnabled ?: true
                StudioToolId.BG_CHANGER -> settings?.toolBgChangerEnabled ?: true
                StudioToolId.STYLE_EDITOR -> settings?.toolStyleEditorEnabled ?: true
                else -> true
            }
        }
        val activePrompts = if (cloud.cloudPrompts.isNotEmpty()) {
            cloud.cloudPrompts
        } else {
            StudioCatalog.curatedPrompts
        }

        StudioUiState(
            isLoading = false,
            themeMode = prefs.themeMode,
            favoritePromptIds = prefs.favoritePromptIds,
            projects = prefs.projects,
            developerPhotoUri = prefs.developerPhotoUri,
            homeSearchQuery = local.homeSearchQuery,
            promptSearchQuery = local.promptSearchQuery,
            selectedPromptAudience = local.selectedPromptAudience,
            selectedPromptCategory = local.selectedPromptCategory,
            selectedCategoryFilterId = local.selectedCategoryFilterId,
            showFavoritesOnly = local.showFavoritesOnly,
            selectedToolId = local.selectedToolId,
            activeProjectId = local.activeProjectId,
            activePhotoUri = local.activePhotoUri,
            activeProjectTitle = local.activeProjectTitle,
            attachedPrompt = local.attachedPrompt,
            adjustments = local.adjustments,
            defaultAspectRatio = prefs.defaultAspectRatio,
            showStudioGrid = prefs.showStudioGrid,
            allTools = enabledAllTools,
            featuredTools = enabledAllTools.filter { it.isFeatured },
            popularTools = enabledAllTools.filter { it.isPopular },
            allPrompts = activePrompts,
            snackbarMessage = local.snackbarMessage,
            dynamicCategories = cloud.cloudCategories,
            socialLinks = cloud.socialLinks,
            developerProfile = cloud.developerProfile,
            appSettings = settings,
            banners = cloud.banners,
            announcements = cloud.announcements,
            cloudSyncActive = cloud.isSynced,
            signedInEmail = signedInEmail,
            signedInName = signedInName,
            userAccessStatus = cloud.userStatus,
            languageOverride = prefs.languageOverride,
            adConfig = cloud.adConfig,
            rewardedPresetsUnlocked = local.rewardedPresetsUnlocked,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StudioUiState(isLoading = true),
    )

    fun setThemeMode(mode: ThemeMode, confirmationMessage: String? = null) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
            if (!confirmationMessage.isNullOrBlank()) {
                localState.update { it.copy(snackbarMessage = confirmationMessage) }
            }
        }
    }

    fun setLanguageOverride(lang: String?, confirmationMessage: String? = null) {
        viewModelScope.launch {
            preferencesRepository.setLanguageOverride(lang)
            if (!confirmationMessage.isNullOrBlank()) {
                localState.update { it.copy(snackbarMessage = confirmationMessage) }
            }
        }
    }

    fun updateHomeSearch(query: String) {
        localState.update { it.copy(homeSearchQuery = query) }
    }

    fun updatePromptSearch(query: String) {
        localState.update { it.copy(promptSearchQuery = query) }
    }

    fun openPromptHub() {
        localState.update {
            it.copy(
                selectedPromptAudience = null,
                promptSearchQuery = "",
                selectedPromptCategory = PromptCategory.ALL,
                selectedCategoryFilterId = "all",
                showFavoritesOnly = false,
            )
        }
    }

    fun openPromptGallery(
        audience: PromptAudience,
        category: PromptCategory = PromptCategory.ALL,
        favoritesOnly: Boolean = false,
    ) {
        localState.update {
            it.copy(
                selectedPromptAudience = audience,
                selectedPromptCategory = category,
                selectedCategoryFilterId = if (category == PromptCategory.ALL) "all" else category.name.lowercase(),
                showFavoritesOnly = favoritesOnly,
                promptSearchQuery = "",
            )
        }
    }

    fun selectPromptCategory(category: PromptCategory) {
        localState.update {
            it.copy(
                selectedPromptCategory = category,
                selectedCategoryFilterId = if (category == PromptCategory.ALL) "all" else category.name.lowercase(),
            )
        }
    }

    fun selectCategoryFilterId(categoryId: String) {
        localState.update {
            it.copy(
                selectedCategoryFilterId = categoryId,
                selectedPromptCategory = PromptCategory.ALL,
            )
        }
    }

    fun setShowFavoritesOnly(enabled: Boolean) {
        localState.update { it.copy(showFavoritesOnly = enabled) }
    }

    fun toggleFavoritePrompt(promptId: String) {
        viewModelScope.launch {
            preferencesRepository.toggleFavoritePrompt(promptId)
        }
    }

    fun setDeveloperPhotoUri(uriString: String?, message: String? = null) {
        viewModelScope.launch {
            preferencesRepository.setDeveloperPhotoUri(uriString)
            if (!message.isNullOrBlank()) {
                localState.update { it.copy(snackbarMessage = message) }
            }
        }
    }

    fun selectTool(toolId: StudioToolId) {
        localState.update { it.copy(selectedToolId = toolId) }
    }

    fun attachPromptForEditor(prompt: PromptItem) {
        localState.update {
            it.copy(
                attachedPrompt = prompt,
                selectedToolId = prompt.recommendedTool,
            )
        }
    }

    fun clearAttachedPrompt() {
        localState.update { it.copy(attachedPrompt = null) }
    }

    fun onPhotoPicked(uriString: String, defaultTitle: String = "") {
        val tool = StudioCatalog.toolById(localState.value.selectedToolId)
        val projectTitle = defaultTitle.ifBlank { "${tool.title} Project" }
        val newId = UUID.randomUUID().toString()
        localState.update {
            it.copy(
                activeProjectId = newId,
                activePhotoUri = uriString,
                activeProjectTitle = projectTitle,
                adjustments = EditorAdjustments(),
            )
        }
        viewModelScope.launch {
            preferencesRepository.saveProject(
                StudioProject(
                    id = newId,
                    title = projectTitle,
                    imageUri = uriString,
                    toolIdArg = tool.id.routeArg,
                    attachedPromptTitle = localState.value.attachedPrompt?.title,
                    attachedPromptText = localState.value.attachedPrompt?.promptText,
                    createdAtMillis = System.currentTimeMillis(),
                )
            )
        }
    }

    fun openProject(project: StudioProject) {
        val matchingPrompt = uiState.value.allPrompts.firstOrNull {
            it.title == project.attachedPromptTitle
        }
        localState.update {
            it.copy(
                activeProjectId = project.id,
                activePhotoUri = project.imageUri,
                activeProjectTitle = project.title,
                selectedToolId = StudioToolId.fromArg(project.toolIdArg),
                attachedPrompt = matchingPrompt,
                adjustments = EditorAdjustments(
                    presetName = "Custom",
                    brightness = project.brightness,
                    contrast = project.contrast,
                    saturation = project.saturation,
                    studioTint = project.studioTint,
                ),
            )
        }
    }

    fun applyStylePreset(preset: StylePreset) {
        localState.update { it.copy(adjustments = preset.adjustments) }
    }

    fun updateBrightness(value: Float) {
        localState.update {
            it.copy(adjustments = it.adjustments.copy(presetName = "Custom", brightness = value))
        }
    }

    fun updateContrast(value: Float) {
        localState.update {
            it.copy(adjustments = it.adjustments.copy(presetName = "Custom", contrast = value))
        }
    }

    fun updateSaturation(value: Float) {
        localState.update {
            it.copy(adjustments = it.adjustments.copy(presetName = "Custom", saturation = value))
        }
    }

    fun updateStudioTint(value: Float) {
        localState.update {
            it.copy(adjustments = it.adjustments.copy(presetName = "Custom", studioTint = value))
        }
    }

    fun resetAdjustments() {
        localState.update { it.copy(adjustments = EditorAdjustments()) }
    }

    fun saveCurrentEditorProject(savedMessage: String) {
        val state = localState.value
        val uri = state.activePhotoUri ?: return
        val id = state.activeProjectId ?: UUID.randomUUID().toString()
        val tool = StudioCatalog.toolById(state.selectedToolId)
        val title = state.activeProjectTitle.ifBlank { "${tool.title} Project" }

        val project = StudioProject(
            id = id,
            title = title,
            imageUri = uri,
            toolIdArg = state.selectedToolId.routeArg,
            attachedPromptTitle = state.attachedPrompt?.title,
            attachedPromptText = state.attachedPrompt?.promptText,
            brightness = state.adjustments.brightness,
            contrast = state.adjustments.contrast,
            saturation = state.adjustments.saturation,
            studioTint = state.adjustments.studioTint,
            createdAtMillis = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            preferencesRepository.saveProject(project)
            localState.update { it.copy(activeProjectId = id, snackbarMessage = savedMessage) }
        }
    }

    fun deleteProject(projectId: String, deletedMessage: String) {
        viewModelScope.launch {
            preferencesRepository.deleteProject(projectId)
            localState.update {
                if (it.activeProjectId == projectId) {
                    it.copy(
                        activeProjectId = null,
                        activePhotoUri = null,
                        activeProjectTitle = "",
                        adjustments = EditorAdjustments(),
                        snackbarMessage = deletedMessage,
                    )
                } else {
                    it.copy(snackbarMessage = deletedMessage)
                }
            }
        }
    }

    fun setDefaultAspectRatio(ratio: String) {
        viewModelScope.launch {
            preferencesRepository.setDefaultAspectRatio(ratio)
        }
    }

    fun setShowStudioGrid(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setShowStudioGrid(enabled)
        }
    }

    fun resetStudioSettings(message: String) {
        viewModelScope.launch {
            preferencesRepository.resetSettings()
            localState.update { it.copy(snackbarMessage = message) }
        }
    }

    fun unlockRewardedPresets(message: String) {
        localState.update {
            it.copy(rewardedPresetsUnlocked = true, snackbarMessage = message)
        }
    }

    fun showMessage(message: String) {
        localState.update { it.copy(snackbarMessage = message) }
    }

    fun clearMessage() {
        localState.update { it.copy(snackbarMessage = null) }
    }

    class Factory(
        private val preferencesRepository: StudioPreferencesRepository,
        private val firestoreRepository: StudioFirestoreRepository? = null,
        private val signedInUid: String? = null,
        private val signedInEmail: String? = null,
        private val signedInName: String? = null,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(StudioViewModel::class.java)) {
                return StudioViewModel(
                    preferencesRepository = preferencesRepository,
                    firestoreRepository = firestoreRepository,
                    signedInUid = signedInUid,
                    signedInEmail = signedInEmail,
                    signedInName = signedInName,
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

private data class TupleA(
    val prompts: List<FirestorePromptDoc>,
    val categories: List<FirestoreCategoryDoc>,
    val socialLinks: List<FirestoreSocialLinkDoc>,
    val devProfile: FirestoreDeveloperProfileDoc?,
)

private data class TupleB(
    val settings: FirestoreAppSettingsDoc?,
    val banners: List<FirestoreBannerDoc>,
    val announcements: List<FirestoreAnnouncementDoc>,
    val status: UserAccessStatus,
    val adConfig: FirestoreAdConfigDoc?,
)

private fun FirestorePromptDoc.toPromptItem(): PromptItem {
    val mappedAudience = PromptAudience.fromArg(audience) ?: PromptAudience.BOYS
    val mappedCategory = PromptCategory.fromIdOrLabel(categoryId.ifBlank { categoryLabel })
    val fallbackRes = when (accentStyleIndex % 4) {
        0 -> R.drawable.img_hero_studio_1798568586522
        1 -> R.drawable.img_tool_bg_remover_1798568586494
        2 -> R.drawable.img_tool_style_enhance_1798568587347
        else -> R.drawable.img_empty_studio_1798568587981
    }
    return PromptItem(
        id = id,
        title = title,
        promptText = promptText,
        audience = mappedAudience,
        category = mappedCategory,
        aspectRatio = aspectRatio.ifBlank { "3:4" },
        recommendedTool = StudioToolId.fromArg(recommendedTool),
        previewRes = fallbackRes,
        accentStyleIndex = accentStyleIndex,
        keywords = keywords,
        imageUrl = imageUrl.takeIf { it.isNotBlank() && (it.startsWith("https://") || it.startsWith("http://")) },
        categoryId = categoryId.ifBlank { mappedCategory.name.lowercase() },
        categoryLabel = categoryLabel.ifBlank { mappedCategory.label },
        featured = featured,
        popular = popular,
        sortOrder = sortOrder,
        language = language,
    )
}

private fun FirestoreCategoryDoc.toSyncedCategory(): SyncedCategory = SyncedCategory(
    id = id,
    label = label,
    audience = audience,
    sortOrder = sortOrder,
)

private fun FirestoreSocialLinkDoc.toSyncedSocialLink(): SyncedSocialLink = SyncedSocialLink(
    id = id,
    platform = platform,
    label = label,
    url = url,
    sortOrder = sortOrder,
)

private fun FirestoreDeveloperProfileDoc.toSyncedDeveloperProfile(): SyncedDeveloperProfile =
    SyncedDeveloperProfile(
        name = name,
        title = title,
        photoUrl = photoUrl,
        bio = bio,
        appDescription = appDescription,
    )

private fun FirestoreAppSettingsDoc.toSyncedSettings(): SyncedAppSettings = SyncedAppSettings(
    appName = appName,
    appLogoUrl = appLogoUrl,
    appVersionDisplay = appVersionDisplay,
    appTagline = appTagline,
    defaultLanguage = defaultLanguage,
    allowUserLanguageSwitch = allowUserLanguageSwitch,
    fontStyle = fontStyle,
    fontScale = fontScale.toFloat(),
    homeHeading = homeHeading,
    homeSubtitle = homeSubtitle,
    promptsHubTitle = promptsHubTitle,
    promptsHubSubtitle = promptsHubSubtitle,
    boysSectionTitle = boysSectionTitle,
    girlsSectionTitle = girlsSectionTitle,
    maintenanceMode = maintenanceMode,
    maintenanceMessage = maintenanceMessage,
    announcementEnabled = announcementEnabled,
    announcementText = announcementText,
    featuredSectionEnabled = featuredSectionEnabled,
    supportInfo = supportInfo,
    privacyPolicyUrl = privacyPolicyUrl,
    privacyPolicyText = privacyPolicyText,
    aboutAppText = aboutAppText,
    toolBgRemoverEnabled = toolBgRemoverEnabled,
    toolPhotoEnhancerEnabled = toolPhotoEnhancerEnabled,
    toolBgChangerEnabled = toolBgChangerEnabled,
    toolStyleEditorEnabled = toolStyleEditorEnabled,
)

private fun FirestoreBannerDoc.toSyncedBanner(): SyncedBanner = SyncedBanner(
    id = id,
    title = title,
    subtitle = subtitle,
    badgeText = badgeText,
    imageUrl = imageUrl,
    ctaLabel = ctaLabel,
    ctaTarget = ctaTarget,
    sortOrder = sortOrder,
)

private fun FirestoreAnnouncementDoc.toSyncedAnnouncement(): SyncedAnnouncement = SyncedAnnouncement(
    id = id,
    title = title,
    message = message,
    severity = severity,
)

private fun FirestoreAdConfigDoc.toAdMobSettings(): AdMobSettings = AdMobSettings(
    liveAdsEnabled = liveAdsEnabled,
    adsMasterEnabled = adsMasterEnabled,
    adsInMaintenanceMode = adsInMaintenanceMode,
    bannerEnabled = bannerEnabled,
    nativeEnabled = nativeEnabled,
    interstitialEnabled = interstitialEnabled,
    rewardedEnabled = rewardedEnabled,
    bannerOnHome = bannerOnHome,
    bannerOnPrompts = bannerOnPrompts,
    nativeOnHome = nativeOnHome,
    nativeInPromptsGallery = nativeInPromptsGallery,
    interstitialOnGalleryOpen = interstitialOnGalleryOpen,
    interstitialOnProjectSave = interstitialOnProjectSave,
    interstitialCooldownSeconds = interstitialCooldownSeconds.coerceIn(30, 3600),
    interstitialMaxPerSession = interstitialMaxPerSession.coerceIn(1, 20),
    interstitialEveryNActions = interstitialEveryNActions.coerceIn(1, 20),
    nativeEveryNItems = nativeEveryNItems.coerceIn(2, 20),
    admobAppId = admobAppId,
    bannerAdUnitId = bannerAdUnitId,
    nativeAdUnitId = nativeAdUnitId,
    interstitialAdUnitId = interstitialAdUnitId,
    rewardedAdUnitId = rewardedAdUnitId,
)
