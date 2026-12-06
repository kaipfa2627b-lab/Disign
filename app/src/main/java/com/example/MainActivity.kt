package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.TabletAndroid
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.addon.ShankzzCompanionHost
import com.example.addon.companionAnchor
import com.example.addon.configureAppCheck
import com.example.addon.rememberCompanionOverlayController
import com.example.model.StudioCatalog
import com.example.ui.components.MainTab
import com.example.ui.components.NeonSmokeBackdrop
import com.example.ui.components.ShankzzBottomNav
import com.example.ui.components.ShankzzNavigationRail
import com.example.ui.navigation.CharacterDetailRoute
import com.example.ui.navigation.CrewRoute
import com.example.ui.navigation.IconsRoute
import com.example.ui.navigation.StudioRoute
import com.example.ui.navigation.TrailerRoute
import com.example.ui.screens.CharacterDetailScreen
import com.example.ui.screens.CrewScreen
import com.example.ui.screens.IconsScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.TrailerScreen
import com.example.ui.screens.WatchCompanionExperience
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonGlass
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.DeviceFormFactor
import com.example.ui.theme.FormFactorOverride
import com.example.ui.theme.LocalFormFactor
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ShankzzTheme
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.SurfaceStroke
import com.example.ui.theme.VoidObsidian
import com.example.ui.theme.isWatchHardware
import com.example.ui.theme.resolveFormFactor
import com.example.ui.viewmodel.StudioViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            ShankzzTheme {
                ShankzzTrailerApp()
            }
        }
    }
}

