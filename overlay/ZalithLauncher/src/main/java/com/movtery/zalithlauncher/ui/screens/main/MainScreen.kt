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

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.movtery.zalithlauncher.ui.components.BackgroundCard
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
import com.movtery.zalithlauncher.ui.theme.AerixColors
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

@Composable
fun MainScreen(
    screenBackStackModel: ScreenBackStackViewModel,
    eventViewModel: EventViewModel,
    modpackImportViewModel: ModpackImportViewModel,
    modifyVersionViewModel: ModifyVersionViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    // Monitor active background tasks (downloads, installs)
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
    }
    val toDiscoverScreen: () -> Unit = {
        screenBackStackModel.navigateToDownload(screenBackStackModel.downloadModPackScreen)
    }
    val toCreateInstanceScreen: () -> Unit = {
        screenBackStackModel.navigateToDownload(screenBackStackModel.downloadGameScreen)
    }
    val toLibraryScreen: () -> Unit = {
        screenBackStackModel.mainScreen.removeAndNavigateTo(
            removes = screenBackStackModel.clearBeforeNavKeys,
            screenKey = NormalNavKey.VersionsManager
        )
    }
    val toSkinsScreen: () -> Unit = {
        screenBackStackModel.mainScreen.navigateTo(
            screenKey = NestedNavKey.AccountManager(FirstLoginMenu.NONE),
            useClassEquality = true
        )
    }
    val toMultiplayerScreen: () -> Unit = {
        screenBackStackModel.mainScreen.removeAndNavigateTo(
            removes = screenBackStackModel.clearBeforeNavKeys,
            screenKey = NormalNavKey.Multiplayer
        )
    }
    val toSettingsScreen: () -> Unit = {
        screenBackStackModel.mainScreen.removeAndNavigateTo(
            removes = screenBackStackModel.clearBeforeNavKeys,
            screenKey = screenBackStackModel.settingsScreen
        )
    }
    val openFileManager: () -> Unit = {
        eventViewModel.sendEvent(
            EventViewModel.Event.OpenFileManager(
                rootPath = PathManager.DIR_FILES_EXTERNAL.absolutePath
            )
        )
    }

    val mainScreenKey = screenBackStackModel.mainScreen.currentKey
    val inLauncherScreen = mainScreenKey == null || mainScreenKey is NormalNavKey.LauncherMain

    val isBackgroundValid = LocalBackgroundViewModel.current?.isValid == true
    val launcherBackgroundOpacity = LauncherSettings.launcherBackgroundOpacity.state.toFloat() / 100f
    val rootBg = if (isBackgroundValid) {
        backgroundColor().copy(alpha = launcherBackgroundOpacity)
    } else backgroundColor()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = rootBg,
        contentColor = onBackgroundColor()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top breadcrumb bar (Modrinth-inspired, no PC window buttons)
            AerixTopBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(AerixColors.TopBarHeight),
                mainScreenKey = mainScreenKey,
                inLauncherScreen = inLauncherScreen,
                noTasksRunning = noTasksRunning,
                isTasksExpanded = isTaskMenuExpanded,
                onScreenBack = {
                    screenBackStackModel.mainScreen.backStack.removeFirstOrNull()
                },
                toMainScreen = toMainScreen,
                openFileManager = openFileManager,
                changeExpandedState = ::changeTasksExpandedState,
            )

            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 1.dp,
                color = AerixColors.Border
            )

            // Main row: slim left icon rail + active screen content + floating TaskMenu drawer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                AerixLeftRail(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(AerixColors.RailWidth),
                    mainScreenKey = mainScreenKey,
                    hasActiveTasks = !noTasksRunning,
                    isTasksExpanded = isTaskMenuExpanded,
                    onHome = toMainScreen,
                    onDiscover = toDiscoverScreen,
                    onLibrary = toLibraryScreen,
                    onSkins = toSkinsScreen,
                    onMultiplayer = toMultiplayerScreen,
                    onCreate = toCreateInstanceScreen,
                    onSettings = toSettingsScreen,
                    onDownloads = ::changeTasksExpandedState,
                )

                VerticalDivider(
                    modifier = Modifier.fillMaxHeight(),
                    thickness = 1.dp,
                    color = AerixColors.Border
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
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

            // Bottom tab rail — reference shell's lower navigation bar
            AerixBottomRail(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(AerixColors.BottomRailHeight),
                mainScreenKey = mainScreenKey,
                onHome = toMainScreen,
                onDiscover = toDiscoverScreen,
                onLibrary = toLibraryScreen,
                onSkins = toSkinsScreen,
                onMultiplayer = toMultiplayerScreen,
                onSettings = toSettingsScreen,
            )
        }
    }
}

/**
 * Bottom tab rail matching the reference shell: a full-width dark glass bar with
 * the primary navigation icons, sitting beneath the active screen content.
 */
