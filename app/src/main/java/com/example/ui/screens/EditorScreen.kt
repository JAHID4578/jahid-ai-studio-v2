package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.EditorAdjustments
import com.example.data.model.PromptItem
import com.example.data.model.StudioToolId
import com.example.data.model.StylePreset
import com.example.data.repository.StudioCatalog
import com.example.ui.components.StudioBadgeChip
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioEmptyState
import com.example.ui.components.StudioGlowButton
import com.example.ui.components.StudioSecondaryButton
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme
import com.example.viewmodel.StudioUiState
import kotlin.math.roundToInt

/**
 * Computes a real-time ColorMatrix combining brightness, contrast, and saturation.
 */
fun buildAdjustmentColorFilter(adjustments: EditorAdjustments): ColorFilter {
    val c = adjustments.contrast
    val b = adjustments.brightness * 255f
    val translate = (-0.5f * c + 0.5f) * 255f + b

    val contrastMatrix = ColorMatrix(
        floatArrayOf(
            c, 0f, 0f, 0f, translate,
            0f, c, 0f, 0f, translate,
            0f, 0f, c, 0f, translate,
            0f, 0f, 0f, 1f, 0f,
        )
    )
    val satMatrix = ColorMatrix().apply { setToSaturation(adjustments.saturation) }
    contrastMatrix.timesAssign(satMatrix)
    return ColorFilter.colorMatrix(contrastMatrix)
}

