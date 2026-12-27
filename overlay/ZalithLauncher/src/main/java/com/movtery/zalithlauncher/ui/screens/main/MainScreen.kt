/*
 * Zalith Launcher 2 — Aerix Launcher plus (Modrinth-inspired Android UI)
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.screens.main

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.coroutine.TaskSystem
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.components.CardTitleLayout
import com.movtery.zalithlauncher.ui.guide.sendStartGuideOnce
import com.movtery.zalithlauncher.ui.screens.BackStackNavKey
import com.movtery.zalithlauncher.ui.screens.NavStateHost
import com.movtery.zalithlauncher.ui.screens.NestedNavDisplay
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.ui.screens.content.AccountManageScreen
import com.movtery.zalithlauncher.ui.screens.content.DownloadScreen
import com.movtery.zalithlauncher.ui.screens.content.FileSelectorScreen
import com.movtery.zalithlauncher.ui.screens.content.FirstLoginMenu
import com.movtery.zalithlauncher.ui.screens.content.LauncherScreen
import com.movtery.zalithlauncher.ui.screens.content.LicenseScreen
import com.movtery.zalithlauncher.ui.screens.content.LogViewScreen
import com.movtery.zalithlauncher.ui.screens.content.MultiplayerScreen
import com.movtery.zalithlauncher.ui.screens.content.SettingsScreen
import com.movtery.zalithlauncher.ui.screens.content.VersionExportScreen
import com.movtery.zalithlauncher.ui.screens.content.VersionSettingsScreen
import com.movtery.zalithlauncher.ui.screens.content.VersionsManageScreen
import com.movtery.zalithlauncher.ui.screens.content.WebViewScreen
import com.movtery.zalithlauncher.ui.screens.content.addoninfo.AddonInfoScreen
import com.movtery.zalithlauncher.ui.screens.content.navigateToDownload
import com.movtery.zalithlauncher.ui.screens.navigateTo
import com.movtery.zalithlauncher.ui.screens.onBack
import com.movtery.zalithlauncher.ui.screens.rememberTransitionSpec
import com.movtery.zalithlauncher.ui.theme.backgroundColor
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onBackgroundColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import com.movtery.zalithlauncher.utils.animation.getAnimateTween
import com.movtery.zalithlauncher.utils.file.formatFileSize
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import com.movtery.zalithlauncher.viewmodel.LocalBackgroundViewModel
import com.movtery.zalithlauncher.viewmodel.ModifyVersionViewModel
import com.movtery.zalithlauncher.viewmodel.ModpackImportViewModel
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import com.movtery.zalithlauncher.viewmodel.sendKeepScreen
import com.movtery.zalithlauncher.viewmodel.sendToast
import androidx.compose.animation.core.spring
import androidx.compose.ui.platform.LocalContext
import com.movtery.zalithlauncher.ui.aerix.AerixActions
import com.movtery.zalithlauncher.ui.aerix.AerixColors
import com.movtery.zalithlauncher.ui.aerix.AerixDownloadPage
import com.movtery.zalithlauncher.ui.aerix.AerixGlassHost
import com.movtery.zalithlauncher.ui.aerix.AerixHome
import com.movtery.zalithlauncher.ui.aerix.AerixRoute
import com.movtery.zalithlauncher.ui.aerix.AerixScreen
import com.movtery.zalithlauncher.ui.aerix.AerixSession
import com.movtery.zalithlauncher.ui.aerix.AerixSurfaceTheme
import com.movtery.zalithlauncher.ui.aerix.AerixSettingsPage
import com.movtery.zalithlauncher.ui.aerix.AerixVersionPage
import com.movtery.zalithlauncher.ui.aerix.LocalAerixPalette
import com.movtery.zalithlauncher.ui.aerix.LocalAerixSound
import com.movtery.zalithlauncher.ui.aerix.loadWidgets
import com.movtery.zalithlauncher.ui.aerix.rememberAerixSound

/**
 * Mirrors the top of the upstream back stack into `currentKey` immediately after a push.
 *
 * [NavigationUI] only syncs the key while it is composed, which is a chicken-and-egg problem for a
 * shell that replaces the launcher home screen. Doing it here keeps every navigation action
 * observable no matter where it comes from.
 */
private fun ScreenBackStackViewModel.syncMainKey() {
    mainScreen.currentKey = mainScreen.backStack.lastOrNull()
}

