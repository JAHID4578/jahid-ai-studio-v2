package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.EditorAdjustments
import com.example.data.model.StudioProject
import com.example.data.model.StudioToolId
import com.example.data.repository.StudioCatalog
import com.example.ui.components.StudioBadgeChip
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioEmptyState
import com.example.ui.components.StudioGlowButton
import com.example.ui.theme.StudioSpacing
import com.example.viewmodel.StudioUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProjectsScreen(
    uiState: StudioUiState,
    onImportPhotoClick: () -> Unit,
    onOpenProject: (StudioProject) -> Unit,
    onDeleteProject: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var pendingDeleteProject by remember { mutableStateOf<StudioProject?>(null) }
    val dateFormatter = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("projects_screen"),
        contentPadding = PaddingValues(
            start = StudioSpacing.ScreenHorizontal,
            end = StudioSpacing.ScreenHorizontal,
            top = StudioSpacing.Sm,
            bottom = StudioSpacing.BottomNavSafeSpace,
        ),
        verticalArrangement = Arrangement.spacedBy(StudioSpacing.Md),
    ) {
        item(key = "projects_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    StudioBadgeChip(text = "${uiState.projects.size} Local Drafts")
                    Spacer(modifier = Modifier.height(StudioSpacing.Xxs))
                    Text(
                        text = stringResource(R.string.nav_projects),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                StudioGlowButton(
                    text = "New",
                    leadingIcon = Icons.Outlined.AddPhotoAlternate,
                    onClick = onImportPhotoClick,
                    testTag = "projects_import_button",
                )
            }
        }

        if (uiState.projects.isEmpty()) {
            item(key = "projects_empty") {
                StudioEmptyState(
                    title = stringResource(R.string.empty_projects_title),
                    body = stringResource(R.string.empty_projects_body),
                    showIllustration = true,
                    actionLabel = stringResource(R.string.action_import_photo),
                    onActionClick = onImportPhotoClick,
                    actionTestTag = "projects_empty_import_button",
                )
            }
        } else {
            items(uiState.projects, key = { it.id }) { project ->
                val tool = StudioCatalog.toolById(StudioToolId.fromArg(project.toolIdArg))
                val filter = remember(project.brightness, project.contrast, project.saturation) {
                    buildAdjustmentColorFilter(
                        EditorAdjustments(
                            brightness = project.brightness,
                            contrast = project.contrast,
                            saturation = project.saturation,
                        )
                    )
                }
                StudioCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("project_card_${project.id}"),
                    contentPadding = PaddingValues(StudioSpacing.Sm),
                    onClick = { onOpenProject(project) },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(StudioSpacing.Sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(86.dp)
                                .aspectRatio(1f)
                                .clip(MaterialTheme.shapes.medium),
                        ) {
                            AsyncImage(
                                model = Uri.parse(project.imageUri),
                                contentDescription = project.title,
                                colorFilter = filter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(StudioSpacing.Xxs),
                        ) {
                            StudioBadgeChip(text = tool.categoryLabel)
                            Text(
                                text = project.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = project.attachedPromptTitle ?: dateFormatter.format(Date(project.createdAtMillis)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(
                            onClick = { pendingDeleteProject = project },
                            modifier = Modifier.testTag("delete_project_${project.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_delete_project),
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    pendingDeleteProject?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteProject = null },
            title = { Text("Remove project?") },
            text = { Text("This removes \"${target.title}\" from your studio drafts without deleting the original photo from your device gallery.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteProject(target.id)
                        pendingDeleteProject = null
                    }
                ) {
                    Text(
                        text = stringResource(R.string.action_delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteProject = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}
