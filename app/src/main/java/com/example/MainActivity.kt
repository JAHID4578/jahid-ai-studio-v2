package com.example

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.config.AppConfig
import com.example.data.model.PromptItem
import com.example.data.preferences.StudioPreferencesRepository
import com.example.ui.components.StudioAmbientBackground
import com.example.ui.navigation.StudioDestination
import com.example.ui.screens.DeveloperProfileScreen
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.PromptsScreen
import com.example.ui.theme.JahidAIStudioTheme
import com.example.ui.theme.ThemeMode
import com.example.util.OpenLinkResult
import com.example.util.PromptActionsHelper
import com.example.viewmodel.StudioViewModel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import com.example.ads.ConsentManager
import com.example.ads.StudioAdManager
import com.example.data.firebase.AuthManager
import com.example.data.firebase.AuthResult
import com.example.data.firebase.StudioFirestoreRepository
import com.example.data.firebase.findActivity
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioSecondaryButton
import com.example.ui.screens.AuthScreen
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var consentManager: ConsentManager
    private lateinit var studioAdManager: StudioAdManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        consentManager = ConsentManager(applicationContext)
        studioAdManager = StudioAdManager(applicationContext)
        consentManager.requestConsentInfo(this)

        val preferencesRepository = StudioPreferencesRepository(applicationContext)
        val authManager = AuthManager(applicationContext)
        val firestoreRepository = StudioFirestoreRepository(applicationContext)

        setContent {
            val prefs by preferencesRepository.preferencesFlow.collectAsStateWithLifecycle(
                initialValue = null,
            )
            val themeMode = prefs?.themeMode ?: ThemeMode.NIGHT

            var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }
            var authBusy by remember { mutableStateOf(false) }
            var authError by remember { mutableStateOf<String?>(null) }
            var autoSignInAttempted by remember { mutableStateOf(false) }
            val scope = rememberCoroutineScope()
            val context = LocalContext.current

            DisposableEffect(Unit) {
                val listener = FirebaseAuth.AuthStateListener { auth ->
                    currentUser = auth.currentUser
                }
                Firebase.auth.addAuthStateListener(listener)
                onDispose { Firebase.auth.removeAuthStateListener(listener) }
            }

            LaunchedEffect(currentUser?.uid) {
                val user = currentUser
                if (user != null) {
                    firestoreRepository.upsertUserProfile(user)
                } else if (!autoSignInAttempted) {
                    autoSignInAttempted = true
                    val activity = context.findActivity()
                    if (activity != null) {
                        authBusy = true
                        when (val result = authManager.attemptAutoSignIn(activity)) {
                            is AuthResult.Success -> authError = null
                            is AuthResult.Failure -> authError = null
                            AuthResult.Cancelled,
                            AuthResult.NoAuthorizedCredential -> Unit
                        }
                        authBusy = false
                    }
                }
            }

            JahidAIStudioTheme(themeMode = themeMode) {
                val signedInUser = currentUser
                if (signedInUser == null) {
                    AuthScreen(
                        isLoading = authBusy,
                        errorMessage = authError,
                        onGoogleSignInClick = {
                            val activity = context.findActivity() ?: return@AuthScreen
                            scope.launch {
                                authBusy = true
                                authError = null
                                when (val result = authManager.signInWithGoogle(activity)) {
                                    is AuthResult.Success -> authError = null
                                    AuthResult.Cancelled -> Unit
                                    AuthResult.NoAuthorizedCredential -> {
                                        authError = "No Google account available on this device."
                                    }
                                    is AuthResult.Failure -> {
                                        authError = result.message
                                    }
                                }
                                authBusy = false
                            }
                        },
                    )
                } else {
                    key(signedInUser.uid) {
                        val viewModel: StudioViewModel = viewModel(
                            key = "studio_vm_${signedInUser.uid}",
                            factory = StudioViewModel.Factory(
                                preferencesRepository = preferencesRepository,
                                firestoreRepository = firestoreRepository,
                                signedInUid = signedInUser.uid,
                                signedInEmail = signedInUser.email,
                                signedInName = signedInUser.displayName,
                            ),
                        )
                        JahidAIStudioApp(
                            viewModel = viewModel,
                            consentManager = consentManager,
                            adManager = studioAdManager,
                            onSignOut = {
                                scope.launch {
                                    authManager.signOut()
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        if (::studioAdManager.isInitialized) {
            studioAdManager.release()
        }
        super.onDestroy()
    }
}

@Composable
private fun JahidAIStudioApp(
    viewModel: StudioViewModel,
    consentManager: ConsentManager,
    adManager: StudioAdManager,
    onSignOut: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val canRequestAds by consentManager.canRequestAds.collectAsStateWithLifecycle()
    val isPrivacyOptionsRequired by consentManager.isPrivacyOptionsRequired.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val promptCopiedText = stringResource(R.string.prompt_copied_toast)
    val openingChatGptText = stringResource(R.string.prompt_copied_opening_chatgpt)
    val openingGeminiText = stringResource(R.string.prompt_copied_opening_gemini)
    val imageDownloadedText = stringResource(R.string.image_downloaded_toast)
    val imageDownloadFailedText = stringResource(R.string.image_download_failed_toast)
    val storageDeniedText = stringResource(R.string.storage_permission_denied_toast)
    val projectSavedText = stringResource(R.string.project_saved_toast)
    val projectDeletedText = stringResource(R.string.project_deleted_toast)
    val settingsResetText = stringResource(R.string.settings_reset_toast)
    val linkNotConfiguredText = stringResource(R.string.link_not_configured_toast_cloud)
    val linkUnavailableText = stringResource(R.string.link_unavailable_toast)
    val devPhotoUpdatedText = stringResource(R.string.dev_photo_updated_toast)
    val devPhotoRemovedText = stringResource(R.string.dev_photo_removed_toast)
    val themeNightLabel = stringResource(R.string.theme_night)
    val themeDayLabel = stringResource(R.string.theme_day)
    val themeSystemLabel = stringResource(R.string.theme_system)
    val rewardedUnlockedText = stringResource(R.string.rewarded_unlocked_toast)
    val adUnavailableText = stringResource(R.string.ad_unavailable_toast)
    val privacyUpdatedText = stringResource(R.string.ad_privacy_updated_toast)
    val privacyUnavailableText = stringResource(R.string.ad_privacy_unavailable_toast)

    val isMaintenance = uiState.appSettings?.maintenanceMode == true
    LaunchedEffect(canRequestAds, uiState.adConfig, isMaintenance) {
        adManager.preloadIfEligible(
            settings = uiState.adConfig,
            canRequestAds = canRequestAds,
            isMaintenanceMode = isMaintenance,
        )
    }

    var pendingDownloadPrompt by remember { mutableStateOf<PromptItem?>(null) }

    val performGalleryDownload: (PromptItem) -> Unit = { prompt ->
        scope.launch {
            val remoteUrl = prompt.imageUrl
            val result = if (!remoteUrl.isNullOrBlank()) {
                PromptActionsHelper.saveUrlToGallery(
                    context = context,
                    imageUrl = remoteUrl,
                    fileBaseName = prompt.id,
                )
            } else {
                PromptActionsHelper.saveDrawableToGallery(
                    context = context,
                    drawableRes = prompt.previewRes,
                    fileBaseName = prompt.id,
                )
            }
            if (result.isSuccess) {
                viewModel.showMessage(imageDownloadedText)
            } else {
                viewModel.showMessage(imageDownloadFailedText)
            }
        }
    }

    val legacyStoragePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val pending = pendingDownloadPrompt
        pendingDownloadPrompt = null
        if (granted && pending != null) {
            performGalleryDownload(pending)
        } else if (!granted) {
            viewModel.showMessage(storageDeniedText)
        }
    }

    val downloadPromptImage: (PromptItem) -> Unit = { prompt ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            performGalleryDownload(prompt)
        } else {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                performGalleryDownload(prompt)
            } else {
                pendingDownloadPrompt = prompt
                legacyStoragePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }
    }

    val navigateToTab: (StudioDestination) -> Unit = { destination ->
        if (destination == StudioDestination.PROMPTS) {
            viewModel.openPromptHub()
        }
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            viewModel.onPhotoPicked(uri.toString())
            navigateToTab(StudioDestination.EDITOR)
        }
    }

    val developerPhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            viewModel.setDeveloperPhotoUri(uri.toString(), devPhotoUpdatedText)
        }
    }

    val launchPhotoPicker: () -> Unit = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val launchDevPhotoPicker: () -> Unit = {
        developerPhotoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val copyFullPromptToClipboard: (PromptItem, String?) -> Unit = { prompt, message ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(prompt.title, prompt.promptText))
        if (message != null) {
            viewModel.showMessage(message)
        }
    }

    val openInChatGpt: (PromptItem) -> Unit = { prompt ->
        copyFullPromptToClipboard(prompt, null)
        val opened = PromptActionsHelper.openAiAssistant(
            context = context,
            packageName = AppConfig.CHATGPT_PACKAGE,
            webFallbackUrl = AppConfig.CHATGPT_WEB_URL,
        )
        viewModel.showMessage(if (opened) openingChatGptText else promptCopiedText)
    }

    val openInGemini: (PromptItem) -> Unit = { prompt ->
        copyFullPromptToClipboard(prompt, null)
        val opened = PromptActionsHelper.openAiAssistant(
            context = context,
            packageName = AppConfig.GEMINI_PACKAGE,
            webFallbackUrl = AppConfig.GEMINI_WEB_URL,
        )
        viewModel.showMessage(if (opened) openingGeminiText else promptCopiedText)
    }

    val sharePrompt: (PromptItem) -> Unit = { prompt ->
        val shareText = "${prompt.title} (${prompt.displayCategoryLabel} · ${prompt.audience.label})\n\n${prompt.promptText}\n\n— Shared from JAHID AI STUDIO"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, prompt.title)
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "Share Prompt"))
        }.onFailure {
            viewModel.showMessage(linkUnavailableText)
        }
    }

    val openConfiguredUrl: (String) -> Unit = { url ->
        when (PromptActionsHelper.openConfiguredUrl(context, url)) {
            OpenLinkResult.OPENED -> Unit
            OpenLinkResult.UNCONFIGURED -> viewModel.showMessage(linkNotConfiguredText)
            OpenLinkResult.NO_HANDLER -> viewModel.showMessage(linkUnavailableText)
        }
    }

    val shareApp: () -> Unit = {
        val shareBody = if (AppConfig.SHARE_APP_URL.isNotBlank()) {
            "Explore JAHID AI STUDIO — futuristic AI photo editing workspace with curated Boys & Girls prompt galleries.\n${AppConfig.SHARE_APP_URL}"
        } else {
            "Explore JAHID AI STUDIO — futuristic AI photo editing workspace with curated Boys & Girls prompt galleries."
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "JAHID AI STUDIO")
            putExtra(Intent.EXTRA_TEXT, shareBody)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "Share JAHID AI STUDIO"))
        }.onFailure {
            viewModel.showMessage(linkUnavailableText)
        }
    }

    val rateApp: () -> Unit = {
        val marketIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("market://details?id=${context.packageName}"),
        )
        runCatching {
            context.startActivity(marketIntent)
        }.onFailure {
            openConfiguredUrl("https://play.google.com/store/apps/details?id=${context.packageName}")
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearMessage()
    }

    JahidAIStudioTheme(
        themeMode = uiState.themeMode,
        fontStyle = uiState.activeFontStyle,
        fontScale = uiState.activeFontScale,
        language = uiState.activeLanguage,
    ) {
        val copy = uiState.copy
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: StudioDestination.HOME.route
        val dividerColor = MaterialTheme.colorScheme.outlineVariant

        if (!uiState.userAccountActive) {
            StudioAmbientBackground {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    StudioCard(highlighted = true, contentPadding = PaddingValues(24.dp)) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = copy.blockedTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = uiState.userAccessStatus.blockReason.takeIf { it.isNotBlank() }
                                    ?: copy.blockedBody,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            StudioSecondaryButton(
                                text = copy.actionSignOut,
                                onClick = onSignOut,
                                testTag = "disabled_sign_out_button",
                            )
                        }
                    }
                }
            }
            return@JahidAIStudioTheme
        }

        if (uiState.appSettings?.maintenanceMode == true) {
            StudioAmbientBackground {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    StudioCard(highlighted = true, contentPadding = PaddingValues(24.dp)) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = copy.maintenanceTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = uiState.appSettings?.maintenanceMessage?.takeIf { it.isNotBlank() }
                                    ?: copy.maintenanceBody,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            StudioSecondaryButton(
                                text = copy.actionSignOut,
                                onClick = onSignOut,
                                testTag = "maintenance_sign_out_button",
                            )
                        }
                    }
                }
            }
            return@JahidAIStudioTheme
        }

        StudioAmbientBackground {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.96f),
                        tonalElevation = 0.dp,
                        modifier = Modifier.drawBehind {
                            drawLine(
                                color = dividerColor,
                                start = Offset(0f, 0f),
                                end = Offset(size.width, 0f),
                                strokeWidth = 1.dp.toPx(),
                            )
                        },
                    ) {
                        StudioDestination.entries.forEach { destination ->
                            val selected = currentRoute == destination.route ||
                                (destination == StudioDestination.PROFILE &&
                                    currentRoute == StudioDestination.ROUTE_DEVELOPER_PROFILE)
                            val labelText = when (destination) {
                                StudioDestination.HOME -> copy.navHome
                                StudioDestination.EDITOR -> copy.navEditor
                                StudioDestination.PROMPTS -> copy.navPrompts
                                StudioDestination.PROJECTS -> copy.navProjects
                                StudioDestination.PROFILE -> copy.navProfile
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                        contentDescription = labelText,
                                        modifier = Modifier.size(22.dp),
                                    )
                                },
                                label = {
                                    Text(
                                        text = labelText,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                alwaysShowLabel = true,
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag(destination.testTag),
                            )
                        }
                    }
                },
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = StudioDestination.HOME.route,
                    enterTransition = { fadeIn(animationSpec = tween(180)) },
                    exitTransition = { fadeOut(animationSpec = tween(140)) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    composable(StudioDestination.HOME.route) {
                        HomeScreen(
                            uiState = uiState,
                            onSearchQueryChange = viewModel::updateHomeSearch,
                            onSelectThemeMode = { mode ->
                                val modeName = when (mode) {
                                    ThemeMode.NIGHT -> themeNightLabel
                                    ThemeMode.DAY -> themeDayLabel
                                    ThemeMode.SYSTEM -> themeSystemLabel
                                }
                                viewModel.setThemeMode(mode, "$modeName enabled")
                            },
                            onOpenTool = { toolId ->
                                viewModel.selectTool(toolId)
                                navigateToTab(StudioDestination.EDITOR)
                            },
                            onOpenPromptsHub = {
                                viewModel.openPromptHub()
                                navigateToTab(StudioDestination.PROMPTS)
                            },
                            onOpenPromptGallery = { audience, category ->
                                viewModel.openPromptGallery(audience, category)
                                navController.navigate(StudioDestination.PROMPTS.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onOpenProjectsTab = { navigateToTab(StudioDestination.PROJECTS) },
                            onImportPhotoClick = launchPhotoPicker,
                            onOpenProject = { project ->
                                viewModel.openProject(project)
                                navigateToTab(StudioDestination.EDITOR)
                            },
                            onToggleFavoritePrompt = viewModel::toggleFavoritePrompt,
                            onCopyPrompt = { prompt -> copyFullPromptToClipboard(prompt, promptCopiedText) },
                            onSharePrompt = sharePrompt,
                            onOpenInChatGpt = openInChatGpt,
                            onOpenInGemini = openInGemini,
                            onDownloadImage = downloadPromptImage,
                            canRequestAds = canRequestAds,
                        )
                    }

                    composable(StudioDestination.EDITOR.route) {
                        EditorScreen(
                            uiState = uiState,
                            onSelectTool = viewModel::selectTool,
                            onImportPhotoClick = launchPhotoPicker,
                            onApplyPreset = viewModel::applyStylePreset,
                            onBrightnessChange = viewModel::updateBrightness,
                            onContrastChange = viewModel::updateContrast,
                            onSaturationChange = viewModel::updateSaturation,
                            onStudioTintChange = viewModel::updateStudioTint,
                            onResetAdjustments = viewModel::resetAdjustments,
                            onSaveProject = {
                                viewModel.saveCurrentEditorProject(projectSavedText)
                                adManager.onNaturalTransition(
                                    activity = context.findActivity(),
                                    settings = uiState.adConfig,
                                    placementEnabled = uiState.adConfig.interstitialOnProjectSave,
                                    canRequestAds = canRequestAds,
                                    isMaintenanceMode = isMaintenance,
                                )
                            },
                            onCopyPrompt = { prompt -> copyFullPromptToClipboard(prompt, promptCopiedText) },
                            onClearAttachedPrompt = viewModel::clearAttachedPrompt,
                            canRequestAds = canRequestAds,
                            onWatchRewardedAd = {
                                adManager.showRewardedAd(
                                    activity = context.findActivity(),
                                    settings = uiState.adConfig,
                                    canRequestAds = canRequestAds,
                                    isMaintenanceMode = isMaintenance,
                                    onRewardEarned = {
                                        viewModel.unlockRewardedPresets(rewardedUnlockedText)
                                    },
                                    onUnavailable = {
                                        viewModel.showMessage(adUnavailableText)
                                    },
                                )
                            },
                        )
                    }

                    composable(StudioDestination.PROMPTS.route) {
                        PromptsScreen(
                            uiState = uiState,
                            onSelectAudience = { audience ->
                                adManager.onNaturalTransition(
                                    activity = context.findActivity(),
                                    settings = uiState.adConfig,
                                    placementEnabled = uiState.adConfig.interstitialOnGalleryOpen,
                                    canRequestAds = canRequestAds,
                                    isMaintenanceMode = isMaintenance,
                                    onAfterAd = { viewModel.openPromptGallery(audience) },
                                )
                            },
                            onBackToHub = viewModel::openPromptHub,
                            onSearchQueryChange = viewModel::updatePromptSearch,
                            onSelectCategory = viewModel::selectPromptCategory,
                            onToggleFavoritesOnly = viewModel::setShowFavoritesOnly,
                            onToggleFavoritePrompt = viewModel::toggleFavoritePrompt,
                            onCopyPrompt = { prompt -> copyFullPromptToClipboard(prompt, promptCopiedText) },
                            onSharePrompt = sharePrompt,
                            onOpenInChatGpt = openInChatGpt,
                            onOpenInGemini = openInGemini,
                            onDownloadImage = downloadPromptImage,
                            onSelectCategoryId = viewModel::selectCategoryFilterId,
                            canRequestAds = canRequestAds,
                        )
                    }

                    composable(StudioDestination.PROJECTS.route) {
                        ProjectsScreen(
                            uiState = uiState,
                            onImportPhotoClick = launchPhotoPicker,
                            onOpenProject = { project ->
                                viewModel.openProject(project)
                                navigateToTab(StudioDestination.EDITOR)
                            },
                            onDeleteProject = { id -> viewModel.deleteProject(id, projectDeletedText) },
                        )
                    }

                    composable(StudioDestination.PROFILE.route) {
                        ProfileScreen(
                            uiState = uiState,
                            onOpenDeveloperProfile = {
                                navController.navigate(StudioDestination.ROUTE_DEVELOPER_PROFILE)
                            },
                            onOpenUrl = openConfiguredUrl,
                            onShareApp = shareApp,
                            onRateApp = rateApp,
                            onSelectDefaultRatio = viewModel::setDefaultAspectRatio,
                            onToggleStudioGrid = viewModel::setShowStudioGrid,
                            onResetSettings = { viewModel.resetStudioSettings(settingsResetText) },
                            onSignOutClick = onSignOut,
                            onSelectLanguage = { lang ->
                                val msg = if (lang == "bn") "ভাষা: বাংলা" else "Language: English"
                                viewModel.setLanguageOverride(lang, msg)
                            },
                            isPrivacyOptionsRequired = isPrivacyOptionsRequired,
                            onOpenPrivacyChoices = {
                                val activity = context.findActivity()
                                if (activity != null) {
                                    consentManager.showPrivacyOptionsForm(activity) { updated ->
                                        viewModel.showMessage(
                                            if (updated) privacyUpdatedText else privacyUnavailableText
                                        )
                                    }
                                }
                            },
                        )
                    }

                    composable(StudioDestination.ROUTE_DEVELOPER_PROFILE) {
                        DeveloperProfileScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onPickDeveloperPhoto = launchDevPhotoPicker,
                            onRemoveDeveloperPhoto = {
                                viewModel.setDeveloperPhotoUri(null, devPhotoRemovedText)
                            },
                            onOpenUrl = openConfiguredUrl,
                        )
                    }
                }
            }
        }
    }
}