@Composable
private fun AerixBottomRail(
    mainScreenKey: TitledNavKey?,
    onHome: () -> Unit,
    onDiscover: () -> Unit,
    onLibrary: () -> Unit,
    onSkins: () -> Unit,
    onMultiplayer: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val inHome = mainScreenKey == null || mainScreenKey is NormalNavKey.LauncherMain
    val inDiscover = mainScreenKey is NestedNavKey.Download || mainScreenKey is NestedNavKey.AddonInfo
    val inLibrary = mainScreenKey is NormalNavKey.VersionsManager || mainScreenKey is NestedNavKey.VersionSettings
    val inSkins = mainScreenKey is NestedNavKey.AccountManager
    val inMP = mainScreenKey is NormalNavKey.Multiplayer
    val inSettings = mainScreenKey is NestedNavKey.Settings

    Surface(
        modifier = modifier,
        color = AerixColors.Rail,
        contentColor = AerixColors.TextSecondary
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            RailIconButton(
                painter = painterResource(R.drawable.ic_home_filled),
                label = "Home",
                selected = inHome,
                useFilledCircle = inHome,
                onClick = onHome
            )
            RailIconButton(
                painter = painterResource(R.drawable.ic_search),
                label = "Discover",
                selected = inDiscover,
                onClick = onDiscover
            )
            RailIconButton(
                painter = painterResource(R.drawable.ic_dashboard_outlined),
                label = "Library",
                selected = inLibrary,
                onClick = onLibrary
            )
            RailIconButton(
                painter = painterResource(R.drawable.ic_person_outlined),
                label = "Skins",
                selected = inSkins,
                onClick = onSkins
            )
            RailIconButton(
                painter = painterResource(R.drawable.ic_group_filled),
                label = "Multiplayer",
                selected = inMP,
                onClick = onMultiplayer
            )
            RailIconButton(
                painter = painterResource(R.drawable.ic_settings_filled),
                label = "Settings",
                selected = inSettings,
                onClick = onSettings
            )
        }
    }
}

