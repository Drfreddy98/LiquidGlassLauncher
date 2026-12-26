package com.liquidglass.launcher.ui

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.liquidglass.launcher.data.GlassNotificationListener
import com.liquidglass.launcher.data.LauncherRepository
import com.liquidglass.launcher.data.SystemController
import com.liquidglass.launcher.data.ThemeStore
import com.liquidglass.launcher.model.AppInfoItem
import com.liquidglass.launcher.model.DynamicActivityType
import com.liquidglass.launcher.model.FolderData
import com.liquidglass.launcher.model.GlassNotification
import com.liquidglass.launcher.model.GlassThemeConfig
import com.liquidglass.launcher.model.HomeSlot
import com.liquidglass.launcher.model.MediaSnapshot
import com.liquidglass.launcher.model.TimerState
import com.liquidglass.launcher.model.WallpaperPreset
import com.liquidglass.launcher.model.WeatherSnapshot
import com.liquidglass.launcher.ui.components.FolderSheet
import com.liquidglass.launcher.ui.components.GlassAppIcon
import com.liquidglass.launcher.ui.components.GlassDock
import com.liquidglass.launcher.ui.components.GlassFolderIcon
import com.liquidglass.launcher.ui.components.StatusBarRow
import com.liquidglass.launcher.ui.control.ControlCenterOverlay
import com.liquidglass.launcher.ui.customizer.ThemeCustomizerSheet
import com.liquidglass.launcher.ui.island.DynamicIsland
import com.liquidglass.launcher.ui.library.AppLibraryPage
import com.liquidglass.launcher.ui.lock.LockScreenOverlay
import com.liquidglass.launcher.ui.search.SpotlightOverlay
import com.liquidglass.launcher.ui.theme.GlassCard
import com.liquidglass.launcher.ui.theme.LiquidGlassTheme
import com.liquidglass.launcher.ui.theme.accentColor
import com.liquidglass.launcher.ui.theme.primaryTextColor
import com.liquidglass.launcher.ui.theme.secondaryTextColor
import com.liquidglass.launcher.ui.wallpaper.WallpaperCanvas
import com.liquidglass.launcher.ui.widgets.SmartStackWidget
import com.liquidglass.launcher.ui.widgets.TodayViewPage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private enum class ActiveOverlay {
    NONE,
    CONTROL_CENTER,
    LOCK_SCREEN,
    SPOTLIGHT,
    CUSTOMIZER
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherRoot() {
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()

    val themeStore = remember { ThemeStore(context) }
    val repository = remember { LauncherRepository(context) }
    val systemController = remember { SystemController(context) }

    val themeConfig by themeStore.themeFlow.collectAsState(initial = GlassThemeConfig())
    val folders by themeStore.foldersFlow.collectAsState(initial = emptyList())
    val hiddenAppIds by themeStore.hiddenAppsFlow.collectAsState(initial = emptySet())
    val dockAppIds by themeStore.dockAppsFlow.collectAsState(initial = emptyList())
    val quickNote by themeStore.quickNoteFlow.collectAsState(initial = "Tap to capture a quick idea, reminder, or list…")
    val liveNotifications by GlassNotificationListener.notifications.collectAsState()

    var installedApps by remember { mutableStateOf<List<AppInfoItem>>(emptyList()) }
    var isLoadingApps by remember { mutableStateOf(true) }
    var systemStatus by remember { mutableStateOf(systemController.readInitialStatus()) }
    var activeOverlay by remember { mutableStateOf(ActiveOverlay.NONE) }
    var editMode by remember { mutableStateOf(false) }
    var openFolder by remember { mutableStateOf<FolderData?>(null) }
    var contextMenuApp by remember { mutableStateOf<AppInfoItem?>(null) }

    // Dynamic Island state
    var islandActivity by remember { mutableStateOf(DynamicActivityType.MUSIC) }
    var islandExpanded by remember { mutableStateOf(false) }
    val tracks = remember {
        listOf(
            "Midnight Glass" to "Spatial Symphony",
            "Liquid Horizon" to "Prism Echo",
            "Refraction Wave" to "Aurora Loft"
        )
    }
    var trackIndex by remember { mutableIntStateOf(0) }
    var media by remember {
        mutableStateOf(
            MediaSnapshot(title = tracks[0].first, artist = tracks[0].second, isPlaying = true, progress = 0.36f)
        )
    }
    var timer by remember { mutableStateOf(TimerState(totalSeconds = 300, remainingSeconds = 187, isRunning = false)) }

    // Sample notifications when Notification Listener access isn't enabled
    var dismissedSampleIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    val sampleNotifications = remember {
        listOf(
            GlassNotification(
                id = "sample_1",
                appName = "Liquid Glass",
                packageName = context.packageName,
                title = "Welcome to Liquid Glass",
                text = "Long-press the home screen for Jiggle Edit Mode & Glass Studio.",
                timeLabel = "now"
            ),
            GlassNotification(
                id = "sample_2",
                appName = "Dynamic Island",
                packageName = context.packageName,
                title = "Live Activities Ready",
                text = "Tap the Dynamic Island capsule for Music, Timer, Call & Battery.",
                timeLabel = "2m ago"
            ),
            GlassNotification(
                id = "sample_3",
                appName = "Control Center",
                packageName = context.packageName,
                title = "Swipe Controls Active",
                text = "Tap time for Lock Screen, or battery/Wi-Fi for Control Center.",
                timeLabel = "5m ago"
            )
        )
    }

    val hasNotificationAccess = remember(activeOverlay) {
        GlassNotificationListener.isAccessGranted(context)
    }
    val displayedNotifications = if (liveNotifications.isNotEmpty() || hasNotificationAccess) {
        liveNotifications
    } else {
        sampleNotifications.filterNot { it.id in dismissedSampleIds }
    }

    val weather = remember { WeatherSnapshot() }

    // Live clock ticking every 15s
    var timeText by remember { mutableStateOf(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())) }
    var dateText by remember { mutableStateOf(SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())) }
    LaunchedEffect(Unit) {
        while (true) {
            val now = Date()
            timeText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
            dateText = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(now)
            delay(15_000)
        }
    }

    // Dynamic Island timer & media progress tick
    LaunchedEffect(timer.isRunning, media.isPlaying) {
        while (true) {
            delay(1_000)
            if (timer.isRunning && timer.remainingSeconds > 0) {
                timer = timer.copy(remainingSeconds = (timer.remainingSeconds - 1).coerceAtLeast(0))
                if (timer.remainingSeconds == 0) timer = timer.copy(isRunning = false)
            }
            if (media.isPlaying) {
                val next = media.progress + 1f / media.durationSeconds.coerceAtLeast(1)
                media = media.copy(progress = if (next >= 1f) 0f else next)
            }
        }
    }

    // Load installed apps + refresh on package add/remove
    LaunchedEffect(Unit) {
        installedApps = repository.loadInstalledApps()
        isLoadingApps = false
    }
    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                scope.launch {
                    installedApps = repository.loadInstalledApps()
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }

    // Real battery updates
    LaunchedEffect(Unit) {
        systemController.batteryFlow().collect { (pct, charging) ->
            val wasCharging = systemStatus.isCharging
            systemStatus = systemStatus.copy(batteryPercent = pct, isCharging = charging)
            if (charging && !wasCharging) {
                islandActivity = DynamicActivityType.CHARGING
            }
        }
    }

    // Real accelerometer tilt parallax
    val tiltFlow = remember { systemController.tiltFlow() }
    val tiltPair by tiltFlow.collectAsState(initial = 0f to 0f)
    val smoothTiltX by animateFloatAsState(tiltPair.first, spring(stiffness = 120f), label = "tiltX")
    val smoothTiltY by animateFloatAsState(tiltPair.second, spring(stiffness = 120f), label = "tiltY")

    // Custom wallpaper photo picker
    val wallpaperPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val path = themeStore.importCustomWallpaper(uri)
                if (path != null) {
                    val updated = themeConfig.copy(
                        wallpaperPreset = WallpaperPreset.CUSTOM,
                        customWallpaperPath = path
                    )
                    themeStore.saveTheme(updated)
                    Toast.makeText(context, "Custom glass wallpaper applied", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Could not load selected image", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Derive Home Screen pages, Dock, and Folders
    val allAppsById = remember(installedApps) { installedApps.associateBy { it.id } }
    val dockApps = remember(installedApps, dockAppIds) {
        val saved = dockAppIds.mapNotNull { allAppsById[it] }
        if (saved.isNotEmpty()) saved.take(4) else repository.selectDefaultDock(installedApps)
    }
    val dockSet = remember(dockApps) { dockApps.map { it.id }.toSet() }
    val appsInFolders = remember(folders) { folders.flatMap { it.appIds }.toSet() }

    val homeSlots = remember(installedApps, folders, hiddenAppIds, dockSet, appsInFolders) {
        val folderSlots = folders.map { HomeSlot.Folder(it.id) }
        val appSlots = installedApps
            .filter { it.id !in hiddenAppIds && it.id !in dockSet && it.id !in appsInFolders }
            .map { HomeSlot.App(it.id) }
        folderSlots + appSlots
    }

    val cols = themeConfig.gridColumns.coerceIn(4, 5)
    val firstPageCapacity = cols * 3 // Space left for Smart Stack widget on Home page 1
    val otherPageCapacity = cols * 5
    val homePages = remember(homeSlots, cols) {
        if (homeSlots.isEmpty()) listOf(emptyList())
        else {
            val pages = mutableListOf<List<HomeSlot>>()
            pages.add(homeSlots.take(firstPageCapacity))
            var idx = firstPageCapacity
            while (idx < homeSlots.size) {
                pages.add(homeSlots.subList(idx, (idx + otherPageCapacity).coerceAtMost(homeSlots.size)))
                idx += otherPageCapacity
            }
            pages
        }
    }

    // Total pager: [TodayView] + [HomePages...] + [AppLibrary]
    val totalPages = 1 + homePages.size + 1
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { totalPages })

    // Back button behavior (standard launcher: dismiss overlays, return to home page)
    BackHandler {
        when {
            contextMenuApp != null -> contextMenuApp = null
            openFolder != null -> openFolder = null
            islandExpanded -> islandExpanded = false
            activeOverlay != ActiveOverlay.NONE -> activeOverlay = ActiveOverlay.NONE
            editMode -> editMode = false
            pagerState.currentPage != 1 -> scope.launch { pagerState.animateScrollToPage(1) }
        }
    }

    // Backdrop blur amount when overlay sheets are active
    val blurFraction by animateFloatAsState(
        targetValue = when {
            activeOverlay != ActiveOverlay.NONE -> 1f
            openFolder != null -> 0.85f
            contextMenuApp != null -> 0.72f
            islandExpanded -> 0.35f
            else -> 0f
        },
        animationSpec = tween(220),
        label = "backdrop_blur"
    )

    val toggleTorch: () -> Unit = {
        val next = !systemStatus.flashlightEnabled
        val ok = systemController.setTorch(next)
        systemStatus = systemStatus.copy(flashlightEnabled = next)
        if (!ok) {
            Toast.makeText(context, "Flashlight unavailable on this device", Toast.LENGTH_SHORT).show()
        }
    }

    val createFolderWithApp: (AppInfoItem) -> Unit = { app ->
        scope.launch {
            val existing = folders.firstOrNull()
            val updatedFolders = if (existing != null && app.id !in existing.appIds) {
                folders.map {
                    if (it.id == existing.id) it.copy(appIds = it.appIds + app.id) else it
                }
            } else {
                folders + FolderData(
                    id = UUID.randomUUID().toString(),
                    name = app.category.label,
                    appIds = listOf(app.id)
                )
            }
            themeStore.saveFolders(updatedFolders)
            Toast.makeText(context, "Added ${app.label} to folder", Toast.LENGTH_SHORT).show()
        }
    }

    val createEmptyQuickFolder: () -> Unit = {
        scope.launch {
            val candidates = homeSlots.filterIsInstance<HomeSlot.App>().take(2).map { it.appId }
            if (candidates.isEmpty()) {
                Toast.makeText(context, "No free apps to group yet", Toast.LENGTH_SHORT).show()
            } else {
                val newFolder = FolderData(
                    id = UUID.randomUUID().toString(),
                    name = "Glass Group",
                    appIds = candidates
                )
                themeStore.saveFolders(folders + newFolder)
                Toast.makeText(context, "Created folder 'Glass Group'", Toast.LENGTH_SHORT).show()
            }
        }
    }

    var dragAccumY by remember { mutableFloatStateOf(0f) }

    LiquidGlassTheme(config = themeConfig) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Layer 1: Animated Liquid Glass Wallpaper / Custom Photo with Gyro Parallax & Blur
            WallpaperCanvas(
                config = themeConfig,
                tiltX = smoothTiltX,
                tiltY = smoothTiltY,
                blurBackdropFraction = blurFraction
            )

            // Layer 2: Main Launcher Chrome (Status bar, Dynamic Island, Pager, Search Pill, Dock)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .pointerInput(activeOverlay, openFolder) {
                        if (activeOverlay == ActiveOverlay.NONE && openFolder == null) {
                            detectVerticalDragGestures(
                                onDragEnd = {
                                    when {
                                        dragAccumY > 120f -> activeOverlay = ActiveOverlay.SPOTLIGHT
                                        dragAccumY < -140f -> activeOverlay = ActiveOverlay.CONTROL_CENTER
                                    }
                                    dragAccumY = 0f
                                },
                                onDragCancel = { dragAccumY = 0f },
                                onVerticalDrag = { _, dragAmount ->
                                    dragAccumY += dragAmount
                                }
                            )
                        }
                    }
            ) {
                StatusBarRow(
                    timeText = timeText,
                    systemStatus = systemStatus,
                    onOpenNotifications = { activeOverlay = ActiveOverlay.LOCK_SCREEN },
                    onOpenControlCenter = { activeOverlay = ActiveOverlay.CONTROL_CENTER }
                )

                // Floating Dynamic Island Live Activity Capsule
                if (themeConfig.dynamicIslandEnabled) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = if (islandExpanded) 14.dp else 0.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        DynamicIsland(
                            activity = islandActivity,
                            expanded = islandExpanded,
                            media = media,
                            timer = timer,
                            systemStatus = systemStatus,
                            onToggleExpanded = { islandExpanded = !islandExpanded },
                            onSelectActivity = {
                                islandActivity = it
                                if (it == DynamicActivityType.IDLE) islandExpanded = false
                            },
                            onPlayPause = { media = media.copy(isPlaying = !media.isPlaying) },
                            onNextTrack = {
                                trackIndex = (trackIndex + 1) % tracks.size
                                media = media.copy(
                                    title = tracks[trackIndex].first,
                                    artist = tracks[trackIndex].second,
                                    progress = 0.08f,
                                    isPlaying = true
                                )
                            },
                            onPrevTrack = {
                                trackIndex = (trackIndex - 1 + tracks.size) % tracks.size
                                media = media.copy(
                                    title = tracks[trackIndex].first,
                                    artist = tracks[trackIndex].second,
                                    progress = 0.08f,
                                    isPlaying = true
                                )
                            },
                            onTimerToggle = { timer = timer.copy(isRunning = !timer.isRunning) },
                            onTimerReset = { timer = timer.copy(remainingSeconds = timer.totalSeconds, isRunning = false) },
                            onTimerAddMinute = {
                                timer = timer.copy(
                                    totalSeconds = timer.totalSeconds + 60,
                                    remainingSeconds = timer.remainingSeconds + 60
                                )
                            }
                        )
                    }
                }

                // Edit Mode Toolbar
                AnimatedVisibility(visible = editMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassCard(
                                shape = RoundedCornerShape(18.dp),
                                opacityBoost = 0.14f,
                                onClick = { activeOverlay = ActiveOverlay.CUSTOMIZER }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Rounded.Palette, null, tint = themeConfig.primaryTextColor(), modifier = Modifier.size(16.dp))
                                    Text("Studio", color = themeConfig.primaryTextColor(), fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            GlassCard(
                                shape = RoundedCornerShape(18.dp),
                                opacityBoost = 0.14f,
                                onClick = createEmptyQuickFolder
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Rounded.CreateNewFolder, null, tint = themeConfig.primaryTextColor(), modifier = Modifier.size(16.dp))
                                    Text("Folder", color = themeConfig.primaryTextColor(), fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                        GlassCard(
                            shape = RoundedCornerShape(18.dp),
                            tinted = true,
                            onClick = { editMode = false }
                        ) {
                            Text(
                                text = "Done",
                                color = themeConfig.primaryTextColor(),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                // Horizontal Pager: Today View | Home Pages | App Library
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { pageIdx ->
                    when {
                        pageIdx == 0 -> TodayViewPage(
                            weather = weather,
                            systemStatus = systemStatus,
                            dateText = dateText,
                            quickNote = quickNote,
                            onQuickNoteChange = { text -> scope.launch { themeStore.saveQuickNote(text) } },
                            onOpenSearch = { activeOverlay = ActiveOverlay.SPOTLIGHT },
                            onOpenCustomizer = { activeOverlay = ActiveOverlay.CUSTOMIZER },
                            onOpenControlCenter = { activeOverlay = ActiveOverlay.CONTROL_CENTER },
                            onOpenLockScreen = { activeOverlay = ActiveOverlay.LOCK_SCREEN }
                        )
                        pageIdx == totalPages - 1 -> AppLibraryPage(
                            apps = installedApps,
                            onLaunchApp = { repository.launchApp(it) },
                            onAppLongClick = { contextMenuApp = it }
                        )
                        else -> {
                            val homeIndex = pageIdx - 1
                            val slots = homePages.getOrNull(homeIndex).orEmpty()
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .combinedClickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = {
                                            if (islandExpanded) islandExpanded = false
                                        },
                                        onLongClick = { editMode = !editMode }
                                    )
                            ) {
                                if (isLoadingApps) {
                                    CircularProgressIndicator(
                                        color = themeConfig.accentColor(),
                                        modifier = Modifier.align(Alignment.Center)
                                    )
                                } else {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(18.dp)
                                    ) {
                                        // Smart Stack Widget on primary Home Screen
                                        if (homeIndex == 0) {
                                            SmartStackWidget(
                                                weather = weather,
                                                systemStatus = systemStatus,
                                                quickNote = quickNote,
                                                dateText = dateText,
                                                onTapWeather = { activeOverlay = ActiveOverlay.SPOTLIGHT },
                                                onTapCalendar = { activeOverlay = ActiveOverlay.SPOTLIGHT },
                                                onTapNote = { scope.launch { pagerState.animateScrollToPage(0) } }
                                            )
                                        }

                                        val rows = slots.chunked(cols)
                                        rows.forEachIndexed { rowIdx, rowSlots ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceEvenly
                                            ) {
                                                for (colIdx in 0 until cols) {
                                                    val slot = rowSlots.getOrNull(colIdx)
                                                    val animIdx = rowIdx * cols + colIdx
                                                    Box(
                                                        modifier = Modifier.weight(1f),
                                                        contentAlignment = Alignment.TopCenter
                                                    ) {
                                                        when (slot) {
                                                            is HomeSlot.App -> {
                                                                val app = allAppsById[slot.appId]
                                                                if (app != null) {
                                                                    GlassAppIcon(
                                                                        app = app,
                                                                        index = animIdx,
                                                                        editMode = editMode,
                                                                        showLabel = themeConfig.showLabels,
                                                                        onClick = {
                                                                            if (editMode) contextMenuApp = app
                                                                            else repository.launchApp(app)
                                                                        },
                                                                        onLongClick = {
                                                                            if (!editMode) contextMenuApp = app
                                                                        },
                                                                        onRemove = {
                                                                            scope.launch {
                                                                                themeStore.saveHiddenApps(hiddenAppIds + app.id)
                                                                            }
                                                                        }
                                                                    )
                                                                }
                                                            }
                                                            is HomeSlot.Folder -> {
                                                                val folder = folders.firstOrNull { it.id == slot.folderId }
                                                                if (folder != null) {
                                                                    GlassFolderIcon(
                                                                        folder = folder,
                                                                        allAppsById = allAppsById,
                                                                        index = animIdx,
                                                                        editMode = editMode,
                                                                        showLabel = themeConfig.showLabels,
                                                                        onClick = { openFolder = folder },
                                                                        onLongClick = { editMode = true }
                                                                    )
                                                                }
                                                            }
                                                            null -> Spacer(modifier = Modifier.size(1.dp))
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

                // Bottom Search Pill + Page Dots + Floating Glass Dock
                if (pagerState.currentPage in 1 until totalPages - 1) {
                    GlassCard(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(bottom = 10.dp),
                        shape = RoundedCornerShape(20.dp),
                        opacityBoost = 0.08f,
                        onClick = { activeOverlay = ActiveOverlay.SPOTLIGHT }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search",
                                tint = themeConfig.primaryTextColor().copy(alpha = 0.85f),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Search",
                                color = themeConfig.primaryTextColor().copy(alpha = 0.90f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Page Indicator Dots
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(totalPages) { idx ->
                        val selected = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(6.dp)
                                .width(if (selected) 16.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) themeConfig.primaryTextColor().copy(alpha = 0.92f)
                                    else themeConfig.primaryTextColor().copy(alpha = 0.34f)
                                )
                                .clickable { scope.launch { pagerState.animateScrollToPage(idx) } }
                        )
                    }
                }

                if (themeConfig.showDock && pagerState.currentPage != totalPages - 1) {
                    GlassDock(
                        apps = dockApps,
                        editMode = editMode,
                        onAppClick = { app ->
                            if (editMode) contextMenuApp = app
                            else repository.launchApp(app)
                        },
                        onAppLongClick = { app -> contextMenuApp = app },
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                } else {
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            // Layer 3: Expanded Folder Overlay
            val currentFolder = openFolder?.let { sel -> folders.firstOrNull { it.id == sel.id } }
            AnimatedVisibility(
                visible = currentFolder != null,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(140))
            ) {
                if (currentFolder != null) {
                    FolderSheet(
                        folder = currentFolder,
                        allAppsById = allAppsById,
                        onRename = { newName ->
                            scope.launch {
                                themeStore.saveFolders(
                                    folders.map { if (it.id == currentFolder.id) it.copy(name = newName) else it }
                                )
                            }
                        },
                        onLaunchApp = { repository.launchApp(it) },
                        onRemoveAppFromFolder = { app ->
                            scope.launch {
                                themeStore.saveFolders(
                                    folders.map {
                                        if (it.id == currentFolder.id) it.copy(appIds = it.appIds - app.id) else it
                                    }.filter { it.appIds.isNotEmpty() }
                                )
                            }
                        },
                        onDeleteFolder = {
                            scope.launch {
                                themeStore.saveFolders(folders.filterNot { it.id == currentFolder.id })
                                openFolder = null
                            }
                        },
                        onDismiss = { openFolder = null }
                    )
                }
            }

            // Layer 4: Long-Press App Context Menu Sheet
            val menuApp = contextMenuApp
            AnimatedVisibility(
                visible = menuApp != null,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(120))
            ) {
                if (menuApp != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.36f))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { contextMenuApp = null }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 42.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {}
                                ),
                            shape = RoundedCornerShape(28.dp),
                            opacityBoost = 0.16f,
                            elevation = 20.dp
                        ) {
                            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                Text(
                                    text = menuApp.label,
                                    color = themeConfig.primaryTextColor(),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                                )
                                ContextActionRow(Icons.AutoMirrored.Rounded.OpenInNew, "Open App", themeConfig.primaryTextColor()) {
                                    contextMenuApp = null
                                    repository.launchApp(menuApp)
                                }
                                ContextActionRow(Icons.Rounded.FolderOpen, "Add to Folder", themeConfig.primaryTextColor()) {
                                    contextMenuApp = null
                                    createFolderWithApp(menuApp)
                                }
                                ContextActionRow(Icons.Rounded.Edit, "Edit Home Screen", themeConfig.primaryTextColor()) {
                                    contextMenuApp = null
                                    editMode = true
                                }
                                ContextActionRow(Icons.Rounded.Palette, "Liquid Glass Studio", themeConfig.primaryTextColor()) {
                                    contextMenuApp = null
                                    activeOverlay = ActiveOverlay.CUSTOMIZER
                                }
                                ContextActionRow(Icons.Rounded.Info, "App Info", themeConfig.primaryTextColor()) {
                                    contextMenuApp = null
                                    repository.openAppInfo(menuApp.packageName)
                                }
                                ContextActionRow(Icons.Rounded.VisibilityOff, "Hide from Home", themeConfig.secondaryTextColor()) {
                                    contextMenuApp = null
                                    scope.launch { themeStore.saveHiddenApps(hiddenAppIds + menuApp.id) }
                                }
                                ContextActionRow(Icons.Rounded.DeleteOutline, "Uninstall", Color(0xFFF87171)) {
                                    contextMenuApp = null
                                    repository.uninstallApp(menuApp.packageName)
                                }
                            }
                        }
                    }
                }
            }

            // Layer 5: Full-screen Overlays (Control Center, Lock Screen, Spotlight, Theme Customizer)
            AnimatedVisibility(
                visible = activeOverlay == ActiveOverlay.CONTROL_CENTER,
                enter = slideInVertically { -it / 2 } + fadeIn(tween(220)),
                exit = slideOutVertically { -it / 2 } + fadeOut(tween(180))
            ) {
                ControlCenterOverlay(
                    status = systemStatus,
                    media = media,
                    onToggleAirplane = {
                        systemStatus = systemStatus.copy(airplaneMode = !systemStatus.airplaneMode)
                        systemController.openAirplaneSettings()
                    },
                    onToggleCellular = {
                        systemStatus = systemStatus.copy(cellularEnabled = !systemStatus.cellularEnabled)
                        systemController.openConnectivityPanel()
                    },
                    onToggleWifi = {
                        systemStatus = systemStatus.copy(wifiEnabled = !systemStatus.wifiEnabled)
                        systemController.openWifiSettings()
                    },
                    onToggleBluetooth = {
                        systemStatus = systemStatus.copy(bluetoothEnabled = !systemStatus.bluetoothEnabled)
                        systemController.openBluetoothSettings()
                    },
                    onToggleHotspot = {
                        systemStatus = systemStatus.copy(hotspotEnabled = !systemStatus.hotspotEnabled)
                        systemController.openConnectivityPanel()
                    },
                    onToggleTorch = toggleTorch,
                    onToggleRotate = {
                        val next = !systemStatus.autoRotateEnabled
                        systemStatus = systemStatus.copy(autoRotateEnabled = next)
                        if (!systemController.setAutoRotate(next)) {
                            Toast.makeText(context, "Grant Modify System Settings to toggle rotation", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onBrightnessChange = { value ->
                        systemStatus = systemStatus.copy(brightness = value)
                        systemController.setBrightness(activity, value)
                    },
                    onVolumeChange = { value ->
                        systemStatus = systemStatus.copy(volume = value)
                        systemController.setVolume(value)
                    },
                    onSelectFocus = { mode ->
                        systemStatus = systemStatus.copy(activeFocus = mode)
                        Toast.makeText(context, "${mode.label} ${if (mode == com.liquidglass.launcher.model.FocusMode.NONE) "off" else "enabled"}", Toast.LENGTH_SHORT).show()
                    },
                    onPlayPause = { media = media.copy(isPlaying = !media.isPlaying) },
                    onNextTrack = {
                        trackIndex = (trackIndex + 1) % tracks.size
                        media = media.copy(title = tracks[trackIndex].first, artist = tracks[trackIndex].second, progress = 0.08f, isPlaying = true)
                    },
                    onPrevTrack = {
                        trackIndex = (trackIndex - 1 + tracks.size) % tracks.size
                        media = media.copy(title = tracks[trackIndex].first, artist = tracks[trackIndex].second, progress = 0.08f, isPlaying = true)
                    },
                    onOpenCast = { systemController.openCastSettings() },
                    onOpenTimer = {
                        islandActivity = DynamicActivityType.TIMER
                        islandExpanded = true
                        activeOverlay = ActiveOverlay.NONE
                    },
                    onOpenCalculator = { systemController.openCalculator() },
                    onOpenCamera = { repository.openCamera() },
                    onOpenSettings = { systemController.openSystemSettings() },
                    onOpenCustomizer = { activeOverlay = ActiveOverlay.CUSTOMIZER },
                    onDismiss = { activeOverlay = ActiveOverlay.NONE }
                )
            }

            AnimatedVisibility(
                visible = activeOverlay == ActiveOverlay.LOCK_SCREEN,
                enter = slideInVertically { -it } + fadeIn(tween(240)),
                exit = slideOutVertically { -it } + fadeOut(tween(200))
            ) {
                LockScreenOverlay(
                    timeText = timeText,
                    dateText = dateText,
                    weather = weather,
                    systemStatus = systemStatus,
                    notifications = displayedNotifications,
                    hasNotificationAccess = hasNotificationAccess,
                    onRequestNotificationAccess = { systemController.openNotificationAccessSettings() },
                    onDismissNotification = { notif ->
                        if (notif.isReal) GlassNotificationListener.dismiss(notif.id)
                        else dismissedSampleIds = dismissedSampleIds + notif.id
                    },
                    onClearAllNotifications = {
                        if (hasNotificationAccess) GlassNotificationListener.dismissAll()
                        dismissedSampleIds = sampleNotifications.map { it.id }.toSet()
                    },
                    onToggleTorch = toggleTorch,
                    onOpenCamera = { repository.openCamera() },
                    onUnlock = { activeOverlay = ActiveOverlay.NONE }
                )
            }

            AnimatedVisibility(
                visible = activeOverlay == ActiveOverlay.SPOTLIGHT,
                enter = fadeIn(tween(180)) + slideInVertically { -40 },
                exit = fadeOut(tween(140)) + slideOutVertically { -40 }
            ) {
                SpotlightOverlay(
                    apps = installedApps,
                    torchEnabled = systemStatus.flashlightEnabled,
                    onLaunchApp = { repository.launchApp(it) },
                    onWebSearch = { repository.openWebSearch(it) },
                    onToggleTorch = toggleTorch,
                    onOpenWifi = { systemController.openWifiSettings() },
                    onApplyIconStyle = { style ->
                        scope.launch { themeStore.saveTheme(themeConfig.copy(iconStyle = style)) }
                    },
                    onOpenCustomizer = { activeOverlay = ActiveOverlay.CUSTOMIZER },
                    onDismiss = { activeOverlay = ActiveOverlay.NONE }
                )
            }

            AnimatedVisibility(
                visible = activeOverlay == ActiveOverlay.CUSTOMIZER,
                enter = slideInVertically { it } + fadeIn(tween(220)),
                exit = slideOutVertically { it } + fadeOut(tween(180))
            ) {
                ThemeCustomizerSheet(
                    config = themeConfig,
                    isDefaultLauncher = systemController.isDefaultLauncher(),
                    hasNotificationAccess = hasNotificationAccess,
                    hiddenAppsCount = hiddenAppIds.size,
                    onUpdateConfig = { updated -> scope.launch { themeStore.saveTheme(updated) } },
                    onPickCustomWallpaper = {
                        wallpaperPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onResetDefaults = {
                        scope.launch { themeStore.saveTheme(GlassThemeConfig()) }
                    },
                    onRestoreHiddenApps = {
                        scope.launch {
                            themeStore.saveHiddenApps(emptySet())
                            Toast.makeText(context, "Hidden apps restored", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onRequestDefaultLauncher = {
                        activity?.let { systemController.requestDefaultLauncher(it) }
                    },
                    onRequestNotificationAccess = { systemController.openNotificationAccessSettings() },
                    onDismiss = { activeOverlay = ActiveOverlay.NONE }
                )
            }
        }
    }
}

@Composable
private fun ContextActionRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
        Text(text = label, color = tint, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
    }
}
