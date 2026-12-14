package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppDestination
import com.example.model.ConnectionMode
import com.example.model.MainTab
import com.example.ui.MainUiState
import com.example.ui.MainViewModel
import com.example.ui.components.VehicleStage
import com.example.ui.screens.BuilderTab
import com.example.ui.screens.ChannelNamingScreen
import com.example.ui.screens.ConnectionScreen
import com.example.ui.screens.EffectsTab
import com.example.ui.screens.MusicTab
import com.example.ui.screens.SettingsTab
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.VehiclePickerScreen
import com.example.ui.theme.LedAmber
import com.example.ui.theme.LedCyan
import com.example.ui.theme.LocalIsDarkCockpit
import com.example.ui.theme.MahzTheme
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StatusOffline
import com.example.ui.theme.StatusOnline

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MahzTheme(themeMode = uiState.settings.themeMode) {
                MahzRootApp(
                    uiState = uiState,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun MahzRootApp(
    uiState: MainUiState,
    viewModel: MainViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val isDark = LocalIsDarkCockpit.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onAppResumed()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    if (uiState.destination == AppDestination.SPLASH) {
        SplashScreen(onSkip = viewModel::skipSplash)
        return
    }

    val ambientBackdrop = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0A101B),
                MaterialTheme.colorScheme.background,
                MaterialTheme.colorScheme.background
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFEAF0F8),
                MaterialTheme.colorScheme.background,
                MaterialTheme.colorScheme.background
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ambientBackdrop)
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                CockpitHeader(
                    connectionMode = uiState.connectionMode,
                    demoMode = uiState.demoMode,
                    latencyMs = uiState.lastLatencyMs,
                    onBadgeClick = {
                        if (uiState.destination == AppDestination.MAIN) {
                            viewModel.selectTab(MainTab.SETTINGS)
                        } else {
                            viewModel.toggleDemoModeFromMain()
                        }
                    }
                )
            },
            bottomBar = {
                if (uiState.destination == AppDestination.MAIN) {
                    CockpitBottomDock(
                        activeTab = uiState.activeTab,
                        onSelectTab = viewModel::selectTab
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp)
                ) {
                    AnimatedContent(
                        targetState = uiState.destination,
                        transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                        label = "rootDestination"
                    ) { dest ->
                        when (dest) {
                            AppDestination.CONNECT -> ConnectionScreen(
                                deviceIp = uiState.settings.deviceIp,
                                connectionMode = uiState.connectionMode,
                                isWifiConnected = uiState.isWifiConnected,
                                onRetry = viewModel::retryConnection,
                                onEnableDemo = viewModel::enableDemoMode,
                                onSaveIp = viewModel::saveDeviceIp
                            )

                            AppDestination.VEHICLE_PICK -> VehiclePickerScreen(
                                onSelectVehicle = viewModel::selectVehicle
                            )

                            AppDestination.CHANNEL_NAME -> {
                                val lamps by viewModel.lampState.collectAsStateWithLifecycle()
                                ChannelNamingScreen(
                                    vehicleType = uiState.pendingVehicle,
                                    lamp0On = lamps.lamp0On,
                                    lamp1On = lamps.lamp1On,
                                    ch0Name = uiState.pendingCh0Name,
                                    ch1Name = uiState.pendingCh1Name,
                                    swapChannels = uiState.pendingSwapChannels,
                                    commandStatus = uiState.lastCommandLog,
                                    onTestChannel = viewModel::testChannelExclusive,
                                    onNameChange = viewModel::updatePendingChannelName,
                                    onToggleSwapChannels = viewModel::togglePendingSwapChannels,
                                    onSave = viewModel::saveOnboardingAndEnterMain,
                                    onBack = viewModel::backToVehiclePick
                                )
                            }

                            AppDestination.MAIN -> MainDashboardContent(
                                uiState = uiState,
                                viewModel = viewModel
                            )

                            AppDestination.SPLASH -> Unit
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveVehicleStageBanner(
    uiState: MainUiState,
    viewModel: MainViewModel,
    compact: Boolean,
    onToggleCompact: () -> Unit
) {
    val lamps by viewModel.lampState.collectAsStateWithLifecycle()
    val playbackState by viewModel.musicEngine.state.collectAsStateWithLifecycle()
    val stageLabel = when {
        playbackState.isPlaying -> "همگام با موزیک"
        uiState.builder.isPreviewing -> "پیش‌نمایش سازنده"
        uiState.activeEffectName == "__handshake__" -> "متصل شد ✓"
        uiState.activeEffectName == "__composer__" -> "افکت ترکیبی (${uiState.composerItems.size})"
        uiState.activeEffectName != null -> uiState.activeEffectName
        else -> null
    }
    Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
        VehicleStage(
            vehicleType = uiState.settings.vehicleType,
            lamp0On = lamps.lamp0On,
            lamp1On = lamps.lamp1On,
            ch0Name = uiState.settings.channel0Name,
            ch1Name = uiState.settings.channel1Name,
            activeEffectLabel = stageLabel,
            compact = compact,
            onToggleCompact = onToggleCompact,
            onChangeVehicle = viewModel::quickSelectVehicle,
            onToggleChannel = viewModel::toggleManualChannel,
            onToggleBoth = viewModel::toggleBothManual,
            onStopAll = { viewModel.stopAllOutputs(sendToDevice = true) }
        )
    }
}

@Composable
private fun MainDashboardContent(
    uiState: MainUiState,
    viewModel: MainViewModel
) {
    var userCompactOverride by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val showStage = uiState.activeTab != MainTab.SETTINGS
    val effectiveCompact = userCompactOverride ?: (uiState.activeTab != MainTab.EFFECTS)

    Column(modifier = Modifier.fillMaxSize()) {
        // Live Vehicle LED Stage — visible on Effects, Builder & Music; hidden on Settings for clean focus
        AnimatedVisibility(
            visible = showStage,
            enter = expandVertically(tween(220)) + fadeIn(tween(200)),
            exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
        ) {
            LiveVehicleStageBanner(
                uiState = uiState,
                viewModel = viewModel,
                compact = effectiveCompact,
                onToggleCompact = { userCompactOverride = !effectiveCompact }
            )
        }

        Box(modifier = Modifier.weight(1f)) {
            when (uiState.activeTab) {
                MainTab.EFFECTS -> EffectsTab(
                    ch0Name = uiState.settings.channel0Name,
                    ch1Name = uiState.settings.channel1Name,
                    lampStateFlow = viewModel.lampState,
                    activeEffectName = uiState.activeEffectName,
                    customEffects = uiState.customEffects,
                    composerItems = uiState.composerItems,
                    onToggleEffect = viewModel::toggleOrRunEffect,
                    onEditEffect = viewModel::loadEffectIntoBuilder,
                    onDeleteCustomEffect = viewModel::deleteCustomEffect,
                    onManualChannel = viewModel::toggleManualChannel,
                    onToggleBoth = viewModel::toggleBothManual,
                    onStopAll = { viewModel.stopAllOutputs(sendToDevice = true) },
                    onAddComposerItem = viewModel::addComposerItem,
                    onUpdateComposerItemRepeat = viewModel::updateComposerItemRepeat,
                    onMoveComposerItem = viewModel::moveComposerItem,
                    onRemoveComposerItem = viewModel::removeComposerItem,
                    onClearComposer = viewModel::clearComposer,
                    onTogglePlayComposer = viewModel::toggleRunComposer,
                    onSaveComposer = viewModel::saveComposerAsCustomEffect
                )

                MainTab.BUILDER -> BuilderTab(
                    builder = uiState.builder,
                    ch0Name = uiState.settings.channel0Name,
                    ch1Name = uiState.settings.channel1Name,
                    onNameChange = viewModel::setBuilderName,
                    onToggleStepChannel = viewModel::toggleBuilderStepChannel,
                    onUpdateDuration = viewModel::updateBuilderStepDuration,
                    onAddStep = viewModel::addBuilderStep,
                    onDuplicateStep = viewModel::duplicateBuilderStep,
                    onRemoveStep = viewModel::removeBuilderStep,
                    onTogglePreview = viewModel::toggleBuilderPreview,
                    onSaveEffect = viewModel::saveBuilderEffect
                )

                MainTab.MUSIC -> {
                    val playbackState by viewModel.musicEngine.state.collectAsStateWithLifecycle()
                    MusicTab(
                        playlists = uiState.playlists,
                        activePlaylistId = uiState.activePlaylistId,
                        playlist = uiState.playlist,
                        activeTrackIndex = uiState.activeTrackIndex,
                        searchQuery = uiState.searchQuery,
                        playbackState = playbackState,
                        musicSettings = uiState.settings.musicSettings,
                        hasAudioPermission = viewModel.musicEngine.hasAudioPermission(),
                        onPermissionResult = viewModel::onAudioPermissionResult,
                        onCreatePlaylist = viewModel::createPlaylist,
                        onSelectPlaylist = viewModel::selectPlaylist,
                        onRenamePlaylist = viewModel::renamePlaylist,
                        onDeletePlaylist = viewModel::deletePlaylist,
                        onClearPlaylist = viewModel::clearActivePlaylist,
                        onPickFiles = viewModel::loadPickedAudioFiles,
                        onPickFolder = viewModel::loadPickedFolder,
                        onRestoreDemoBeats = viewModel::restoreDemoPlaylist,
                        onPlayTrack = viewModel::playTrackAt,
                        onRemoveTrack = viewModel::removeTrackFromPlaylist,
                        onMoveTrack = viewModel::moveTrackInPlaylist,
                        onTogglePlayPause = viewModel::toggleMusicPlayPause,
                        onNextTrack = { viewModel.playNextTrack(autoAdvance = false) },
                        onPrevTrack = viewModel::playPrevTrack,
                        onPlayAll = viewModel::playAllFromStart,
                        onPlayShuffle = viewModel::playShuffleStart,
                        onSeek = viewModel::seekMusicTo,
                        onSearchChange = viewModel::setSearchQuery,
                        onUpdateSettings = viewModel::updateMusicSettings
                    )
                }

                MainTab.SETTINGS -> SettingsTab(
                    settings = uiState.settings,
                    connectionMode = uiState.connectionMode,
                    demoMode = uiState.demoMode,
                    lastLatencyMs = uiState.lastLatencyMs,
                    lastCommandLog = uiState.lastCommandLog,
                    onSaveIp = viewModel::saveDeviceIp,
                    onBindWifiChange = viewModel::setBindWifi,
                    onPingNow = viewModel::retryConnection,
                    onToggleDemo = viewModel::toggleDemoModeFromMain,
                    onThemeChange = viewModel::setThemeMode,
                    onUpdateVehicleAndChannels = viewModel::updateVehicleAndChannels,
                    onResetOnboarding = viewModel::resetSetup
                )
            }
        }
    }
}

@Composable
private fun CockpitHeader(
    connectionMode: ConnectionMode,
    demoMode: Boolean,
    latencyMs: Long?,
    onBadgeClick: () -> Unit
) {
    val badgeColor = when {
        demoMode -> LedAmber
        connectionMode == ConnectionMode.ONLINE -> StatusOnline
        connectionMode == ConnectionMode.CHECKING -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> StatusOffline
    }
    val badgeText = when {
        demoMode -> "آزمایشی"
        connectionMode == ConnectionMode.ONLINE -> if (latencyMs != null) "متصل · ${latencyMs}ms" else "متصل"
        connectionMode == ConnectionMode.CHECKING -> "در حال بررسی…"
        else -> "قطع"
    }

    val pulse = rememberInfiniteTransition(label = "statusDot")
    val dotAlpha by pulse.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "dotAlpha"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Signature Dual-LED Emblem Pill
            Surface(
                shape = RoundedCornerShape(11.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    Brush.linearGradient(listOf(LedCyan.copy(alpha = 0.55f), LedAmber.copy(alpha = 0.55f)))
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(LedCyan)
                    )
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(LedAmber)
                    )
                }
            }
            Column {
                Text(
                    text = "MAHZ",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    letterSpacing = 2.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "برای خاص بودن",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(99.dp))
                .clickable(onClick = onBadgeClick)
                .testTag("connection_status_badge"),
            shape = RoundedCornerShape(99.dp),
            color = badgeColor.copy(alpha = 0.13f),
            border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.55f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .alpha(if (connectionMode == ConnectionMode.ONLINE || connectionMode == ConnectionMode.CHECKING) dotAlpha else 1f)
                        .clip(CircleShape)
                        .background(badgeColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = badgeColor
                )
            }
        }
    }
}