@Composable
fun MainScreen(
    screenBackStackModel: ScreenBackStackViewModel,
    eventViewModel: EventViewModel,
    modpackImportViewModel: ModpackImportViewModel,
    modifyVersionViewModel: ModifyVersionViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        AerixSession.attach(context.applicationContext)
        AerixSession.loadWidgets(context.applicationContext)
    }

    var noTasksRunning by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        TaskSystem.tasksFlow.collect { tasks ->
            val noTasks = tasks.isEmpty()
            eventViewModel.sendKeepScreen(!noTasks)
            noTasksRunning = noTasks
        }
    }

    val isTaskMenuExpanded = LauncherSettings.launcherTaskMenuExpanded.state
    fun changeTasksExpandedState() {
        LauncherSettings.launcherTaskMenuExpanded.save(!isTaskMenuExpanded)
    }

    val toMainScreen: () -> Unit = {
        screenBackStackModel.mainScreen.clearWith(NormalNavKey.LauncherMain)
        screenBackStackModel.syncMainKey()
    }
    val toDiscoverScreen: () -> Unit = {
        screenBackStackModel.navigateToDownload(screenBackStackModel.downloadModPackScreen)
    }
    val toLibraryScreen: () -> Unit = {
        screenBackStackModel.mainScreen.removeAndNavigateTo(
            removes = screenBackStackModel.clearBeforeNavKeys,
            screenKey = NormalNavKey.VersionsManager
        )
        screenBackStackModel.syncMainKey()
    }
    val toSkinsScreen: () -> Unit = {
        screenBackStackModel.mainScreen.navigateTo(
            screenKey = NestedNavKey.AccountManager(FirstLoginMenu.NONE),
            useClassEquality = true
        )
        screenBackStackModel.syncMainKey()
    }
    val toSettingsScreen: () -> Unit = {
        screenBackStackModel.mainScreen.removeAndNavigateTo(
            removes = screenBackStackModel.clearBeforeNavKeys,
            screenKey = screenBackStackModel.settingsScreen
        )
        screenBackStackModel.syncMainKey()
    }
    val openFileManager: () -> Unit = {
        eventViewModel.sendEvent(
            EventViewModel.Event.OpenFileManager(
                rootPath = PathManager.DIR_FILES_EXTERNAL.absolutePath
            )
        )
    }

    // Track the real back stack here instead of trusting currentKey alone: NavigationUI only mirrors
    // the stack into currentKey while it is composed, and it is only composed while an upstream
    // screen is already open. That circular dependency meant every push (downloads, settings,
    // accounts, web links, log view, version manager, ...) was invisible and taps looked dead.
    val mainBackStack = screenBackStackModel.mainScreen.backStack
    val backStackTop = mainBackStack.lastOrNull()
    LaunchedEffect(backStackTop) {
        screenBackStackModel.mainScreen.currentKey = backStackTop
    }
    val mainScreenKey = screenBackStackModel.mainScreen.currentKey
    val inUpstreamScreen = mainScreenKey != null && mainScreenKey !is NormalNavKey.LauncherMain

    val versions by VersionsManager.versions.collectAsStateWithLifecycle()
    val currentVersion by VersionsManager.currentVersion.collectAsStateWithLifecycle()

    val sound = rememberAerixSound()
    LaunchedEffect(AerixSession.soundEnabled) {
        sound.enabled = AerixSession.soundEnabled
    }

    val routeStack = remember { mutableStateListOf(AerixRoute.HOME) }
    val route = routeStack.lastOrNull() ?: AerixRoute.HOME
    var forward by remember { mutableStateOf(true) }

    LaunchedEffect(route) {
        sound.whoosh()
    }

    fun navigate(target: AerixRoute) {
        if (target == route) return
        forward = true
        routeStack.add(target)
        if (inUpstreamScreen) toMainScreen()
    }

    fun openTab(target: AerixRoute) {
        forward = true
        routeStack.clear()
        routeStack.add(AerixRoute.HOME)
        if (target != AerixRoute.HOME) routeStack.add(target)
        if (inUpstreamScreen) toMainScreen()
    }

    fun goBack() {
        when {
            inUpstreamScreen -> {
                // Pop the top of the upstream stack (nested-aware). Popping the *first* entry used to
                // remove the launcher home key and strand the user on an unreachable screen.
                onBack(mainBackStack)
                screenBackStackModel.syncMainKey()
            }
            routeStack.size > 1 -> {
                forward = false
                routeStack.removeAt(routeStack.lastIndex)
            }
        }
    }

    val openDownloadPage: (AerixDownloadPage) -> Unit = { page ->
        val target = when (page) {
            AerixDownloadPage.GAME -> screenBackStackModel.downloadGameScreen
            AerixDownloadPage.MODPACK -> screenBackStackModel.downloadModPackScreen
            AerixDownloadPage.MOD -> screenBackStackModel.downloadModScreen
            AerixDownloadPage.RESOURCE_PACK -> screenBackStackModel.downloadResourcePackScreen
            AerixDownloadPage.SAVES -> screenBackStackModel.downloadSavesScreen
            AerixDownloadPage.SHADERS -> screenBackStackModel.downloadShadersScreen
            AerixDownloadPage.FAVORITES -> screenBackStackModel.downloadFavoritesScreen
        }
        screenBackStackModel.navigateToDownload(target)
        screenBackStackModel.syncMainKey()
    }

    val openSettingsPage: (AerixSettingsPage) -> Unit = { page ->
        val key: NormalNavKey.Settings = when (page) {
            AerixSettingsPage.RENDERER -> NormalNavKey.Settings.Renderer
            AerixSettingsPage.GAME -> NormalNavKey.Settings.Game
            AerixSettingsPage.CONTROL -> NormalNavKey.Settings.Control
            AerixSettingsPage.GAMEPAD -> NormalNavKey.Settings.Gamepad
            AerixSettingsPage.LAUNCHER -> NormalNavKey.Settings.Launcher
            AerixSettingsPage.JAVA -> NormalNavKey.Settings.JavaManager
            AerixSettingsPage.CONTROL_MANAGER -> NormalNavKey.Settings.ControlManager
            AerixSettingsPage.ABOUT -> NormalNavKey.Settings.AboutInfo
        }
        screenBackStackModel.settingsScreen.clearWith(key)
        screenBackStackModel.mainScreen.removeAndNavigateTo(
            removes = screenBackStackModel.clearBeforeNavKeys,
            screenKey = screenBackStackModel.settingsScreen
        )
        screenBackStackModel.syncMainKey()
    }

    val openVersionPage: (Version, AerixVersionPage) -> Unit = { version, page ->
        if (page == AerixVersionPage.EXPORT) {
            screenBackStackModel.mainScreen.navigateTo(
                screenKey = NestedNavKey.VersionExport(version),
                useClassEquality = true
            )
            screenBackStackModel.syncMainKey()
        } else {
            val nested = NestedNavKey.VersionSettings(version)
            nested.clearWith(
                when (page) {
                    AerixVersionPage.OVERVIEW -> NormalNavKey.Versions.OverView
                    AerixVersionPage.CONFIG -> NormalNavKey.Versions.Config
                    AerixVersionPage.MODIFY -> NormalNavKey.Versions.ModifyVersion
                    AerixVersionPage.MODS -> NormalNavKey.Versions.ModsManager
                    AerixVersionPage.SAVES -> NormalNavKey.Versions.SavesManager
                    AerixVersionPage.PACKS -> NormalNavKey.Versions.ResourcePackManager
                    AerixVersionPage.SHADERS -> NormalNavKey.Versions.ShadersManager
                    AerixVersionPage.SCREENSHOTS -> NormalNavKey.Versions.ScreenshotsManager
                    AerixVersionPage.SERVERS -> NormalNavKey.Versions.ServerList
                    AerixVersionPage.EXPORT -> NormalNavKey.Versions.OverView
                }
            )
            screenBackStackModel.mainScreen.removeAndNavigateTo(
                remove = NestedNavKey.VersionSettings::class,
                screenKey = nested,
                useClassEquality = true
            )
            screenBackStackModel.syncMainKey()
        }
    }

    val openLogView: () -> Unit = {
        val logPath = currentVersion?.getLatestLog()?.absolutePath
        if (logPath != null) {
            screenBackStackModel.mainScreen.navigateTo(NormalNavKey.LogView(logPath))
            screenBackStackModel.syncMainKey()
        } else {
            eventViewModel.sendToast(androidText("No log file yet - start the game once"))
        }
    }

    val actions = AerixActions(
        launch = { version ->
            sound.launch()
            eventViewModel.sendEvent(EventViewModel.Event.Launch.Game(version))
        },
        select = { version -> VersionsManager.saveVersion(version) },
        openDownloadPage = openDownloadPage,
        openAccountsUpstream = toSkinsScreen,
        openSettingsPage = openSettingsPage,
        openVersionsUpstream = toLibraryScreen,
        openVersionPage = openVersionPage,
        openLogView = openLogView,
        openWeb = { url ->
            screenBackStackModel.mainScreen.navigateTo(NormalNavKey.WebScreen(url))
            screenBackStackModel.syncMainKey()
        },
        openFolder = { file ->
            eventViewModel.sendEvent(
                EventViewModel.Event.OpenFileManager(rootPath = file.absolutePath)
            )
        },
        openFiles = openFileManager,
        playServer = { address ->
            val target = currentVersion?.takeIf { it.isValid() }
            if (target != null) {
                eventViewModel.sendEvent(
                    EventViewModel.Event.Launch.PlayServer(target, address)
                )
            } else {
                eventViewModel.sendToast(androidText("No instance selected"))
            }
        },
        notify = { message -> eventViewModel.sendToast(androidText(message)) }
    )

    // Only intercept back when there is something to go back to, so the system can still exit
    // the launcher from the home screen.
    BackHandler(enabled = inUpstreamScreen || routeStack.size > 1) { goBack() }

    CompositionLocalProvider(
        LocalAerixPalette provides AerixSession.palette,
        LocalAerixSound provides sound
    ) {
        // Colours, shapes and the black text outline apply to the Aerix pages *and* to every
        // upstream screen the shell still opens, so nothing falls back to the stock Material look.
        AerixSurfaceTheme {
        if (inUpstreamScreen) {
            AerixGlassHost(
                palette = AerixSession.palette,
                onBack = {
                    onBack(mainBackStack)
                    screenBackStackModel.syncMainKey()
                }
            ) {
                NavStateHost(rootKey = screenBackStackModel.mainScreen) {
                    NavigationUI(
                        modifier = Modifier.fillMaxSize(),
                        screenBackStackModel = screenBackStackModel,
                        toMainScreen = toMainScreen,
                        eventViewModel = eventViewModel,
                        modpackImportViewModel = modpackImportViewModel,
                        modifyVersionViewModel = modifyVersionViewModel,
                        submitError = submitError
                    )
                }
            }
        } else {
            AnimatedContent(
                targetState = route,
                transitionSpec = {
                    val sign = if (forward) 1 else -1
                    (
                        slideInHorizontally(spring(dampingRatio = 0.80f, stiffness = 420f)) { width ->
                            sign * width / 8
                        } + fadeIn(spring(dampingRatio = 0.80f, stiffness = 420f))
                    ).togetherWith(
                        slideOutHorizontally(spring(dampingRatio = 0.85f, stiffness = 500f)) { width ->
                            -sign * width / 12
                        } + fadeOut(spring(dampingRatio = 0.85f, stiffness = 500f))
                    )
                },
                label = "aerix-route"
            ) { target ->
                if (target == AerixRoute.HOME) {
                    AerixHome(
                        versions = versions,
                        currentVersion = currentVersion,
                        actions = actions,
                        onOpenTab = { destination -> openTab(destination) }
                    )
                } else {
                    AerixScreen(
                        route = target,
                        versions = versions,
                        currentVersion = currentVersion,
                        actions = actions,
                        onNavigate = { destination -> openTab(destination) },
                        onBack = { goBack() }
                    )
                }
            }
        }

        // Only put a full size layer on top of the shell while the task drawer can actually show:
        // nothing in the overlay should ever sit above the UI and eat taps.
        if (isTaskMenuExpanded) {
            Box(modifier = Modifier.fillMaxSize()) {
                TaskMenu(
                    isExpanded = isTaskMenuExpanded,
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.34f)
                        .align(Alignment.CenterStart)
                        .padding(all = 8.dp)
                ) {
                    changeTasksExpandedState()
                }
            }
        }
            }
}
}