@Composable
private fun <E : TitledNavKey> AerixTopBar(
    mainScreenKey: E?,
    inLauncherScreen: Boolean,
    noTasksRunning: Boolean,
    isTasksExpanded: Boolean,
    modifier: Modifier = Modifier,
    onScreenBack: () -> Unit,
    toMainScreen: () -> Unit,
    openFileManager: () -> Unit,
    changeExpandedState: () -> Unit,
) {
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    val versions by VersionsManager.versions.collectAsStateWithLifecycle()

    Surface(
        modifier = modifier,
        color = AerixColors.Surface,
        contentColor = AerixColors.TextPrimary
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Brand mark: A+ logo + "Aerix Launcher plus"
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = toMainScreen)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.aerix_logo_badge),
                    contentDescription = "Aerix Launcher plus",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(7.dp))
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                color = AerixColors.TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        ) { append("Aerix Launcher ") }
                        withStyle(
                            SpanStyle(
                                color = AerixColors.Emerald,
                                fontWeight = FontWeight.Bold
                            )
                        ) { append("plus") }
                    },
                    fontSize = 15.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Spacer(Modifier.width(10.dp))

            // Back / forward style nav arrows
            IconButton(
                onClick = {
                    if (!inLauncherScreen) {
                        backDispatcher?.onBackPressed() ?: onScreenBack()
                    }
                },
                enabled = !inLauncherScreen,
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_keyboard_arrow_left),
                    contentDescription = stringResource(R.string.generic_back),
                    tint = if (!inLauncherScreen) AerixColors.TextPrimary else AerixColors.TextTertiary,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = {
                    if (!inLauncherScreen) toMainScreen()
                },
                enabled = !inLauncherScreen,
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_keyboard_arrow_right),
                    contentDescription = stringResource(R.string.generic_main_menu),
                    tint = if (!inLauncherScreen) AerixColors.TextSecondary else AerixColors.TextTertiary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.width(8.dp))

            // Breadcrumb title
            val parentRes = mainScreenKey?.title
            val childRes = (mainScreenKey as? BackStackNavKey<*>)?.currentKey?.title
            Crossfade(
                modifier = Modifier.weight(1f),
                targetState = parentRes to childRes,
                label = "TopBreadcrumb"
            ) { (parent, child) ->
                if (parent == null) {
                    Text(
                        text = "Home",
                        color = AerixColors.TextPrimary,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    val titleText = if (child != null) {
                        androidText(parent, androidText("  /  "), child)
                    } else parent
                    AndroidStringText(
                        text = titleText,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = AerixColors.TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        ),
                        softWrap = false,
                        maxLines = 1
                    )
                }
            }

            // Right actions: active task pill + file manager + instance status pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnimatedVisibility(
                    visible = !(isTasksExpanded || noTasksRunning),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(AerixColors.EmeraldContainer)
                            .clickable(onClick = changeExpandedState)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .width(120.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LinearProgressIndicator(
                            modifier = Modifier.weight(1f),
                            color = AerixColors.Emerald,
                            trackColor = AerixColors.Card
                        )
                        Icon(
                            modifier = Modifier.size(16.dp),
                            painter = painterResource(R.drawable.ic_download_2_filled),
                            contentDescription = stringResource(R.string.main_task_menu),
                            tint = AerixColors.Emerald
                        )
                    }
                }

                IconButton(
                    onClick = openFileManager,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_folder_outlined),
                        contentDescription = null,
                        tint = AerixColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = AerixColors.Card,
                    border = BorderStroke(1.dp, AerixColors.Border)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (!noTasksRunning) AerixColors.Emerald
                                    else if (versions.isNotEmpty()) AerixColors.Emerald
                                    else AerixColors.TextTertiary
                                )
                        )
                        Text(
                            text = when {
                                !noTasksRunning -> "Tasks running"
                                versions.isEmpty() -> "No instances"
                                versions.size == 1 -> "1 instance ready"
                                else -> "${versions.size} instances"
                            },
                            color = AerixColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AerixLeftRail(
    mainScreenKey: TitledNavKey?,
    hasActiveTasks: Boolean,
    isTasksExpanded: Boolean,
    onHome: () -> Unit,
    onDiscover: () -> Unit,
    onLibrary: () -> Unit,
    onSkins: () -> Unit,
    onMultiplayer: () -> Unit,
    onCreate: () -> Unit,
    onSettings: () -> Unit,
    onDownloads: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val inHome = mainScreenKey == null || mainScreenKey is NormalNavKey.LauncherMain
    val inDiscover = mainScreenKey is NestedNavKey.Download || mainScreenKey is NestedNavKey.AddonInfo
    val inLibrary = mainScreenKey is NormalNavKey.VersionsManager || mainScreenKey is NestedNavKey.VersionSettings
    val inSkins = mainScreenKey is NestedNavKey.AccountManager
    val inMP = mainScreenKey is NormalNavKey.Multiplayer
    val inSettings = mainScreenKey is NestedNavKey.Settings

    Surface(
        modifier = modifier,
        color = AerixColors.Rail,
        contentColor = AerixColors.TextSecondary
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            RailIconButton(
                painter = painterResource(R.drawable.ic_home_filled),
                label = "Home",
                selected = inHome,
                useFilledCircle = inHome,
                onClick = onHome
            )
            RailIconButton(
                painter = painterResource(R.drawable.ic_search),
                label = "Discover",
                selected = inDiscover,
                onClick = onDiscover
            )
            RailIconButton(
                painter = painterResource(R.drawable.ic_dashboard_outlined),
                label = "Library",
                selected = inLibrary,
                onClick = onLibrary
            )
            RailIconButton(
                painter = painterResource(R.drawable.ic_person_outlined),
                label = "Skins",
                selected = inSkins,
                onClick = onSkins
            )
            RailIconButton(
                painter = painterResource(R.drawable.ic_group_filled),
                label = "MP",
                selected = inMP,
                onClick = onMultiplayer
            )

            Spacer(Modifier.height(2.dp))

            // "+" Create instance quick action
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AerixColors.Card)
                    .clickable(onClick = onCreate),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = "New instance",
                    tint = AerixColors.TextPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.weight(1f))

            RailIconButton(
                painter = painterResource(R.drawable.ic_settings_filled),
                label = "Settings",
                selected = inSettings,
                onClick = onSettings
            )
            Box(contentAlignment = Alignment.TopEnd) {
                RailIconButton(
                    painter = painterResource(
                        if (hasActiveTasks || isTasksExpanded) R.drawable.ic_download_2_filled
                        else R.drawable.ic_download_2_outlined
                    ),
                    label = "Queue",
                    selected = isTasksExpanded,
                    onClick = onDownloads
                )
                if (hasActiveTasks) {
                    Box(
                        modifier = Modifier
                            .padding(top = 6.dp, end = 8.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(AerixColors.Emerald)
                    )
                }
            }
        }
    }
}

@Composable
private fun RailIconButton(
    painter: Painter,
    label: String,
    selected: Boolean,
    useFilledCircle: Boolean = false,
    onClick: () -> Unit,
) {
    val bgColor by animateColorAsState(
        targetValue = when {
            selected && useFilledCircle -> AerixColors.Emerald
            selected -> AerixColors.EmeraldContainer
            else -> Color.Transparent
        },
        animationSpec = tween(220),
        label = "RailBg"
    )
    val iconTint by animateColorAsState(
        targetValue = when {
            selected && useFilledCircle -> AerixColors.OnEmerald
            selected -> AerixColors.Emerald
            else -> AerixColors.TextSecondary
        },
        animationSpec = tween(220),
        label = "RailTint"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(if (useFilledCircle) CircleShape else RoundedCornerShape(12.dp))
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painter,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(21.dp)
            )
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
        BackgroundCard(
            modifier = Modifier
                .fillMaxSize()
                .padding(all = 4.dp),
            influencedByBackground = false,
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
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