@Composable
fun EditorScreen(
    uiState: StudioUiState,
    onSelectTool: (StudioToolId) -> Unit,
    onImportPhotoClick: () -> Unit,
    onApplyPreset: (StylePreset) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onContrastChange: (Float) -> Unit,
    onSaturationChange: (Float) -> Unit,
    onStudioTintChange: (Float) -> Unit,
    onResetAdjustments: () -> Unit,
    onSaveProject: () -> Unit,
    onCopyPrompt: (PromptItem) -> Unit,
    onClearAttachedPrompt: () -> Unit,
    canRequestAds: Boolean = false,
    onWatchRewardedAd: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var showRewardedDialog by remember { mutableStateOf(false) }
    val activeTool = remember(uiState.selectedToolId) {
        StudioCatalog.toolById(uiState.selectedToolId)
    }
    val colorFilter = remember(uiState.adjustments) {
        buildAdjustmentColorFilter(uiState.adjustments)
    }
    val previewAspect = remember(uiState.defaultAspectRatio) {
        when (uiState.defaultAspectRatio) {
            "1:1" -> 1f
            "3:4" -> 3f / 4f
            "16:9" -> 16f / 9f
            "9:16" -> 9f / 14f
            else -> 4f / 5f
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("editor_screen"),
        contentPadding = PaddingValues(
            start = StudioSpacing.ScreenHorizontal,
            end = StudioSpacing.ScreenHorizontal,
            top = StudioSpacing.Sm,
            bottom = StudioSpacing.BottomNavSafeSpace,
        ),
        verticalArrangement = Arrangement.spacedBy(StudioSpacing.Md),
    ) {
        // Screen Header
        item(key = "editor_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    StudioBadgeChip(text = activeTool.categoryLabel)
                    Spacer(modifier = Modifier.height(StudioSpacing.Xxs))
                    Text(
                        text = activeTool.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = activeTool.shortDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (uiState.activePhotoUri != null) {
                    StudioSecondaryButton(
                        text = "Replace",
                        leadingIcon = Icons.Outlined.AddPhotoAlternate,
                        onClick = onImportPhotoClick,
                        testTag = "editor_replace_photo_button",
                    )
                }
            }
        }

        // Tool Switcher Strip
        item(key = "tool_switcher") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Xs)) {
                items(uiState.allTools, key = { it.id.routeArg }) { tool ->
                    val selected = tool.id == uiState.selectedToolId
                    Surface(
                        shape = CircleShape,
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                        border = BorderStroke(
                            width = if (selected) 1.25.dp else 1.dp,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(CircleShape)
                            .clickable { onSelectTool(tool.id) }
                            .testTag("editor_tool_chip_${tool.id.routeArg}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = StudioSpacing.Md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Xs),
                        ) {
                            Icon(
                                imageVector = tool.icon,
                                contentDescription = null,
                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = tool.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Stage 1 Honest Status Banner
        item(key = "stage_notice") {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(StudioSpacing.Sm),
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.stage_one_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Attached Prompt Chip Card
        uiState.attachedPrompt?.let { prompt ->
            item(key = "attached_prompt") {
                StudioCard(
                    highlighted = true,
                    contentPadding = PaddingValues(StudioSpacing.Sm),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ATTACHED PROMPT · ${prompt.aspectRatio}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = prompt.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        IconButton(onClick = { onCopyPrompt(prompt) }) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = stringResource(R.string.action_copy_prompt),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        IconButton(onClick = onClearAttachedPrompt) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = stringResource(R.string.action_clear),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Text(
                        text = prompt.promptText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Main Workspace Canvas
        if (uiState.activePhotoUri == null) {
            item(key = "editor_empty_canvas") {
                StudioEmptyState(
                    title = "Import a Photo to Open Studio",
                    body = "Select any photo from your gallery to preview live exposure, contrast, saturation, and violet studio color grading.",
                    showIllustration = true,
                    actionLabel = stringResource(R.string.action_import_photo),
                    onActionClick = onImportPhotoClick,
                    actionTestTag = "editor_import_photo_button",
                )
            }
        } else {
            item(key = "editor_preview_canvas") {
                val glowTint = StudioTheme.colors.glowPrimary
                StudioCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    contentPadding = PaddingValues(StudioSpacing.Xs),
                    highlighted = true,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(previewAspect.coerceIn(0.65f, 1.78f))
                            .clip(MaterialTheme.shapes.large)
                            .background(Color.Black),
                    ) {
                        AsyncImage(
                            model = Uri.parse(uiState.activePhotoUri),
                            contentDescription = stringResource(R.string.cd_imported_photo),
                            colorFilter = colorFilter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        if (uiState.adjustments.studioTint > 0.01f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(glowTint.copy(alpha = uiState.adjustments.studioTint)),
                            )
                        }
                        if (uiState.showStudioGrid) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val gridColor = Color.White.copy(alpha = 0.24f)
                                drawLine(gridColor, Offset(size.width / 3f, 0f), Offset(size.width / 3f, size.height), 1f)
                                drawLine(gridColor, Offset(size.width * 2f / 3f, 0f), Offset(size.width * 2f / 3f, size.height), 1f)
                                drawLine(gridColor, Offset(0f, size.height / 3f), Offset(size.width, size.height / 3f), 1f)
                                drawLine(gridColor, Offset(0f, size.height * 2f / 3f), Offset(size.width, size.height * 2f / 3f), 1f)
                            }
                        }
                        StudioBadgeChip(
                            text = "${uiState.adjustments.presetName} · ${uiState.defaultAspectRatio}",
                            containerColor = Color.Black.copy(alpha = 0.55f),
                            contentColor = Color.White,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(StudioSpacing.Sm),
                        )
                    }
                }
            }

            // Style Preset Selector (includes optional bonus presets when unlocked via Rewarded Ad)
            item(key = "style_presets") {
                val availablePresets = remember(uiState.rewardedPresetsUnlocked) {
                    if (uiState.rewardedPresetsUnlocked) {
                        StudioCatalog.stylePresets + StudioCatalog.bonusProPresets
                    } else {
                        StudioCatalog.stylePresets
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(StudioSpacing.Xs)) {
                    Text(
                        text = "Live Studio Presets",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Xs)) {
                        items(availablePresets, key = { it.id }) { preset ->
                            val selected = uiState.adjustments.presetName == preset.label
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onApplyPreset(preset) }
                                    .testTag("preset_${preset.id}"),
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = StudioSpacing.Md),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = preset.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Optional Rewarded Ad Card (never forces watching; all standard tools stay free)
            val showRewardedCard = canRequestAds &&
                uiState.adConfig.shouldShowAds(uiState.appSettings?.maintenanceMode == true) &&
                uiState.adConfig.rewardedEnabled
            if (showRewardedCard || uiState.rewardedPresetsUnlocked) {
                item(key = "optional_rewarded_presets") {
                    StudioCard(
                        highlighted = uiState.rewardedPresetsUnlocked,
                        contentPadding = PaddingValues(StudioSpacing.Md),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_rewarded_card"),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Sm),
                        ) {
                            Icon(
                                imageVector = if (uiState.rewardedPresetsUnlocked) {
                                    Icons.Outlined.Verified
                                } else {
                                    Icons.Outlined.AutoAwesome
                                },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(
                                        if (uiState.rewardedPresetsUnlocked) {
                                            R.string.rewarded_card_unlocked
                                        } else {
                                            R.string.rewarded_card_title
                                        }
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = stringResource(
                                        if (uiState.rewardedPresetsUnlocked) {
                                            R.string.rewarded_card_unlocked_subtitle
                                        } else {
                                            R.string.rewarded_card_subtitle
                                        }
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        if (!uiState.rewardedPresetsUnlocked && showRewardedCard) {
                            Spacer(modifier = Modifier.height(StudioSpacing.Sm))
                            StudioSecondaryButton(
                                text = stringResource(R.string.rewarded_watch_cta),
                                leadingIcon = Icons.Outlined.PlayCircleOutline,
                                onClick = { showRewardedDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "editor_watch_rewarded_button",
                            )
                        }
                    }
                }
            }

            // Live On-Device Adjustment Sliders
            item(key = "adjustments_panel") {
                StudioCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(StudioSpacing.Md),
                ) {
                    Text(
                        text = "On-Device Tone Adjustments",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(StudioSpacing.Sm))
                    StudioAdjustmentSlider(
                        label = "Brightness",
                        valueLabel = "${(uiState.adjustments.brightness * 100).roundToInt()}%",
                        value = uiState.adjustments.brightness,
                        valueRange = -0.35f..0.35f,
                        onValueChange = onBrightnessChange,
                    )
                    StudioAdjustmentSlider(
                        label = "Contrast",
                        valueLabel = "${(uiState.adjustments.contrast * 100).roundToInt()}%",
                        value = uiState.adjustments.contrast,
                        valueRange = 0.65f..1.55f,
                        onValueChange = onContrastChange,
                    )
                    StudioAdjustmentSlider(
                        label = "Saturation",
                        valueLabel = "${(uiState.adjustments.saturation * 100).roundToInt()}%",
                        value = uiState.adjustments.saturation,
                        valueRange = 0f..1.85f,
                        onValueChange = onSaturationChange,
                    )
                    StudioAdjustmentSlider(
                        label = "Violet Studio Tint",
                        valueLabel = "${(uiState.adjustments.studioTint * 100).roundToInt()}%",
                        value = uiState.adjustments.studioTint,
                        valueRange = 0f..0.35f,
                        onValueChange = onStudioTintChange,
                    )
                    Spacer(modifier = Modifier.height(StudioSpacing.Sm))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Xs),
                    ) {
                        StudioSecondaryButton(
                            text = "Reset",
                            leadingIcon = Icons.Outlined.Refresh,
                            onClick = onResetAdjustments,
                            modifier = Modifier.weight(1f),
                            testTag = "editor_reset_button",
                        )
                        StudioGlowButton(
                            text = "Save Project",
                            leadingIcon = Icons.Outlined.Save,
                            onClick = onSaveProject,
                            modifier = Modifier.weight(1.3f),
                            testTag = "editor_save_project_button",
                        )
                    }
                }
            }
        }
    }

    if (showRewardedDialog) {
        AlertDialog(
            onDismissRequest = { showRewardedDialog = false },
            title = { Text(stringResource(R.string.rewarded_dialog_title)) },
            text = { Text(stringResource(R.string.rewarded_dialog_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRewardedDialog = false
                        onWatchRewardedAd()
                    },
                    modifier = Modifier.testTag("rewarded_confirm_button"),
                ) {
                    Text(stringResource(R.string.rewarded_dialog_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showRewardedDialog = false }) {
                    Text(stringResource(R.string.rewarded_dialog_cancel))
                }
            },
        )
    }
}

@Composable
private fun StudioAdjustmentSlider(
    label: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            ),
        )
    }
}