@Composable
private fun NavigationUI(
    modifier: Modifier = Modifier,
    screenBackStackModel: ScreenBackStackViewModel,
    toMainScreen: () -> Unit,
    eventViewModel: EventViewModel,
    modpackImportViewModel: ModpackImportViewModel,
    modifyVersionViewModel: ModifyVersionViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    val backStack = screenBackStackModel.mainScreen.backStack
    val currentKey = backStack.lastOrNull()

    LaunchedEffect(currentKey) {
        screenBackStackModel.mainScreen.currentKey = currentKey
    }

    if (backStack.isNotEmpty()) {
        val navigateToVersions: (Version) -> Unit = { version ->
            screenBackStackModel.mainScreen.navigateTo(
                screenKey = NestedNavKey.VersionSettings(version),
                useClassEquality = true
            )
        }
        val navigateToExport: (Version) -> Unit = { version ->
            screenBackStackModel.mainScreen.removeAndNavigateTo(
                remove = NestedNavKey.VersionSettings::class,
                screenKey = NestedNavKey.VersionExport(version),
                useClassEquality = true
            )
        }

        NestedNavDisplay(
            ownerKey = screenBackStackModel.mainScreen,
            backStack = backStack,
            modifier = modifier,
            onBack = {
                onBack(backStack)
            },
            transitionSpec = rememberTransitionSpec(),
            popTransitionSpec = rememberTransitionSpec(),
            entryProvider = entryProvider {
                entry<NormalNavKey.LauncherMain> {
                    LauncherScreen(
                        backStackViewModel = screenBackStackModel,
                        navigateToVersions = navigateToVersions,
                        onLaunchGame = { version ->
                            eventViewModel.sendEvent(
                                EventViewModel.Event.Launch.Game(version)
                            )
                        },
                        onQuickPlayServer = { version, address ->
                            val target = (version ?: VersionsManager.currentVersion.value)?.takeIf { it.isValid() }
                            if (target != null) {
                                eventViewModel.sendEvent(
                                    EventViewModel.Event.Launch.PlayServer(target, address)
                                )
                            } else {
                                eventViewModel.sendToast(androidText(R.string.game_launch_no_version))
                                screenBackStackModel.mainScreen.navigateTo(NormalNavKey.VersionsManager)
                            }
                        },
                        onOpenLink = {
                            eventViewModel.sendEvent(EventViewModel.Event.OpenLink(it))
                        },
                        startGuideOnce = { keys ->
                            eventViewModel.sendStartGuideOnce(keys)
                        }
                    )
                }
                entry<NestedNavKey.Settings> { key ->
                    SettingsScreen(
                        key = key,
                        backStackViewModel = screenBackStackModel,
                        openLicenseScreen = { raw ->
                            backStack.navigateTo(NormalNavKey.License(raw))
                        },
                        eventViewModel = eventViewModel,
                        submitError = submitError
                    )
                }
                entry<NormalNavKey.License> { key ->
                    LicenseScreen(
                        key = key,
                        backStackViewModel = screenBackStackModel
                    )
                }
                entry<NestedNavKey.AccountManager> { key ->
                    AccountManageScreen(
                        key = key,
                        backStackViewModel = screenBackStackModel,
                        backToMainScreen = toMainScreen,
                        openLink = { url ->
                            eventViewModel.sendEvent(EventViewModel.Event.OpenLink(url))
                        },
                        eventViewModel = eventViewModel,
                        submitError = submitError
                    )
                }
                entry<NormalNavKey.WebScreen> { key ->
                    WebViewScreen(
                        key = key,
                        backStackViewModel = screenBackStackModel,
                        eventViewModel = eventViewModel
                    )
                }
                entry<NormalNavKey.VersionsManager> {
                    VersionsManageScreen(
                        backScreenViewModel = screenBackStackModel,
                        navigateToVersions = navigateToVersions,
                        navigateToExport = navigateToExport,
                        eventViewModel = eventViewModel,
                        submitError = submitError
                    )
                }
                entry<NormalNavKey.FileSelector> { key ->
                    FileSelectorScreen(
                        key = key,
                        backScreenViewModel = screenBackStackModel
                    ) {
                        backStack.removeLastOrNull()
                    }
                }
                entry<NestedNavKey.VersionSettings> { key ->
                    VersionSettingsScreen(
                        key = key,
                        modifyViewModel = modifyVersionViewModel,
                        backScreenViewModel = screenBackStackModel,
                        backToMainScreen = toMainScreen,
                        onExportModpack = {
                            navigateToExport(key.version)
                        },
                        eventViewModel = eventViewModel,
                        submitError = submitError
                    )
                }
                entry<NestedNavKey.VersionExport> { key ->
                    VersionExportScreen(
                        key = key,
                        backScreenViewModel = screenBackStackModel,
                        eventViewModel = eventViewModel,
                        backToMainScreen = toMainScreen
                    )
                }
                entry<NestedNavKey.Download> { key ->
                    DownloadScreen(
                        key = key,
                        backScreenViewModel = screenBackStackModel,
                        eventViewModel = eventViewModel,
                        modpackImportViewModel = modpackImportViewModel,
                        submitError = submitError
                    )
                }
                entry<NestedNavKey.AddonInfo> { key ->
                    AddonInfoScreen(
                        key = key,
                        mainScreenKey = screenBackStackModel.mainScreen.currentKey,
                        addonInfoScreenKey = key.currentKey,
                        eventViewModel = eventViewModel,
                        submitError = submitError,
                    )
                }
                entry<NormalNavKey.Multiplayer> {
                    MultiplayerScreen(
                        backScreenViewModel = screenBackStackModel,
                        eventViewModel = eventViewModel
                    )
                }
                entry<NormalNavKey.LogView> { key ->
                    LogViewScreen(
                        key = key,
                        backStackViewModel = screenBackStackModel,
                    )
                }
            }
        )
    } else {
        Box(modifier)
    }
}

