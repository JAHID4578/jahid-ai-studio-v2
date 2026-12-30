package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Face3
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ads.StudioBannerAd
import com.example.ads.StudioNativeAdCard
import com.example.data.model.PromptAudience
import com.example.data.model.PromptCategory
import com.example.data.model.PromptItem
import com.example.ui.components.FullScreenImageViewerDialog
import com.example.ui.components.StudioBadgeChip
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioEmptyState
import com.example.ui.components.StudioGlowButton
import com.example.ui.components.StudioLoadingPlaceholder
import com.example.ui.components.StudioSearchBar
import com.example.ui.components.StudioSecondaryButton
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme
import com.example.viewmodel.StudioUiState

@Composable
fun PromptsScreen(
    uiState: StudioUiState,
    onSelectAudience: (PromptAudience) -> Unit,
    onBackToHub: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (PromptCategory) -> Unit,
    onToggleFavoritesOnly: (Boolean) -> Unit,
    onToggleFavoritePrompt: (String) -> Unit,
    onCopyPrompt: (PromptItem) -> Unit,
    onSharePrompt: (PromptItem) -> Unit,
    onOpenInChatGpt: (PromptItem) -> Unit,
    onOpenInGemini: (PromptItem) -> Unit,
    onDownloadImage: (PromptItem) -> Unit,
    onSelectCategoryId: ((String) -> Unit)? = null,
    canRequestAds: Boolean = false,
    modifier: Modifier = Modifier,
) {
    var viewerPrompt by remember { mutableStateOf<PromptItem?>(null) }

    BackHandler(enabled = uiState.selectedPromptAudience != null) {
        onBackToHub()
    }

    AnimatedContent(
        targetState = uiState.selectedPromptAudience,
        transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
        label = "prompts_hub_or_gallery",
        modifier = modifier.fillMaxSize(),
    ) { audience ->
        if (audience == null) {
            PromptCategoryHubContent(
                uiState = uiState,
                canRequestAds = canRequestAds,
                onSelectAudience = onSelectAudience,
            )
        } else {
            PromptGalleryTwoColumnContent(
                audience = audience,
                uiState = uiState,
                canRequestAds = canRequestAds,
                onBackToHub = onBackToHub,
                onSearchQueryChange = onSearchQueryChange,
                onSelectCategory = onSelectCategory,
                onToggleFavoritesOnly = onToggleFavoritesOnly,
                onToggleFavoritePrompt = onToggleFavoritePrompt,
                onCopyPrompt = onCopyPrompt,
                onSharePrompt = onSharePrompt,
                onOpenInChatGpt = onOpenInChatGpt,
                onOpenInGemini = onOpenInGemini,
                onDownloadImage = onDownloadImage,
                onImageClick = { viewerPrompt = it },
                onSelectCategoryId = onSelectCategoryId,
            )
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
private fun PromptCategoryHubContent(
    uiState: StudioUiState,
    canRequestAds: Boolean,
    onSelectAudience: (PromptAudience) -> Unit,
) {
    val copy = uiState.copy
    val hubTitle = uiState.appSettings?.promptsHubTitle?.takeIf { it.isNotBlank() } ?: copy.promptsHubTitle
    val hubSubtitle = uiState.appSettings?.promptsHubSubtitle?.takeIf { it.isNotBlank() } ?: copy.promptsHubSubtitle
    val boysTitle = uiState.appSettings?.boysSectionTitle?.takeIf { it.isNotBlank() } ?: copy.boysPromptsTitle
    val girlsTitle = uiState.appSettings?.girlsSectionTitle?.takeIf { it.isNotBlank() } ?: copy.girlsPromptsTitle

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("prompts_hub_screen"),
        contentPadding = PaddingValues(
            start = StudioSpacing.ScreenHorizontal,
            end = StudioSpacing.ScreenHorizontal,
            top = StudioSpacing.Sm,
            bottom = StudioSpacing.BottomNavSafeSpace,
        ),
        verticalArrangement = Arrangement.spacedBy(StudioSpacing.Lg),
    ) {
        item(key = "hub_header") {
            Column {
                StudioBadgeChip(text = "${uiState.allPrompts.size} Full Prompts")
                Spacer(modifier = Modifier.height(StudioSpacing.Xxs))
                Text(
                    text = hubTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = hubSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (uiState.isLoading) {
            item(key = "hub_loading") {
                Column(verticalArrangement = Arrangement.spacedBy(StudioSpacing.Md)) {
                    StudioLoadingPlaceholder(height = 200.dp)
                    StudioLoadingPlaceholder(height = 200.dp)
                }
            }
            return@LazyColumn
        }

        item(key = "hub_boys") {
            AudienceHeroButtonCard(
                title = boysTitle,
                subtitle = copy.boysPromptsSubtitle,
                badgeText = "${uiState.boysPromptCount} Prompts",
                icon = Icons.Outlined.Face,
                imageRes = R.drawable.img_hero_studio_1798568586522,
                accentColor = StudioTheme.colors.glowPrimary,
                onClick = { onSelectAudience(PromptAudience.BOYS) },
                testTag = "hub_boys_prompts_card",
            )
        }

        item(key = "hub_girls") {
            AudienceHeroButtonCard(
                title = girlsTitle,
                subtitle = copy.girlsPromptsSubtitle,
                badgeText = "${uiState.girlsPromptCount} Prompts",
                icon = Icons.Outlined.Face3,
                imageRes = R.drawable.img_tool_style_enhance_1798568587347,
                accentColor = StudioTheme.colors.glowSecondary,
                onClick = { onSelectAudience(PromptAudience.GIRLS) },
                testTag = "hub_girls_prompts_card",
            )
        }

        item(key = "hub_categories_preview") {
            StudioCard(
                contentPadding = PaddingValues(StudioSpacing.Md),
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Xs),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Included Style Categories",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(modifier = Modifier.height(StudioSpacing.Sm))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Xs)) {
                    val chips = if (uiState.dynamicCategories.isNotEmpty()) {
                        uiState.dynamicCategories.map { it.label }
                    } else {
                        PromptCategory.entries.filter { it != PromptCategory.ALL }.map { it.label }
                    }
                    items(chips, key = { it }) { label ->
                        StudioBadgeChip(text = label)
                    }
                }
            }
        }

        val showHubBanner = canRequestAds &&
            uiState.adConfig.shouldShowAds(uiState.appSettings?.maintenanceMode == true) &&
            uiState.adConfig.bannerEnabled &&
            uiState.adConfig.bannerOnPrompts
        if (showHubBanner) {
            item(key = "prompts_hub_banner_ad") {
                StudioBannerAd(
                    adUnitId = uiState.adConfig.effectiveBannerUnitId(),
                    visible = true,
                    isTestMode = uiState.adConfig.isUsingTestMode,
                )
            }
        }
    }
}

@Composable
private fun AudienceHeroButtonCard(
    title: String,
    subtitle: String,
    badgeText: String,
    icon: ImageVector,
    imageRes: Int,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(imageRes)
    } else {
        null
    }

    StudioCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = MaterialTheme.shapes.extraLarge,
        contentPadding = PaddingValues(0.dp),
        highlighted = true,
        onClick = onClick,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9.2f),
        ) {
            AsyncImage(
                model = imageRes,
                contentDescription = title,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.88f),
                                accentColor.copy(alpha = 0.48f),
                                Color.Black.copy(alpha = 0.30f),
                            )
                        )
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(StudioSpacing.Lg),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StudioBadgeChip(
                        text = badgeText,
                        containerColor = Color.Black.copy(alpha = 0.55f),
                        contentColor = StudioTheme.colors.heroOverlayMuted,
                    )
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.84f),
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
            }
        }
    }
}

