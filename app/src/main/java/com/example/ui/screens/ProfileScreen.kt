package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.config.AppConfig
import com.example.data.repository.StudioCatalog
import com.example.ui.components.StudioBadgeChip
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioLogoMark
import com.example.ui.components.StudioSecondaryButton
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme
import com.example.viewmodel.StudioUiState

@Composable
fun ProfileScreen(
    uiState: StudioUiState,
    onOpenDeveloperProfile: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onShareApp: () -> Unit,
    onRateApp: () -> Unit,
    onSelectDefaultRatio: (String) -> Unit,
    onToggleStudioGrid: (Boolean) -> Unit,
    onResetSettings: () -> Unit,
    onSignOutClick: (() -> Unit)? = null,
    onSelectLanguage: (String) -> Unit = {},
    isPrivacyOptionsRequired: Boolean = false,
    onOpenPrivacyChoices: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val copy = uiState.copy
    var showResetDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("profile_screen"),
        contentPadding = PaddingValues(
            start = StudioSpacing.ScreenHorizontal,
            end = StudioSpacing.ScreenHorizontal,
            top = StudioSpacing.Sm,
            bottom = StudioSpacing.BottomNavSafeSpace,
        ),
        verticalArrangement = Arrangement.spacedBy(StudioSpacing.Md),
    ) {
        // 1. Studio Workspace Summary Banner (No duplicate theme switcher here)
        item(key = "profile_brand") {
            StudioCard(
                highlighted = true,
                contentPadding = PaddingValues(StudioSpacing.Lg),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Md),
                ) {
                    StudioLogoMark(size = 56.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        StudioBadgeChip(
                            text = if (uiState.cloudSyncActive) "Cloud Synced" else "Local Workspace",
                        )
                        Spacer(modifier = Modifier.height(StudioSpacing.Xxs))
                        Text(
                            text = uiState.signedInName?.takeIf { it.isNotBlank() }
                                ?: stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = uiState.signedInEmail?.takeIf { it.isNotBlank() }
                                ?: stringResource(R.string.tagline),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(StudioSpacing.Md))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Sm),
                ) {
                    StatTile(
                        value = uiState.projects.size.toString(),
                        label = "Drafts",
                        modifier = Modifier.weight(1f),
                    )
                    StatTile(
                        value = uiState.favoritePromptIds.size.toString(),
                        label = "Favourites",
                        modifier = Modifier.weight(1f),
                    )
                    StatTile(
                        value = uiState.allPrompts.size.toString(),
                        label = "Prompts",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // 2. Separate button opening the dedicated Developer Profile page ("ডেভলপার পরিচয়")
        item(key = "developer_identity_entry") {
            StudioCard(
                highlighted = true,
                contentPadding = PaddingValues(StudioSpacing.Md),
                onClick = onOpenDeveloperProfile,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_developer_profile_button"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Sm),
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(StudioTheme.colors.primaryGradientBrush),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PersonOutline,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = copy.developerPageTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.developer_identity_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        // 2b. Language Switcher (shown when allowed by Admin Panel)
        if (uiState.appSettings?.allowUserLanguageSwitch != false) {
            item(key = "language_switcher") {
                StudioCard(contentPadding = PaddingValues(StudioSpacing.Md)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Sm),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Language,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = copy.languageLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(modifier = Modifier.height(StudioSpacing.Sm))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Xs),
                    ) {
                        listOf("en" to copy.languageEn, "bn" to copy.languageBn).forEach { (code, label) ->
                            val selected = uiState.activeLanguage == code
                            Surface(
                                shape = CircleShape,
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(CircleShape)
                                    .clickable { onSelectLanguage(code) }
                                    .testTag("language_option_$code"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Studio Editor Defaults
        item(key = "studio_defaults") {
            StudioCard(contentPadding = PaddingValues(StudioSpacing.Md)) {
                Text(
                    text = "Studio Editor Defaults",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(StudioSpacing.Sm))
                Text(
                    text = "Default Canvas Ratio",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(StudioSpacing.Xs))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Xs)) {
                    items(StudioCatalog.aspectRatioOptions, key = { it }) { ratio ->
                        val selected = uiState.defaultAspectRatio == ratio
                        Surface(
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(CircleShape)
                                .clickable { onSelectDefaultRatio(ratio) }
                                .testTag("ratio_option_$ratio"),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = StudioSpacing.Md),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = ratio,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(StudioSpacing.Md))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Sm),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.GridOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Column {
                            Text(
                                text = "Composition Grid",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Show rule-of-thirds overlay in AI Editor",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Switch(
                        checked = uiState.showStudioGrid,
                        onCheckedChange = onToggleStudioGrid,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier.testTag("studio_grid_switch"),
                    )
                }
            }
        }

        // 4. App Information (Developer Support & placeholder Gmail removed completely)
        item(key = "app_info_section") {
            Column(verticalArrangement = Arrangement.spacedBy(StudioSpacing.Xs)) {
                Text(
                    text = "App Info",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                StudioCard(contentPadding = PaddingValues(vertical = StudioSpacing.Xxs)) {
                    InfoActionRow(
                        title = stringResource(R.string.info_about_app),
                        subtitle = "Learn about Jahid AI Studio",
                        icon = Icons.Outlined.Info,
                        onClick = { showAboutDialog = true },
                        testTag = "info_about_app",
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    InfoActionRow(
                        title = stringResource(R.string.info_privacy_policy),
                        subtitle = "How your local photos & preferences are handled",
                        icon = Icons.Outlined.PrivacyTip,
                        onClick = { showPrivacyDialog = true },
                        testTag = "info_privacy_policy",
                    )
                    if (isPrivacyOptionsRequired) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        InfoActionRow(
                            title = stringResource(R.string.ad_privacy_choices),
                            subtitle = stringResource(R.string.ad_privacy_choices_desc),
                            icon = Icons.Outlined.PrivacyTip,
                            onClick = onOpenPrivacyChoices,
                            testTag = "info_ad_privacy_choices",
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    InfoActionRow(
                        title = stringResource(R.string.info_share_app),
                        subtitle = "Invite creators to Jahid AI Studio",
                        icon = Icons.Outlined.Share,
                        onClick = onShareApp,
                        testTag = "info_share_app",
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    InfoActionRow(
                        title = stringResource(R.string.info_rate_app),
                        subtitle = "Rate on Google Play",
                        icon = Icons.Outlined.StarOutline,
                        onClick = onRateApp,
                        testTag = "info_rate_app",
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .padding(horizontal = StudioSpacing.Md, vertical = StudioSpacing.Sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Sm),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Verified,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = stringResource(R.string.info_app_version),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        StudioBadgeChip(
                            text = uiState.appSettings?.appVersionDisplay?.takeIf { it.isNotBlank() }
                                ?: "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                        )
                    }
                }
            }
        }

        // 5. Reset Studio Preferences & Account Sign Out
        item(key = "reset_section") {
            Column(verticalArrangement = Arrangement.spacedBy(StudioSpacing.Xs)) {
                StudioSecondaryButton(
                    text = "Reset Studio Preferences",
                    leadingIcon = Icons.Outlined.RestartAlt,
                    onClick = { showResetDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "reset_preferences_button",
                )
                if (onSignOutClick != null) {
                    StudioSecondaryButton(
                        text = copy.actionSignOut,
                        onClick = onSignOutClick,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "sign_out_button",
                    )
                }
            }
        }
    }

    if (showAboutDialog) {
        val syncedAbout = uiState.appSettings?.aboutAppText?.takeIf { it.isNotBlank() }
        val syncedSupport = uiState.appSettings?.supportInfo?.takeIf { it.isNotBlank() }
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = {
                Text(
                    uiState.appSettings?.appName?.takeIf { it.isNotBlank() }
                        ?: stringResource(R.string.app_name)
                )
            },
            text = {
                val baseText = syncedAbout
                    ?: ("Created by ${uiState.developerProfile?.name?.takeIf { it.isNotBlank() } ?: AppConfig.DEVELOPER_NAME} " +
                        "(${uiState.developerProfile?.title?.takeIf { it.isNotBlank() } ?: AppConfig.DEVELOPER_SUBTITLE}).\n\n" +
                        "Version ${BuildConfig.VERSION_NAME} includes the centralized Black & Purple / White & Purple design system, " +
                        "two-column Boys & Girls prompt galleries with full-screen zoom viewer, ChatGPT / Gemini / Download actions, and local studio preview tools.")
                Text(
                    if (syncedSupport != null) "$baseText\n\nSupport: $syncedSupport" else baseText
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Close")
                }
            },
        )
    }

    if (showPrivacyDialog) {
        val syncedPrivacy = uiState.appSettings?.privacyPolicyText?.takeIf { it.isNotBlank() }
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text(stringResource(R.string.info_privacy_policy)) },
            text = {
                Text(
                    syncedPrivacy
                        ?: ("JAHID AI STUDIO stores your theme choice, language preference, favourite prompts, developer profile photo reference, " +
                            "and project drafts locally on your device using Android DataStore. Downloaded prompt images are saved directly to your device Gallery.")
                )
            },
            confirmButton = if (uiState.effectivePrivacyPolicyUrl.isNotBlank()) {
                {
                    TextButton(
                        onClick = {
                            showPrivacyDialog = false
                            onOpenUrl(uiState.effectivePrivacyPolicyUrl)
                        }
                    ) {
                        Text("Open Web Policy")
                    }
                }
            } else {
                {
                    TextButton(onClick = { showPrivacyDialog = false }) {
                        Text("Close")
                    }
                }
            },
            dismissButton = if (uiState.effectivePrivacyPolicyUrl.isNotBlank()) {
                {
                    TextButton(onClick = { showPrivacyDialog = false }) {
                        Text("Close")
                    }
                }
            } else null,
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset studio preferences?") },
            text = { Text("Restores default canvas ratio (4:5), framing grid, and Night Mode. Your saved projects, favourites, and developer photo will stay untouched.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetSettings()
                        showResetDialog = false
                    }
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun StatTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(vertical = StudioSpacing.Sm, horizontal = StudioSpacing.Xs),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun InfoActionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = StudioSpacing.Md, vertical = StudioSpacing.Sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Sm),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
        )
    }
}