@Composable
private fun TaskMenu(
    isExpanded: Boolean,
    modifier: Modifier = Modifier,
    changeExpandedState: () -> Unit = {}
) {
    val tasks by TaskSystem.tasksFlow.collectAsStateWithLifecycle()
    val show = isExpanded && tasks.isNotEmpty()

    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    AnimatedVisibility(
        modifier = modifier,
        enter = slideInHorizontally(
            initialOffsetX = { if (isRtl) it else -it },
            animationSpec = getAnimateTween()
        ) + fadeIn(),
        exit = slideOutHorizontally(
            targetOffsetX = { if (isRtl) it else -it },
            animationSpec = getAnimateTween()
        ) + fadeOut(),
        visible = show
    ) {
        ElevatedCard(
            modifier = Modifier
                .fillMaxSize()
                .padding(all = 4.dp),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = AerixColors.Surface,
                contentColor = AerixColors.TextPrimary
            ),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp)
        ) {
            Column {
                CardTitleLayout(blur = 0, color = AerixColors.Surface) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        IconButton(
                            modifier = Modifier
                                .size(28.dp)
                                .align(Alignment.CenterStart),
                            onClick = changeExpandedState
                        ) {
                            Icon(
                                modifier = Modifier.size(24.dp),
                                painter = painterResource(R.drawable.ic_arrow_left_rounded),
                                contentDescription = stringResource(R.string.generic_collapse),
                                tint = AerixColors.TextPrimary
                            )
                        }

                        Text(
                            modifier = Modifier.align(Alignment.Center),
                            text = "Downloads",
                            fontWeight = FontWeight.SemiBold,
                            color = AerixColors.TextPrimary
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(tasks, key = { it.id }) { task ->
                        val taskProgress by task.progress.collectAsStateWithLifecycle()
                        val taskMessage by task.message.collectAsStateWithLifecycle()
                        val rateBytesPerSec by task.rateBytesPerSec.collectAsStateWithLifecycle()

                        TaskItem(
                            taskProgress = taskProgress,
                            taskMessage = taskMessage,
                            rateBytesPerSec = rateBytesPerSec,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TaskSystem.cancelTask(task.id)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskItem(
    taskProgress: Float,
    taskMessage: AndroidStringText?,
    rateBytesPerSec: Long?,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(10.dp),
    color: Color = cardColor(false),
    contentColor: Color = onCardColor(),
    onCancelClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = color,
        contentColor = contentColor,
        border = BorderStroke(1.dp, AerixColors.Border)
    ) {
        Row(
            modifier = Modifier.padding(all = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                taskMessage?.let { message ->
                    AndroidStringText(
                        text = message,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = AerixColors.TextPrimary
                        ),
                        maxLines = 1
                    )
                }

                if (taskProgress < 0) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = AerixColors.Emerald,
                        trackColor = AerixColors.InputBg
                    )
                } else {
                    LinearProgressIndicator(
                        progress = { taskProgress },
                        modifier = Modifier.fillMaxWidth(),
                        color = AerixColors.Emerald,
                        trackColor = AerixColors.InputBg
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    taskProgress.takeIf { it >= 0f }?.let { progress ->
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            color = AerixColors.Emerald,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    rateBytesPerSec?.let { bytes ->
                        val text = remember(bytes) { "${formatFileSize(bytes)}/s" }
                        Text(
                            text = text,
                            color = AerixColors.TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            IconButton(
                modifier = Modifier.size(28.dp),
                onClick = onCancelClick
            ) {
                Icon(
                    modifier = Modifier.size(18.dp),
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = stringResource(R.string.generic_cancel),
                    tint = AerixColors.TextSecondary
                )
            }
        }
    }
}