@Composable
private fun PromptGalleryTwoColumnContent(
    audience: PromptAudience,
    uiState: StudioUiState,
    canRequestAds: Boolean,
    onBackToHub: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (PromptCategory) -> Unit,
    onToggleFavoritesOnly: (Boolean) -> Unit,
    onToggleFavoritePrompt: (String) -> Unit,
    onCopyPrompt: (PromptItem) -> Unit,
    onSharePrompt: (PromptItem) -> Unit,
    onOpenInChatGpt: (PromptItem) -> Unit,
    onOpenInGemini: (PromptItem) -> Unit,
    onDownloadImage: (PromptItem) -> Unit,
    onImageClick: (PromptItem) -> Unit,
    onSelectCategoryId: ((String) -> Unit)? = null,
) {
    val prompts = uiState.filteredLibraryPrompts
    val savedCountForAudience = uiState.allPrompts.count {
        it.audience == audience && uiState.favoritePromptIds.contains(it.id)
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .testTag("prompts_gallery_${audience.routeArg}"),
        contentPadding = PaddingValues(
            start = StudioSpacing.Sm,
            end = StudioSpacing.Sm,
            top = StudioSpacing.Sm,
            bottom = StudioSpacing.BottomNavSafeSpace,
        ),
        horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Sm),
        verticalArrangement = Arrangement.spacedBy(StudioSpacing.Sm),
    ) {
        item(key = "gallery_header", span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = StudioSpacing.Xxs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Xs),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    IconButton(
                        onClick = onBackToHub,
                        modifier = Modifier.testTag("prompts_gallery_back"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    StudioBadgeChip(text = "${prompts.size} Showing")
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = audience.label.uppercase(),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
        }

        item(key = "gallery_search", span = { GridItemSpan(maxLineSpan) }) {
            StudioSearchBar(
                query = uiState.promptSearchQuery,
                onQueryChange = onSearchQueryChange,
                placeholder = "Search ${audience.label.lowercase()}…",
                testTag = "prompts_search_input",
            )
        }

        item(key = "gallery_filters", span = { GridItemSpan(maxLineSpan) }) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Xs)) {
                item(key = "filter_favs") {
                    val active = uiState.showFavoritesOnly
                    Surface(
                        shape = CircleShape,
                        color = if (active) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            1.dp,
                            if (active) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(CircleShape)
                            .clickable { onToggleFavoritesOnly(!active) }
                            .testTag("prompts_filter_favorites"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = StudioSpacing.Md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Xxs),
                        ) {
                            Icon(
                                imageVector = if (active) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = null,
                                tint = if (active) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Saved ($savedCountForAudience)",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
                if (uiState.dynamicCategories.isNotEmpty() && onSelectCategoryId != null) {
                    item(key = "cat_all_dynamic") {
                        val selected = uiState.selectedCategoryFilterId == "all"
                        Surface(
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(CircleShape)
                                .clickable { onSelectCategoryId("all") }
                                .testTag("prompts_cat_all"),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = StudioSpacing.Md),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "All",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                    items(uiState.categoryChipsFor(audience), key = { it.id }) { cat ->
                        val selected = uiState.selectedCategoryFilterId.equals(cat.id, ignoreCase = true)
                        Surface(
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(CircleShape)
                                .clickable { onSelectCategoryId(cat.id) }
                                .testTag("prompts_cat_${cat.id}"),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = StudioSpacing.Md),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = cat.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                } else {
                    items(PromptCategory.entries, key = { it.name }) { category ->
                        val selected = uiState.selectedPromptCategory == category
                        Surface(
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(CircleShape)
                                .clickable { onSelectCategory(category) }
                                .testTag("prompts_cat_${category.name.lowercase()}"),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = StudioSpacing.Md),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = category.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (prompts.isEmpty()) {
            item(key = "gallery_empty", span = { GridItemSpan(maxLineSpan) }) {
                if (uiState.showFavoritesOnly && savedCountForAudience == 0) {
                    StudioEmptyState(
                        title = stringResource(R.string.empty_favorites_title),
                        body = stringResource(R.string.empty_favorites_body),
                        showIllustration = false,
                        icon = Icons.Outlined.FavoriteBorder,
                        actionLabel = "Show All Prompts",
                        onActionClick = { onToggleFavoritesOnly(false) },
                    )
                } else {
                    StudioEmptyState(
                        title = stringResource(R.string.empty_search_title),
                        body = stringResource(R.string.empty_search_body),
                        showIllustration = false,
                        icon = Icons.Outlined.SearchOff,
                        actionLabel = stringResource(R.string.action_clear),
                        onActionClick = {
                            onSearchQueryChange("")
                            onSelectCategory(PromptCategory.ALL)
                            onToggleFavoritesOnly(false)
                        },
                    )
                }
            }
        } else {
            val isMaintenance = uiState.appSettings?.maintenanceMode == true
            val adsAllowed = canRequestAds && uiState.adConfig.shouldShowAds(isMaintenance)
            val showNativeInGrid = adsAllowed &&
                uiState.adConfig.nativeEnabled &&
                uiState.adConfig.nativeInPromptsGallery
            val interval = uiState.adConfig.nativeEveryNItems.coerceIn(2, 20)
            // Keep native ad rows on full-span slots after complete 2-column rows
            val effectiveInterval = if (interval % 2 == 0) interval else interval + 1

            prompts.forEachIndexed { index, prompt ->
                item(key = prompt.id) {
                    TwoColumnPromptCard(
                        prompt = prompt,
                        isFavorite = uiState.favoritePromptIds.contains(prompt.id),
                        actionChatGptLabel = uiState.copy.actionChatGpt,
                        actionGeminiLabel = uiState.copy.actionGemini,
                        actionDownloadLabel = uiState.copy.actionDownload,
                        onToggleFavorite = { onToggleFavoritePrompt(prompt.id) },
                        onCopyPrompt = { onCopyPrompt(prompt) },
                        onSharePrompt = { onSharePrompt(prompt) },
                        onOpenInChatGpt = { onOpenInChatGpt(prompt) },
                        onOpenInGemini = { onOpenInGemini(prompt) },
                        onDownloadImage = { onDownloadImage(prompt) },
                        onImageClick = { onImageClick(prompt) },
                    )
                }

                val position = index + 1
                if (showNativeInGrid && position % effectiveInterval == 0 && position < prompts.size) {
                    item(
                        key = "native_ad_after_${audience.routeArg}_$position",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        StudioNativeAdCard(
                            adUnitId = uiState.adConfig.effectiveNativeUnitId(),
                            visible = true,
                            isTestMode = uiState.adConfig.isUsingTestMode,
                            modifier = Modifier.padding(vertical = StudioSpacing.Xs),
                        )
                    }
                }
            }

            if (adsAllowed && uiState.adConfig.bannerEnabled && uiState.adConfig.bannerOnPrompts) {
                item(
                    key = "gallery_bottom_banner_ad",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    StudioBannerAd(
                        adUnitId = uiState.adConfig.effectiveBannerUnitId(),
                        visible = true,
                        isTestMode = uiState.adConfig.isUsingTestMode,
                        modifier = Modifier.padding(top = StudioSpacing.Xs),
                    )
                }
            }
        }
    }
}

@Composable
private fun TwoColumnPromptCard(
    prompt: PromptItem,
    isFavorite: Boolean,
    actionChatGptLabel: String,
    actionGeminiLabel: String,
    actionDownloadLabel: String,
    onToggleFavorite: () -> Unit,
    onCopyPrompt: () -> Unit,
    onSharePrompt: () -> Unit,
    onOpenInChatGpt: () -> Unit,
    onOpenInGemini: () -> Unit,
    onDownloadImage: () -> Unit,
    onImageClick: () -> Unit,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(prompt.previewRes)
    } else {
        null
    }

    StudioCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("grid_prompt_card_${prompt.id}"),
        shape = MaterialTheme.shapes.large,
        contentPadding = PaddingValues(0.dp),
    ) {
        // Complete image without cropping or distortion (ContentScale.Fit)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                .clickable(onClick = onImageClick)
                .testTag("prompt_image_${prompt.id}"),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = prompt.imageModel,
                contentDescription = stringResource(R.string.cd_prompt_preview),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
            if (prompt.language.equals("bn", ignoreCase = true) || prompt.language.equals("both", ignoreCase = true)) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                ) {
                    StudioBadgeChip(
                        text = if (prompt.language.equals("bn", ignoreCase = true)) "বাংলা" else "EN·BN",
                        containerColor = Color.Black.copy(alpha = 0.65f),
                        contentColor = Color.White,
                    )
                }
            }
        }

        Column(
            modifier = Modifier.padding(StudioSpacing.Xs),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            StudioBadgeChip(text = prompt.displayCategoryLabel)

            Text(
                text = prompt.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            // Quick icon strip: Copy, Share, Favourite (48.dp touch targets!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onCopyPrompt,
                    modifier = Modifier.testTag("copy_prompt_${prompt.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = stringResource(R.string.action_copy_prompt),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
                IconButton(
                    onClick = onSharePrompt,
                    modifier = Modifier.testTag("share_prompt_${prompt.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = stringResource(R.string.cd_share_prompt),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("favorite_prompt_${prompt.id}"),
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(
                            if (isFavorite) R.string.cd_favorite_remove else R.string.cd_favorite_add
                        ),
                        tint = if (isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }

            // Three required actions: ChatGPT, Gemini, Download (Use in Editor completely removed)
            StudioGlowButton(
                text = actionChatGptLabel,
                leadingIcon = Icons.Outlined.OpenInBrowser,
                onClick = onOpenInChatGpt,
                modifier = Modifier.fillMaxWidth(),
                minHeight = 48.dp,
                testTag = "chatgpt_prompt_${prompt.id}",
            )
            StudioGlowButton(
                text = actionGeminiLabel,
                leadingIcon = Icons.Outlined.AutoAwesome,
                onClick = onOpenInGemini,
                modifier = Modifier.fillMaxWidth(),
                minHeight = 48.dp,
                testTag = "gemini_prompt_${prompt.id}",
            )
            StudioSecondaryButton(
                text = actionDownloadLabel,
                leadingIcon = Icons.Outlined.Download,
                onClick = onDownloadImage,
                modifier = Modifier.fillMaxWidth(),
                testTag = "download_prompt_${prompt.id}",
            )
        }
    }
}