private data class DockTabSpec(
    val tab: MainTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val accent: Color
)

@Composable
private fun CockpitBottomDock(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    val tabs = remember {
        listOf(
            DockTabSpec(MainTab.EFFECTS, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, LedCyan),
            DockTabSpec(MainTab.BUILDER, Icons.Rounded.Tune, Icons.Outlined.Tune, LedAmber),
            DockTabSpec(MainTab.MUSIC, Icons.Rounded.MusicNote, Icons.Outlined.MusicNote, LedAmber),
            DockTabSpec(MainTab.SETTINGS, Icons.Rounded.Settings, Icons.Outlined.Settings, LedCyan)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.85f)),
            shadowElevation = 10.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { spec ->
                    val selected = activeTab == spec.tab
                    val bgColor by animateColorAsState(
                        targetValue = if (selected) spec.accent.copy(alpha = 0.16f) else Color.Transparent,
                        animationSpec = tween(180),
                        label = "dockItemBg"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) spec.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(180),
                        label = "dockItemFg"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(18.dp))
                            .background(bgColor)
                            .clickable { onSelectTab(spec.tab) }
                            .padding(vertical = 7.dp, horizontal = 4.dp)
                            .testTag("nav_tab_${spec.tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = if (selected) spec.selectedIcon else spec.unselectedIcon,
                                contentDescription = spec.tab.titleFa,
                                tint = contentColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = spec.tab.titleFa,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Box(
                                modifier = Modifier
                                    .width(if (selected) 16.dp else 0.dp)
                                    .height(2.5.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(if (selected) spec.accent else Color.Transparent)
                            )
                        }
                    }
                }
            }
        }
    }
}
