package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.config.AppConfig
import com.example.data.model.SyncedSocialLink
import com.example.ui.components.StudioBadgeChip
import com.example.ui.components.StudioCard
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme
import com.example.viewmodel.StudioUiState

@Composable
fun DeveloperProfileScreen(
    uiState: StudioUiState,
    onBack: () -> Unit,
    onPickDeveloperPhoto: () -> Unit,
    onRemoveDeveloperPhoto: () -> Unit,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val isDark = StudioTheme.colors.isDark
    val copy = uiState.copy
    val devProfile = uiState.developerProfile

    val devName = devProfile?.name?.takeIf { it.isNotBlank() } ?: AppConfig.DEVELOPER_NAME
    val devTitle = devProfile?.title?.takeIf { it.isNotBlank() } ?: AppConfig.DEVELOPER_SUBTITLE
    val devBio = devProfile?.bio?.takeIf { it.isNotBlank() } ?: stringResource(R.string.developer_bio)
    val appDesc = devProfile?.appDescription?.takeIf { it.isNotBlank() }
        ?: uiState.appSettings?.aboutAppText?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.studio_intro)
    val remotePhotoUrl = devProfile?.photoUrl?.takeIf {
        it.startsWith("https://") || it.startsWith("http://")
    }
    val hasLocalPhoto = !uiState.developerPhotoUri.isNullOrBlank()
    val avatarModel: Any? = when {
        hasLocalPhoto -> Uri.parse(uiState.developerPhotoUri)
        remotePhotoUrl != null -> remotePhotoUrl
        else -> null
    }
    val avatarInitials = devName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "JE" }

    val socialLinksToShow = if (uiState.socialLinks.isNotEmpty()) {
        uiState.socialLinks
    } else {
        listOf(
            SyncedSocialLink("default_youtube", "youtube", stringResource(R.string.social_youtube), "", 0),
            SyncedSocialLink("default_facebook", "facebook", stringResource(R.string.social_facebook), "", 1),
            SyncedSocialLink("default_tiktok", "tiktok", stringResource(R.string.social_tiktok), "", 2),
            SyncedSocialLink("default_telegram_channel", "telegram_channel", stringResource(R.string.social_telegram_channel), "", 3),
            SyncedSocialLink("default_telegram_support", "telegram_support", stringResource(R.string.social_telegram_support), "", 4),
        )
    }

    // Distinct deeper royal-plum/indigo studio atmosphere matching Black & Purple Night / White & Purple Day
    val bgTop = if (isDark) {
        MaterialTheme.colorScheme.surfaceContainerLowest
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val bgMid = if (isDark) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    }
    val bgBottom = MaterialTheme.colorScheme.background
    val glowPrimary = StudioTheme.colors.glowPrimary
    val glowSecondary = StudioTheme.colors.glowSecondary

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(bgTop, bgMid, bgBottom),
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowPrimary.copy(alpha = if (isDark) 0.36f else 0.18f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.16f),
                        radius = size.width * 0.72f,
                    ),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.5f, size.height * 0.16f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowSecondary.copy(alpha = if (isDark) 0.22f else 0.12f), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.82f),
                        radius = size.width * 0.65f,
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.85f, size.height * 0.82f),
                )
            }
            .testTag("developer_profile_screen"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = StudioSpacing.ScreenHorizontal,
                    end = StudioSpacing.ScreenHorizontal,
                    top = StudioSpacing.Sm,
                    bottom = StudioSpacing.BottomNavSafeSpace,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar with Back navigation
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Xs),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("developer_profile_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Text(
                    text = copy.developerPageTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            Spacer(modifier = Modifier.height(StudioSpacing.Lg))

            // Glowing circular developer avatar (cloud photoUrl, local override, or monogram)
            Box(
                modifier = Modifier
                    .size(142.dp)
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    glowPrimary.copy(alpha = 0.55f),
                                    Color.Transparent,
                                ),
                            ),
                            radius = size.minDimension * 0.62f,
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(124.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        .border(
                            width = 3.dp,
                            brush = StudioTheme.colors.primaryGradientBrush,
                            shape = CircleShape,
                        )
                        .clickable(onClick = onPickDeveloperPhoto)
                        .testTag("developer_photo_picker"),
                    contentAlignment = Alignment.Center,
                ) {
                    if (avatarModel != null) {
                        AsyncImage(
                            model = avatarModel,
                            contentDescription = stringResource(R.string.cd_developer_photo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = avatarInitials,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Icon(
                                imageVector = Icons.Outlined.CameraAlt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onPickDeveloperPhoto,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("developer_photo_change_button"),
                ) {
                    Text(
                        text = stringResource(R.string.action_upload_dev_photo),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (hasLocalPhoto) {
                    TextButton(
                        onClick = onRemoveDeveloperPhoto,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("developer_photo_remove_button"),
                    ) {
                        Text(
                            text = stringResource(R.string.action_remove_dev_photo),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(StudioSpacing.Xs))

            Text(
                text = devName,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                ),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(StudioSpacing.Xxs))
            StudioBadgeChip(text = devTitle)

            Spacer(modifier = Modifier.height(StudioSpacing.Lg))

            // About Developer (placed ABOVE social buttons)
            StudioCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.92f),
                contentPadding = PaddingValues(StudioSpacing.Md),
            ) {
                Text(
                    text = copy.aboutDeveloperTitle.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(StudioSpacing.Xs))
                Text(
                    text = devBio,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Spacer(modifier = Modifier.height(StudioSpacing.Sm))

            // About This App (placed ABOVE social buttons)
            StudioCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.92f),
                contentPadding = PaddingValues(StudioSpacing.Md),
            ) {
                Text(
                    text = copy.aboutThisAppTitle.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(StudioSpacing.Xs))
                Text(
                    text = appDesc,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Spacer(modifier = Modifier.height(StudioSpacing.Xl))

            // Synced social buttons grouped together at the VERY BOTTOM
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("developer_social_section"),
                verticalArrangement = Arrangement.spacedBy(StudioSpacing.Xs),
            ) {
                Text(
                    text = copy.socialSectionTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = StudioSpacing.Xxs),
                )
                socialLinksToShow.forEach { link ->
                    DeveloperSocialButton(
                        label = link.label.ifBlank { socialLabelFallback(link.platform) },
                        icon = socialIconForPlatform(link.platform),
                        configured = link.url.isNotBlank(),
                        onClick = { onOpenUrl(link.url) },
                        testTag = "social_${link.platform}_${link.id}",
                    )
                }
            }
        }
    }
}

private fun socialIconForPlatform(platform: String): ImageVector = when (platform.lowercase()) {
    "youtube" -> Icons.Outlined.PlayArrow
    "facebook" -> Icons.Outlined.Public
    "tiktok" -> Icons.Outlined.MusicNote
    "telegram_channel" -> Icons.Outlined.Send
    "telegram_support" -> Icons.Outlined.SupportAgent
    else -> Icons.Outlined.Public
}

private fun socialLabelFallback(platform: String): String = when (platform.lowercase()) {
    "youtube" -> "YouTube Channel"
    "facebook" -> "Facebook"
    "tiktok" -> "TikTok"
    "telegram_channel" -> "Telegram Channel"
    "telegram_support" -> "Telegram Support"
    else -> "Social Link"
}

@Composable
private fun DeveloperSocialButton(
    label: String,
    icon: ImageVector,
    configured: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
        border = BorderStroke(
            width = 1.dp,
            brush = StudioTheme.colors.subtleBorderBrush,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = StudioSpacing.Md, vertical = StudioSpacing.Sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(StudioTheme.colors.primaryGradientBrush),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.width(StudioSpacing.Sm))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            if (!configured) {
                StudioBadgeChip(text = "Setup")
                Spacer(modifier = Modifier.width(StudioSpacing.Xs))
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
