package com.example.ui.screens

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ads.StudioBannerAd
import com.example.ads.StudioNativeAdCard
import com.example.data.model.PromptAudience
import com.example.data.model.PromptCategory
import com.example.data.model.PromptItem
import com.example.data.model.StudioProject
import com.example.data.model.StudioTool
import com.example.data.model.StudioToolId
import com.example.data.repository.StudioCatalog
import com.example.ui.components.FullScreenImageViewerDialog
import com.example.ui.components.StudioBadgeChip
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioEmptyState
import com.example.ui.components.StudioGlowButton
import com.example.ui.components.StudioLoadingPlaceholder
import com.example.ui.components.StudioLogoMark
import com.example.ui.components.StudioPromptCard
import com.example.ui.components.StudioSearchBar
import com.example.ui.components.StudioSectionHeader
import com.example.ui.components.StudioThemeToggleButton
import com.example.data.model.SyncedBanner
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme
import com.example.ui.theme.ThemeMode
import com.example.viewmodel.StudioUiState

@Composable
fun HomeScreen(
    uiState: StudioUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onOpenTool: (StudioToolId) -> Unit,
    onOpenPromptsHub: () -> Unit,
    onOpenPromptGallery: (PromptAudience, PromptCategory) -> Unit,
    onOpenProjectsTab: () -> Unit,
    onImportPhotoClick: () -> Unit,
    onOpenProject: (StudioProject) -> Unit,
    onToggleFavoritePrompt: (String) -> Unit,
    onCopyPrompt: (PromptItem) -> Unit,
    onSharePrompt: (PromptItem) -> Unit,
    onOpenInChatGpt: (PromptItem) -> Unit,
    onOpenInGemini: (PromptItem) -> Unit,
    onDownloadImage: (PromptItem) -> Unit,
    canRequestAds: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val copy = uiState.copy
    var viewerPrompt by remember { mutableStateOf<PromptItem?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(
            start = StudioSpacing.ScreenHorizontal,
            end = StudioSpacing.ScreenHorizontal,
            top = StudioSpacing.Sm,
            bottom = StudioSpacing.BottomNavSafeSpace,
        ),
        verticalArrangement = Arrangement.spacedBy(StudioSpacing.SectionGap),
    ) {
        // 1. Premium Brand Header with Exclusive Theme Switch (Night / Day / System Default)
        item(key = "header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Sm),
                ) {
                    StudioLogoMark(size = 44.dp)
                    Column {
                        Text(
                            text = uiState.appSettings?.appName?.takeIf { it.isNotBlank() }
                                ?: stringResource(R.string.brand_title),
                            style = MaterialTheme.typography.titleLarge.copy(
                                letterSpacing = 1.6.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = uiState.appSettings?.appTagline?.takeIf { it.isNotBlank() }
                                ?: stringResource(R.string.brand_subtitle),
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 2.0.sp,
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                StudioThemeToggleButton(
                    currentMode = uiState.themeMode,
                    onSelectMode = onSelectThemeMode,
                )
            }
        }

        // 2. Functional Live Search Bar
        item(key = "search_bar") {
            StudioSearchBar(
                query = uiState.homeSearchQuery,
                onQueryChange = onSearchQueryChange,
                placeholder = copy.homeSearchPlaceholder,
                testTag = "home_search_input",
            )
        }

        if (uiState.isLoading) {
            item(key = "loading_state") {
                Column(verticalArrangement = Arrangement.spacedBy(StudioSpacing.Md)) {
                    StudioLoadingPlaceholder(height = 192.dp)
                    Row(horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Sm)) {
                        StudioLoadingPlaceholder(modifier = Modifier.weight(1f), height = 160.dp)
                        StudioLoadingPlaceholder(modifier = Modifier.weight(1f), height = 160.dp)
                    }
                    StudioLoadingPlaceholder(height = 120.dp)
                }
            }
            return@LazyColumn
        }

        // Live Search Results Mode
        if (uiState.homeSearchQuery.isNotBlank()) {
            val matchedTools = uiState.homeFilteredTools
            val matchedPrompts = uiState.homeFilteredPrompts
            val matchedProjects = uiState.homeFilteredProjects
            val hasResults = matchedTools.isNotEmpty() || matchedPrompts.isNotEmpty() || matchedProjects.isNotEmpty()

            if (!hasResults) {
                item(key = "empty_search") {
                    StudioEmptyState(
                        title = stringResource(R.string.empty_search_title),
                        body = stringResource(R.string.empty_search_body),
                        showIllustration = false,
                        icon = Icons.Outlined.SearchOff,
                        actionLabel = stringResource(R.string.action_clear),
                        onActionClick = { onSearchQueryChange("") },
                        actionTestTag = "clear_empty_search_button",
                    )
                }
            } else {
                if (matchedTools.isNotEmpty()) {
                    item(key = "search_tools_header") {
                        StudioSectionHeader(title = "Matching Tools (${matchedTools.size})")
                    }
                    items(matchedTools, key = { "search_tool_${it.id.routeArg}" }) { tool ->
                        CompactToolListItem(
                            tool = tool,
                            onClick = { onOpenTool(tool.id) },
                        )
                    }
                }
                if (matchedProjects.isNotEmpty()) {
                    item(key = "search_projects_header") {
                        StudioSectionHeader(title = "Matching Projects (${matchedProjects.size})")
                    }
                    items(matchedProjects, key = { "search_proj_${it.id}" }) { project ->
                        RecentProjectRowCard(
                            project = project,
                            onClick = { onOpenProject(project) },
                        )
                    }
                }
                if (matchedPrompts.isNotEmpty()) {
                    item(key = "search_prompts_header") {
                        StudioSectionHeader(title = "Matching Prompts (${matchedPrompts.size})")
                    }
                    items(matchedPrompts, key = { "search_prompt_${it.id}" }) { prompt ->
                        StudioPromptCard(
                            prompt = prompt,
                            isFavorite = uiState.favoritePromptIds.contains(prompt.id),
                            onToggleFavorite = { onToggleFavoritePrompt(prompt.id) },
                            onCopyPrompt = { onCopyPrompt(prompt) },
                            onSharePrompt = { onSharePrompt(prompt) },
                            onOpenInChatGpt = { onOpenInChatGpt(prompt) },
                            onOpenInGemini = { onOpenInGemini(prompt) },
                            onDownloadImage = { onDownloadImage(prompt) },
                            onImageClick = { viewerPrompt = prompt },
                        )
                    }
                }
            }
            return@LazyColumn
        }

        // 2b. Synced Studio Announcement Strip (from Admin Panel)
        val settingsAnnouncement = uiState.appSettings?.takeIf {
            it.announcementEnabled && it.announcementText.isNotBlank()
        }?.announcementText
        val activeAnnouncement = uiState.announcements.firstOrNull()
        if (!settingsAnnouncement.isNullOrBlank() || activeAnnouncement != null) {
            item(key = "cloud_announcement") {
                StudioCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                    contentPadding = PaddingValues(StudioSpacing.Sm),
                    highlighted = true,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = activeAnnouncement?.title ?: "STUDIO UPDATE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = settingsAnnouncement ?: activeAnnouncement?.message.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        }

        // 3. Featured Hero Banner (synced from Firestore if configured)
        item(key = "hero_banner") {
            StudioHeroBanner(
                syncedBanner = uiState.banners.firstOrNull(),
                onLaunchEditor = { onOpenTool(StudioToolId.STYLE_EDITOR) },
            )
        }

        // 4. Featured AI Photo Editing Grid (2x2) controlled by Admin Panel
        if (uiState.appSettings?.featuredSectionEnabled != false && uiState.featuredTools.isNotEmpty()) {
            item(key = "featured_section") {
                Column(verticalArrangement = Arrangement.spacedBy(StudioSpacing.Sm)) {
                    StudioSectionHeader(
                        title = uiState.appSettings?.homeHeading?.takeIf { it.isNotBlank() }
                            ?: copy.homeFeaturedTitle,
                        actionLabel = copy.actionSeeAll,
                        onActionClick = { onOpenTool(StudioToolId.STYLE_EDITOR) },
                    )
                    uiState.appSettings?.homeSubtitle?.takeIf { it.isNotBlank() }?.let { subtitle ->
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                val featured = uiState.featuredTools
                Column(verticalArrangement = Arrangement.spacedBy(StudioSpacing.Sm)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Sm),
                    ) {
                        featured.getOrNull(0)?.let { tool ->
                            FeaturedToolCard(
                                tool = tool,
                                onClick = { onOpenTool(tool.id) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        featured.getOrNull(1)?.let { tool ->
                            FeaturedToolCard(
                                tool = tool,
                                onClick = { onOpenTool(tool.id) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Sm),
                    ) {
                        featured.getOrNull(2)?.let { tool ->
                            FeaturedToolCard(
                                tool = tool,
                                onClick = { onOpenTool(tool.id) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        featured.getOrNull(3)?.let { tool ->
                            FeaturedToolCard(
                                tool = tool,
                                onClick = { onOpenTool(tool.id) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
        }

        // 5. AI Prompt Library Spotlight (Boys & Girls Collections)
        item(key = "prompt_library_spotlight") {
            PromptLibrarySpotlightCard(
                promptCount = uiState.allPrompts.size,
                libraryTitle = copy.homePromptLibraryTitle,
                librarySubtitle = uiState.appSettings?.promptsHubSubtitle?.takeIf { it.isNotBlank() }
                    ?: copy.homePromptLibrarySubtitle,
                boysLabel = uiState.appSettings?.boysSectionTitle?.takeIf { it.isNotBlank() }
                    ?: copy.boysPromptsTitle,
                girlsLabel = uiState.appSettings?.girlsSectionTitle?.takeIf { it.isNotBlank() }
                    ?: copy.girlsPromptsTitle,
                onOpenHub = onOpenPromptsHub,
                onOpenBoys = { onOpenPromptGallery(PromptAudience.BOYS, PromptCategory.ALL) },
                onOpenGirls = { onOpenPromptGallery(PromptAudience.GIRLS, PromptCategory.ALL) },
            )
        }

        // 6. Popular Tools Horizontal Strip
        item(key = "popular_tools") {
            Column(verticalArrangement = Arrangement.spacedBy(StudioSpacing.Sm)) {
                StudioSectionHeader(
                    title = copy.homePopularToolsTitle,
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Sm),
                    contentPadding = PaddingValues(end = StudioSpacing.Xs),
                ) {
                    items(uiState.popularTools, key = { "pop_${it.id.routeArg}" }) { tool ->
                        PopularToolChipCard(
                            tool = tool,
                            onClick = { onOpenTool(tool.id) },
                        )
                    }
                }
            }
        }

        // 6b. Optional Native Ad Card (clearly separated from content & tools)
        val isMaintenance = uiState.appSettings?.maintenanceMode == true
        val showHomeNative = canRequestAds &&
            uiState.adConfig.shouldShowAds(isMaintenance) &&
            uiState.adConfig.nativeEnabled &&
            uiState.adConfig.nativeOnHome
        if (showHomeNative) {
            item(key = "home_native_ad") {
                StudioNativeAdCard(
                    adUnitId = uiState.adConfig.effectiveNativeUnitId(),
                    visible = true,
                    isTestMode = uiState.adConfig.isUsingTestMode,
                )
            }
        }

        // 7. Recent Projects Section
        item(key = "recent_projects") {
            Column(verticalArrangement = Arrangement.spacedBy(StudioSpacing.Sm)) {
                StudioSectionHeader(
                    title = copy.homeRecentProjectsTitle,
                    actionLabel = copy.actionSeeAll,
                    onActionClick = onOpenProjectsTab,
                )
                if (uiState.projects.isEmpty()) {
                    StudioEmptyState(
                        title = stringResource(R.string.empty_projects_title),
                        body = stringResource(R.string.empty_projects_body),
                        showIllustration = true,
                        actionLabel = stringResource(R.string.action_import_photo),
                        onActionClick = onImportPhotoClick,
                        actionTestTag = "home_import_photo_button",
                    )
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Sm),
                    ) {
                        item(key = "quick_add_proj") {
                            Surface(
                                modifier = Modifier
                                    .width(126.dp)
                                    .height(166.dp)
                                    .clip(MaterialTheme.shapes.large)
                                    .clickable(onClick = onImportPhotoClick)
                                    .testTag("home_quick_add_project"),
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(StudioSpacing.Sm),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.AddPhotoAlternate,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(StudioSpacing.Xs))
                                    Text(
                                        text = stringResource(R.string.action_import_photo),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                        items(uiState.projects.take(6), key = { "recent_${it.id}" }) { project ->
                            RecentProjectThumbnailCard(
                                project = project,
                                onClick = { onOpenProject(project) },
                            )
                        }
                    }
                }
            }
        }

        // 8. Favourite Prompts Section
        item(key = "favorite_prompts") {
            Column(verticalArrangement = Arrangement.spacedBy(StudioSpacing.Sm)) {
                StudioSectionHeader(
                    title = copy.homeFavoritesTitle,
                    actionLabel = copy.actionSeeAll,
                    onActionClick = onOpenPromptsHub,
                )
                AnimatedVisibility(
                    visible = uiState.favoritePrompts.isEmpty(),
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    StudioEmptyState(
                        title = stringResource(R.string.empty_favorites_title),
                        body = stringResource(R.string.empty_favorites_body),
                        showIllustration = false,
                        icon = Icons.Outlined.FavoriteBorder,
                        actionLabel = "Browse Prompt Library",
                        onActionClick = onOpenPromptsHub,
                        actionTestTag = "home_browse_prompts_button",
                    )
                }
            }
        }

        if (uiState.favoritePrompts.isNotEmpty()) {
            items(uiState.favoritePrompts.take(3), key = { "fav_home_${it.id}" }) { prompt ->
                StudioPromptCard(
                    prompt = prompt,
                    isFavorite = true,
                    onToggleFavorite = { onToggleFavoritePrompt(prompt.id) },
                    onCopyPrompt = { onCopyPrompt(prompt) },
                    onSharePrompt = { onSharePrompt(prompt) },
                    onOpenInChatGpt = { onOpenInChatGpt(prompt) },
                    onOpenInGemini = { onOpenInGemini(prompt) },
                    onDownloadImage = { onDownloadImage(prompt) },
                    onImageClick = { viewerPrompt = prompt },
                )
            }
        }
        if (uiState.featuredPrompts.isNotEmpty()) {
            item(key = "admin_featured_prompts_header") {
                StudioSectionHeader(
                    title = copy.homeFeaturedPromptsTitle,
                    actionLabel = copy.actionSeeAll,
                    onActionClick = onOpenPromptsHub,
                )
            }
            items(uiState.featuredPrompts.take(4), key = { "admin_feat_${it.id}" }) { prompt ->
                StudioPromptCard(
                    prompt = prompt,
                    isFavorite = uiState.favoritePromptIds.contains(prompt.id),
                    onToggleFavorite = { onToggleFavoritePrompt(prompt.id) },
                    onCopyPrompt = { onCopyPrompt(prompt) },
                    onSharePrompt = { onSharePrompt(prompt) },
                    onOpenInChatGpt = { onOpenInChatGpt(prompt) },
                    onOpenInGemini = { onOpenInGemini(prompt) },
                    onDownloadImage = { onDownloadImage(prompt) },
                    onImageClick = { viewerPrompt = prompt },
                )
            }
        }
        if (uiState.popularPrompts.isNotEmpty()) {
            item(key = "admin_popular_prompts_header") {
                StudioSectionHeader(
                    title = copy.homePopularPromptsTitle,
                    actionLabel = copy.actionSeeAll,
                    onActionClick = onOpenPromptsHub,
                )
            }
            items(uiState.popularPrompts.take(4), key = { "admin_pop_${it.id}" }) { prompt ->
                StudioPromptCard(
                    prompt = prompt,
                    isFavorite = uiState.favoritePromptIds.contains(prompt.id),
                    onToggleFavorite = { onToggleFavoritePrompt(prompt.id) },
                    onCopyPrompt = { onCopyPrompt(prompt) },
                    onSharePrompt = { onSharePrompt(prompt) },
                    onOpenInChatGpt = { onOpenInChatGpt(prompt) },
                    onOpenInGemini = { onOpenInGemini(prompt) },
                    onDownloadImage = { onDownloadImage(prompt) },
                    onImageClick = { viewerPrompt = prompt },
                )
            }
        }

        // 9. Non-intrusive bottom banner ad (scrolls naturally, never overlaps nav bar)
        val showHomeBanner = canRequestAds &&
            uiState.adConfig.shouldShowAds(uiState.appSettings?.maintenanceMode == true) &&
            uiState.adConfig.bannerEnabled &&
            uiState.adConfig.bannerOnHome
        if (showHomeBanner) {
            item(key = "home_bottom_banner_ad") {
                StudioBannerAd(
                    adUnitId = uiState.adConfig.effectiveBannerUnitId(),
                    visible = true,
                    isTestMode = uiState.adConfig.isUsingTestMode,
                    modifier = Modifier.padding(top = StudioSpacing.Sm),
                )
            }
        }
    }

    viewerPrompt?.let { prompt ->
        FullScreenImageViewerDialog(
            imageRes = prompt.previewRes,
            imageUrl = prompt.imageUrl,
            title = prompt.title,
            categoryLabel = prompt.displayCategoryLabel,
            onDismiss = { viewerPrompt = null },
            onDownloadClick = { onDownloadImage(prompt) },
        )
    }
}

@Composable
private fun StudioHeroBanner(
    syncedBanner: SyncedBanner? = null,
    onLaunchEditor: () -> Unit,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_studio_1798568586522)
    } else {
        null
    }
    val heroModel: Any = syncedBanner?.imageUrl?.takeIf {
        it.startsWith("https://") || it.startsWith("http://")
    } ?: R.drawable.img_hero_studio_1798568586522
    val badgeText = syncedBanner?.badgeText?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.home_hero_badge)
    val heroTitle = syncedBanner?.title?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.home_hero_title)
    val ctaText = syncedBanner?.ctaLabel?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.home_hero_cta)

    StudioCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_hero_card"),
        shape = MaterialTheme.shapes.extraLarge,
        contentPadding = PaddingValues(0.dp),
        highlighted = true,
        onClick = onLaunchEditor,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9.2f),
        ) {
            AsyncImage(
                model = heroModel,
                contentDescription = stringResource(R.string.cd_hero_art),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(StudioTheme.colors.heroScrimBrush),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(StudioSpacing.Lg),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                StudioBadgeChip(
                    text = badgeText,
                    containerColor = Color.Black.copy(alpha = 0.45f),
                    contentColor = StudioTheme.colors.heroOverlayMuted,
                )
                Column(verticalArrangement = Arrangement.spacedBy(StudioSpacing.Sm)) {
                    Text(
                        text = heroTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = StudioTheme.colors.heroOverlayText,
                    )
                    StudioGlowButton(
                        text = ctaText,
                        leadingIcon = Icons.Outlined.AutoAwesome,
                        onClick = onLaunchEditor,
                        testTag = "hero_open_editor_button",
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturedToolCard(
    tool: StudioTool,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasPhoto = tool.previewRes != null
    val previewPainter = if (LocalInspectionMode.current && tool.previewRes != null) {
        painterResource(tool.previewRes)
    } else {
        null
    }
    val glowStart = StudioTheme.colors.glowPrimary
    val glowEnd = StudioTheme.colors.glowSecondary
    val isChanger = tool.id == StudioToolId.BG_CHANGER

    StudioCard(
        modifier = modifier
            .height(186.dp)
            .testTag("featured_tool_${tool.id.routeArg}"),
        shape = MaterialTheme.shapes.large,
        contentPadding = PaddingValues(0.dp),
        onClick = onClick,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (hasPhoto && tool.previewRes != null) {
                AsyncImage(
                    model = tool.previewRes,
                    contentDescription = tool.title,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.22f),
                                    Color.Black.copy(alpha = 0.84f),
                                )
                            )
                        ),
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    (if (isChanger) glowStart else glowEnd).copy(alpha = 0.34f),
                                    MaterialTheme.colorScheme.surfaceContainerHigh,
                                ),
                                center = Offset(260f, 90f),
                                radius = 380f,
                            )
                        ),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(StudioSpacing.Md),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (hasPhoto) Color.Black.copy(alpha = 0.45f)
                                else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f)
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = tool.icon,
                            contentDescription = null,
                            tint = if (hasPhoto) Color.White else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    tool.badgeText?.let { badge ->
                        StudioBadgeChip(
                            text = badge,
                            containerColor = if (hasPhoto) Color.Black.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.primaryContainer,
                            contentColor = if (hasPhoto) Color.White
                            else MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = tool.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (hasPhoto) Color.White else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = tool.shortDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (hasPhoto) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun PromptLibrarySpotlightCard(
    promptCount: Int,
    libraryTitle: String,
    librarySubtitle: String,
    boysLabel: String,
    girlsLabel: String,
    onOpenHub: () -> Unit,
    onOpenBoys: () -> Unit,
    onOpenGirls: () -> Unit,
) {
    StudioCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prompt_library_spotlight"),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentPadding = PaddingValues(StudioSpacing.Md),
        onClick = onOpenHub,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                StudioBadgeChip(text = "$promptCount Curated Recipes")
                Spacer(modifier = Modifier.height(StudioSpacing.Xs))
                Text(
                    text = libraryTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = librarySubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(StudioTheme.colors.primaryGradientBrush),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(StudioSpacing.Sm))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Xs),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenBoys)
                    .testTag("home_open_boys_prompts"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = boysLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenGirls)
                    .testTag("home_open_girls_prompts"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = girlsLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.tertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun PopularToolChipCard(
    tool: StudioTool,
    onClick: () -> Unit,
) {
    StudioCard(
        modifier = Modifier
            .width(154.dp)
            .testTag("popular_tool_${tool.id.routeArg}"),
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(StudioSpacing.Sm),
        onClick = onClick,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = tool.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(19.dp),
            )
        }
        Spacer(modifier = Modifier.height(StudioSpacing.Sm))
        Text(
            text = tool.title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = tool.categoryLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun CompactToolListItem(
    tool: StudioTool,
    onClick: () -> Unit,
) {
    StudioCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(StudioSpacing.Sm),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Sm),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = tool.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tool.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = tool.shortDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun RecentProjectThumbnailCard(
    project: StudioProject,
    onClick: () -> Unit,
) {
    val tool = StudioCatalog.toolById(StudioToolId.fromArg(project.toolIdArg))
    StudioCard(
        modifier = Modifier
            .width(136.dp)
            .height(166.dp)
            .testTag("recent_project_${project.id}"),
        shape = MaterialTheme.shapes.large,
        contentPadding = PaddingValues(0.dp),
        onClick = onClick,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = Uri.parse(project.imageUri),
                contentDescription = project.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(StudioTheme.colors.heroVerticalScrimBrush),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(StudioSpacing.Sm),
                verticalArrangement = Arrangement.Bottom,
            ) {
                Text(
                    text = tool.categoryLabel.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioTheme.colors.heroOverlayMuted,
                )
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun RecentProjectRowCard(
    project: StudioProject,
    onClick: () -> Unit,
) {
    StudioCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(StudioSpacing.Sm),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Sm),
        ) {
            AsyncImage(
                model = Uri.parse(project.imageUri),
                contentDescription = project.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                project.attachedPromptTitle?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