@Composable
private fun ShankzzTrailerApp() {
    val context = LocalContext.current
    val studioViewModel: StudioViewModel = viewModel()
    val studioModel by studioViewModel.studioModel.collectAsStateWithLifecycle()
    val studioStatusMessage by studioViewModel.statusMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val companionController = rememberCompanionOverlayController()
    val companionState by companionController.state.collectAsStateWithLifecycle()
    val voiceError by companionController.voiceError.collectAsStateWithLifecycle()
    var showExitDialog by remember { mutableStateOf(false) }
    var formFactorOverride by remember { mutableStateOf(FormFactorOverride.AUTO) }

    LaunchedEffect(voiceError) {
        val err = voiceError ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(err)
        companionController.clearVoiceError()
    }

    LaunchedEffect(studioStatusMessage) {
        val msg = studioStatusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        studioViewModel.clearStatusMessage()
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isDetailRoute = currentDestination?.hasRoute<CharacterDetailRoute>() == true

    val activeTab = when {
        currentDestination?.hasRoute<CrewRoute>() == true || isDetailRoute -> MainTab.CREW
        currentDestination?.hasRoute<IconsRoute>() == true -> MainTab.ICONS
        currentDestination?.hasRoute<StudioRoute>() == true -> MainTab.STUDIO
        else -> MainTab.TRAILER
    }

    val navigateToTab: (MainTab) -> Unit = { tab ->
        val route: Any = when (tab) {
            MainTab.TRAILER -> TrailerRoute
            MainTab.CREW -> CrewRoute
            MainTab.ICONS -> IconsRoute
            MainTab.STUDIO -> StudioRoute
        }
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val accentColor = studioModel.activeAuraTone.primaryColor

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val formFactor = resolveFormFactor(
            context = context,
            maxWidth = maxWidth,
            maxHeight = maxHeight,
            override = formFactorOverride
        )
        val isRealWatch = isWatchHardware(context)
        val showWatchPreviewFrame = formFactor == DeviceFormFactor.WATCH && !isRealWatch && maxWidth >= 340.dp

        CompositionLocalProvider(LocalFormFactor provides formFactor) {
            if (formFactor == DeviceFormFactor.WATCH) {
                if (showWatchPreviewFrame) {
                    // Smartwatch Viewport Preview right on Phone/Tablet so users can experience & test Watch UI + 2nd-layer 3D Guide live
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(VoidObsidian)
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Uhr-Vorschau (Smartwatch-Modus)",
                                style = MaterialTheme.typography.titleMedium,
                                color = accentColor
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Originales Neon-Smoke Design + 3D-Lauf-Engine + echte Gemini-Stimmen im runden Uhr-Format.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSilver
                            )
                            Spacer(modifier = Modifier.height(18.dp))

                            Surface(
                                shape = CircleShape,
                                color = VoidObsidian,
                                border = BorderStroke(3.dp, accentColor.copy(alpha = 0.72f)),
                                tonalElevation = 8.dp,
                                modifier = Modifier
                                    .size(292.dp)
                                    .clip(CircleShape)
                            ) {
                                ShankzzCompanionHost(controller = companionController) { anchorRegistry ->
                                    NeonSmokeBackdrop(
                                        auraTone = studioModel.activeAuraTone,
                                        smokeIntensity = studioModel.smokeIntensity
                                    ) {
                                        WatchCompanionExperience(
                                            studioModel = studioModel,
                                            companionState = companionState,
                                            anchorRegistry = anchorRegistry,
                                            onExitClick = { showExitDialog = true },
                                            onStartFullTrailer = { steps ->
                                                companionController.startTour(steps)
                                            },
                                            onLaunchExitDemo = { charId ->
                                                companionController.launchExitDemo(charId)
                                            },
                                            onPreviewCharacter = { charId ->
                                                studioViewModel.selectFeaturedCharacter(charId)
                                                companionController.showPopup(charId)
                                            },
                                            onSelectAuraTone = studioViewModel::setAuraTone,
                                            onSelectFrameStyle = studioViewModel::setIconFrameStyle,
                                            onToggleCompanionVisible = { visible ->
                                                if (visible) companionController.showPopup() else companionController.setVisible(false)
                                            },
                                            onToggleFreeRoam = { companionController.toggleFreeRoam() },
                                            onToggleMute = { companionController.toggleMute() },
                                            onSwitchToPhoneLayout = { formFactorOverride = FormFactorOverride.AUTO }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))
                            QuickFormFactorStrip(
                                currentOverride = formFactorOverride,
                                accentColor = accentColor,
                                onSelectOverride = { formFactorOverride = it }
                            )
                        }

                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                } else {
                    // Real Android Watch hardware full-screen circular/square experience
                    ShankzzCompanionHost(controller = companionController) { anchorRegistry ->
                        NeonSmokeBackdrop(
                            auraTone = studioModel.activeAuraTone,
                            smokeIntensity = studioModel.smokeIntensity
                        ) {
                            WatchCompanionExperience(
                                studioModel = studioModel,
                                companionState = companionState,
                                anchorRegistry = anchorRegistry,
                                onExitClick = { showExitDialog = true },
                                onStartFullTrailer = { steps ->
                                    companionController.startTour(steps)
                                },
                                onLaunchExitDemo = { charId ->
                                    companionController.launchExitDemo(charId)
                                },
                                onPreviewCharacter = { charId ->
                                    studioViewModel.selectFeaturedCharacter(charId)
                                    companionController.showPopup(charId)
                                },
                                onSelectAuraTone = studioViewModel::setAuraTone,
                                onSelectFrameStyle = studioViewModel::setIconFrameStyle,
                                onToggleCompanionVisible = { visible ->
                                    if (visible) companionController.showPopup() else companionController.setVisible(false)
                                },
                                onToggleFreeRoam = { companionController.toggleFreeRoam() },
                                onToggleMute = { companionController.toggleMute() },
                                onSwitchToPhoneLayout = if (formFactorOverride != FormFactorOverride.AUTO) {
                                    { formFactorOverride = FormFactorOverride.AUTO }
                                } else {
                                    null
                                }
                            )
                        }
                    }
                }
            } else {
                // Phone or Tablet Host App + 2nd Layer Companion
                val useNavigationRail = formFactor == DeviceFormFactor.TABLET || maxWidth >= 600.dp

                ShankzzCompanionHost(controller = companionController) { anchorRegistry ->
                    NeonSmokeBackdrop(
                        auraTone = studioModel.activeAuraTone,
                        smokeIntensity = studioModel.smokeIntensity
                    ) {
                        Scaffold(
                            containerColor = Color.Transparent,
                            contentWindowInsets = WindowInsets.statusBars,
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            bottomBar = {
                                if (!useNavigationRail && !isDetailRoute) {
                                    ShankzzBottomNav(
                                        activeTab = activeTab,
                                        accentColor = accentColor,
                                        onSelectTab = navigateToTab
                                    )
                                }
                            }
                        ) { innerPadding ->
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                // Top Host Header Bar with top-left X exit anchor + device mode switcher + 3D Guide button
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        onClick = { showExitDialog = true },
                                        shape = CircleShape,
                                        color = CarbonGlass.copy(alpha = 0.88f),
                                        border = BorderStroke(1.2.dp, DangerCoral.copy(alpha = 0.68f)),
                                        modifier = Modifier
                                            .companionAnchor("exit_app", anchorRegistry)
                                            .minimumInteractiveComponentSize()
                                            .testTag("exit_app_button")
                                    ) {
                                        Box(
                                            modifier = Modifier.size(48.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = stringResource(R.string.exit_app_desc),
                                                tint = SoftWhite,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 8.dp)
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        QuickFormFactorStrip(
                                            currentOverride = formFactorOverride,
                                            accentColor = accentColor,
                                            onSelectOverride = { formFactorOverride = it },
                                            compact = true
                                        )
                                    }

                                    Surface(
                                        onClick = {
                                            companionController.launchExitDemo(companionState.activeCharacterId)
                                        },
                                        shape = RoundedCornerShape(50),
                                        color = CarbonGlass.copy(alpha = 0.88f),
                                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.62f)),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("top_guide_demo_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                                                contentDescription = null,
                                                tint = accentColor,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = stringResource(R.string.companion_demo_button),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = SoftWhite
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                ) {
                                    if (useNavigationRail && !isDetailRoute) {
                                        ShankzzNavigationRail(
                                            activeTab = activeTab,
                                            accentColor = accentColor,
                                            onSelectTab = navigateToTab
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                    ) {
                                        NavHost(
                                            navController = navController,
                                            startDestination = TrailerRoute
                                        ) {
                                            composable<TrailerRoute> {
                                                TrailerScreen(
                                                    studioModel = studioModel,
                                                    companionState = companionState,
                                                    anchorRegistry = anchorRegistry,
                                                    onStartFullTrailer = { steps ->
                                                        companionController.startTour(steps)
                                                    },
                                                    onLaunchExitDemo = { charId ->
                                                        companionController.launchExitDemo(charId)
                                                    },
                                                    onPreviewCharacter = { charId ->
                                                        studioViewModel.selectFeaturedCharacter(charId)
                                                        companionController.showPopup(charId)
                                                    },
                                                    onToggleFreeRoam = {
                                                        companionController.toggleFreeRoam()
                                                    },
                                                    onSelectAuraTone = studioViewModel::setAuraTone,
                                                    onSmokeIntensityChange = studioViewModel::setSmokeIntensity,
                                                    onSelectFrameStyle = studioViewModel::setIconFrameStyle,
                                                    onOpenCharacter = { charId ->
                                                        navController.navigate(CharacterDetailRoute(charId))
                                                    },
                                                    onOpenIconsTab = { navigateToTab(MainTab.ICONS) },
                                                    onOpenStudioTab = { navigateToTab(MainTab.STUDIO) }
                                                )
                                            }
                                            composable<CrewRoute> {
                                                CrewScreen(
                                                    studioModel = studioModel,
                                                    onSelectCharacter = { charId ->
                                                        navController.navigate(CharacterDetailRoute(charId))
                                                    },
                                                    onToggleFavorite = studioViewModel::toggleFavoriteCharacter,
                                                    onSetFeatured = { charId ->
                                                        studioViewModel.selectFeaturedCharacter(charId)
                                                        companionController.switchCharacter(charId)
                                                    },
                                                    onTestCompanionDemo = { charId ->
                                                        companionController.launchExitDemo(charId)
                                                    },
                                                    onPreviewVoice = { charId ->
                                                        studioViewModel.selectFeaturedCharacter(charId)
                                                        companionController.showPopup(charId)
                                                    }
                                                )
                                            }
                                            composable<IconsRoute> {
                                                IconsScreen(
                                                    studioModel = studioModel,
                                                    onToggleDockIcon = studioViewModel::toggleDockIcon,
                                                    onToggleFavoriteIcon = studioViewModel::toggleFavoriteIcon,
                                                    onSelectFrameStyle = studioViewModel::setIconFrameStyle
                                                )
                                            }
                                            composable<StudioRoute> {
                                                StudioScreen(
                                                    studioModel = studioModel,
                                                    companionState = companionState,
                                                    formFactorOverride = formFactorOverride,
                                                    onSelectFormFactorOverride = { formFactorOverride = it },
                                                    onSelectAuraTone = studioViewModel::setAuraTone,
                                                    onSmokeIntensityChange = studioViewModel::setSmokeIntensity,
                                                    onNeonGlowToggle = studioViewModel::setNeonGlowEnabled,
                                                    onSelectFrameStyle = studioViewModel::setIconFrameStyle,
                                                    onToggleCompanionVisible = { visible ->
                                                        if (visible) {
                                                            companionController.showPopup()
                                                        } else {
                                                            companionController.setVisible(false)
                                                        }
                                                    },
                                                    onLaunchExitDemo = { charId ->
                                                        companionController.launchExitDemo(charId)
                                                    },
                                                    onToggleFreeRoam = {
                                                        companionController.toggleFreeRoam()
                                                    },
                                                    onToggleMute = {
                                                        companionController.toggleMute()
                                                    },
                                                    onResetDefaults = studioViewModel::resetDefaults
                                                )
                                            }
                                            composable<CharacterDetailRoute> { entry ->
                                                val args = entry.toRoute<CharacterDetailRoute>()
                                                val validCharacter = StudioCatalog.characterById(args.characterId)
                                                CharacterDetailScreen(
                                                    characterId = validCharacter.id,
                                                    studioModel = studioModel,
                                                    onBack = { navController.popBackStack() },
                                                    onSetFeatured = { charId ->
                                                        studioViewModel.selectFeaturedCharacter(charId)
                                                        companionController.switchCharacter(charId)
                                                    },
                                                    onToggleFavorite = studioViewModel::toggleFavoriteCharacter,
                                                    onTestCompanionDemo = { charId ->
                                                        companionController.launchExitDemo(charId)
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            containerColor = CarbonGlass,
            titleContentColor = SoftWhite,
            textContentColor = MutedSilver,
            title = {
                Text(stringResource(R.string.exit_dialog_title))
            },
            text = {
                Text(stringResource(R.string.exit_dialog_body))
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitDialog = false
                        (context as? Activity)?.finish()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DangerCoral,
                        contentColor = VoidObsidian
                    ),
                    modifier = Modifier.testTag("confirm_exit_button")
                ) {
                    Text(stringResource(R.string.exit_app_desc))
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Abbrechen", color = SoftWhite)
                }
            }
        )
    }
}

@Composable
private fun QuickFormFactorStrip(
    currentOverride: FormFactorOverride,
    accentColor: Color,
    onSelectOverride: (FormFactorOverride) -> Unit,
    compact: Boolean = false
) {
    val items = if (compact) {
        listOf(
            FormFactorOverride.PHONE to Icons.Rounded.Smartphone,
            FormFactorOverride.TABLET to Icons.Rounded.TabletAndroid,
            FormFactorOverride.WATCH to Icons.Rounded.Watch
        )
    } else {
        listOf(
            FormFactorOverride.AUTO to null,
            FormFactorOverride.PHONE to Icons.Rounded.Smartphone,
            FormFactorOverride.TABLET to Icons.Rounded.TabletAndroid,
            FormFactorOverride.WATCH to Icons.Rounded.Watch
        )
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = CarbonGlass.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, SurfaceStroke)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (mode, icon) ->
                val selected = currentOverride == mode || (compact && currentOverride == FormFactorOverride.AUTO && mode == FormFactorOverride.PHONE)
                Surface(
                    onClick = {
                        onSelectOverride(if (compact && currentOverride == mode) FormFactorOverride.AUTO else mode)
                    },
                    shape = RoundedCornerShape(50),
                    color = if (selected) accentColor.copy(alpha = 0.22f) else Color.Transparent,
                    border = if (selected) BorderStroke(1.dp, accentColor.copy(alpha = 0.7f)) else null,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("device_switch_${mode.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = if (compact) 8.dp else 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (icon != null) {
                            Icon(
                                imageVector = icon,
                                contentDescription = mode.label,
                                tint = if (selected) accentColor else MutedSilver,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        if (!compact || selected) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) SoftWhite else MutedSilver
                            )
                        }
                    }
                }
            }
        }
    }
}
