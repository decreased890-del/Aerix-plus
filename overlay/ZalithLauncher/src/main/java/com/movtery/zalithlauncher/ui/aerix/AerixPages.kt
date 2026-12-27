/*
 * Zalith Launcher 2 — Aerix Launcher plus (liquid glass shell)
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.ui.aerix

import android.os.Environment
import android.os.StatFs
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.multiplayer.AllServers
import com.movtery.zalithlauncher.game.version.multiplayer.ServerData
import com.movtery.zalithlauncher.ui.screens.content.elements.PlayerFace
import java.io.File

@Composable
fun AerixScreen(
    route: AerixRoute,
    versions: List<Version>,
    currentVersion: Version?,
    actions: AerixActions,
    onNavigate: (AerixRoute) -> Unit,
    onBack: () -> Unit
) {
    when (route) {
        AerixRoute.DISCOVER -> DiscoverPage(currentVersion, actions, onNavigate, onBack)
        AerixRoute.LIBRARY -> LibraryPage(versions, currentVersion, actions, onNavigate, onBack)
        AerixRoute.ACCOUNTS -> AccountsPage(currentVersion, actions, onNavigate, onBack)
        AerixRoute.SETTINGS -> SettingsPage(currentVersion, actions, onNavigate, onBack)
        AerixRoute.INSTANCE -> InstancePage(currentVersion, actions, onNavigate, onBack)
        AerixRoute.MODS -> ModsPage(currentVersion, actions, onNavigate, onBack)
        AerixRoute.PACKS -> PacksPage(currentVersion, actions, onNavigate, onBack)
        AerixRoute.WORLDS -> WorldsPage(currentVersion, actions, onNavigate, onBack)
        AerixRoute.SCREENSHOTS -> ScreenshotsPage(currentVersion, actions, onNavigate, onBack)
        AerixRoute.SERVERS -> ServersPage(currentVersion, actions, onNavigate, onBack)
        AerixRoute.STORAGE -> StoragePage(currentVersion, actions, onNavigate, onBack)
        AerixRoute.LOGS -> LogsPage(currentVersion, actions, onNavigate, onBack)
        AerixRoute.BACKGROUNDS -> BackgroundsPage(currentVersion, actions, onNavigate, onBack)
        AerixRoute.WALLPAPERS -> WallpaperGalleryPage(currentVersion, actions, onNavigate, onBack)
        AerixRoute.EDIT -> EditDashboardPage(currentVersion, actions, onNavigate, onBack)
        AerixRoute.HOME -> LibraryPage(versions, currentVersion, actions, onNavigate, onBack)
    }
}

@Composable
private fun PageFrame(
    title: String,
    route: AerixRoute,
    version: Version?,
    actions: AerixActions,
    onNavigate: (AerixRoute) -> Unit,
    onBack: () -> Unit,
    trailing: @Composable RowScope.() -> Unit = {},
    content: @Composable BoxScope.() -> Unit
) {
    AerixFrame(
        version = version,
        title = title,
        onBack = onBack,
        selected = route,
        onSelectTab = onNavigate,
        playLabel = "Play",
        onPlay = {
            val target = version
            if (target != null) {
                actions.launch(target)
            } else {
                actions.notify("Choose an instance first")
            }
        },
        topTrailing = trailing,
        content = content
    )
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        color = LocalAerixPalette.current.textMuted,
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.sp
    )
}

/* ------------------------------- Discover -------------------------------- */

@Composable
private fun DiscoverPage(
    version: Version?,
    actions: AerixActions,
    onNavigate: (AerixRoute) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalAerixPalette.current

    PageFrame(
        title = "Discover",
        route = AerixRoute.DISCOVER,
        version = version,
        actions = actions,
        onNavigate = onNavigate,
        onBack = onBack,
        trailing = {
            GlassCapsule(
                text = "Favourites",
                iconRes = R.drawable.aerix_ic_spark,
                onClick = { actions.openDownloadPage(AerixDownloadPage.FAVORITES) }
            )
        }
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 6.dp)
        ) {
            item { SectionLabel("Browse content") }
            items(AerixDownloadPage.entries) { page ->
                GlassRow(
                    title = page.label,
                    caption = page.caption,
                    leading = { RowIcon(downloadIcon(page), palette.primary) },
                    trailing = { Chevron(color = palette.textMuted) },
                    onClick = { actions.openDownloadPage(page) }
                )
            }
            item { SectionLabel("Your launcher") }
            item {
                GlassRow(
                    title = "Instance library",
                    caption = "Manage everything you own",
                    leading = { RowIcon(R.drawable.aerix_ic_grid, palette.primary) },
                    trailing = { Chevron(color = palette.textMuted) },
                    onClick = { onNavigate(AerixRoute.LIBRARY) }
                )
            }
            item {
                GlassRow(
                    title = "Accounts & skins",
                    caption = "Switch account, change skins",
                    leading = { RowIcon(R.drawable.aerix_ic_shirt, palette.primary) },
                    trailing = { Chevron(color = palette.textMuted) },
                    onClick = { onNavigate(AerixRoute.ACCOUNTS) }
                )
            }
        }
    }
}

private fun downloadIcon(page: AerixDownloadPage): Int = when (page) {
    AerixDownloadPage.GAME -> R.drawable.aerix_ic_monitor
    AerixDownloadPage.MODPACK -> R.drawable.aerix_ic_store
    AerixDownloadPage.MOD -> R.drawable.aerix_ic_block
    AerixDownloadPage.RESOURCE_PACK -> R.drawable.aerix_ic_layers
    AerixDownloadPage.SAVES -> R.drawable.aerix_ic_home
    AerixDownloadPage.SHADERS -> R.drawable.aerix_ic_spark
    AerixDownloadPage.FAVORITES -> R.drawable.aerix_ic_memory
}

/* -------------------------------- Library -------------------------------- */

@Composable
private fun LibraryPage(
    versions: List<Version>,
    current: Version?,
    actions: AerixActions,
    onNavigate: (AerixRoute) -> Unit,
    onBack: () -> Unit
) {
    PageFrame(
        title = "Library · ${versions.size}",
        route = AerixRoute.LIBRARY,
        version = current,
        actions = actions,
        onNavigate = onNavigate,
        onBack = onBack,
        trailing = {
            GlassCapsule(
                text = "New",
                iconRes = R.drawable.aerix_ic_store,
                onClick = { actions.openVersionsUpstream() }
            )
        }
    ) {
        if (versions.isEmpty()) {
            EmptyGlassPanel(
                title = "No instances yet",
                caption = "Create an instance or import a modpack to begin.",
                modifier = Modifier.align(Alignment.Center),
                action = {
                    GlassCapsule(
                        text = "Create instance",
                        primary = true,
                        onClick = { actions.openVersionsUpstream() }
                    )
                }
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(205.dp),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                items(versions) { version ->
                    InstanceTile(
                        version = version,
                        selected = current != null &&
                            version.getVersionName() == current.getVersionName(),
                        onSelect = {
                            actions.select(version)
                            onNavigate(AerixRoute.INSTANCE)
                        },
                        onPlay = { actions.launch(version) }
                    )
                }
            }
        }
    }
}

@Composable
private fun InstanceTile(
    version: Version,
    selected: Boolean,
    onSelect: () -> Unit,
    onPlay: () -> Unit
) {
    val palette = LocalAerixPalette.current
    GlassPanel(
        modifier = Modifier
            .fillMaxWidth()
            .height(112.dp)
            .aerixClickable(onClick = onSelect),
        shape = RoundedCornerShape(22.dp),
        strong = selected
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VersionLogo(version = version, size = 36.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = version.getVersionName(),
                        color = palette.text,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = AerixData.loadedText(version),
                        color = palette.textMuted,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (selected) {
                    Text(
                        text = "Selected",
                        color = palette.primary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(palette.primary, palette.primaryAlt))
                        )
                        .aerixClickable(onClick = onPlay),
                    contentAlignment = Alignment.Center
                ) {
                    PlayGlyph(size = 12.dp, color = palette.onPrimary)
                }
            }
        }
    }
}

/* ------------------------------- Accounts -------------------------------- */

@Composable
private fun AccountsPage(
    version: Version?,
    actions: AerixActions,
    onNavigate: (AerixRoute) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalAerixPalette.current
    val accountsState by AccountsManager.accountsFlow.collectAsStateWithLifecycle()
    val currentState by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val accounts = accountsState
    val currentAccount = currentState

    PageFrame(
        title = "Accounts & skins",
        route = AerixRoute.ACCOUNTS,
        version = version,
        actions = actions,
        onNavigate = onNavigate,
        onBack = onBack,
        trailing = {
            GlassCapsule(
                text = "Add account",
                iconRes = R.drawable.ic_person_outlined,
                onClick = { actions.openAccountsUpstream() }
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlassPanel(modifier = Modifier.width(250.dp).fillMaxHeight(), strong = true) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (currentAccount != null) {
                        PlayerFace(
                            account = currentAccount,
                            avatarSize = 88.dp,
                            modifier = Modifier.size(88.dp)
                        )
                    } else {
                        Icon(
                            painter = painterResource(R.drawable.ic_person_outlined),
                            contentDescription = null,
                            tint = palette.textMuted,
                            modifier = Modifier.size(56.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = if (currentAccount != null) "Signed in" else "No account linked",
                        color = palette.text,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(14.dp))
                    GlassCapsule(
                        text = "Manage accounts",
                        onClick = { actions.openAccountsUpstream() }
                    )
                }
            }

            GlassPanel(modifier = Modifier.weight(1f).fillMaxHeight()) {
                if (accounts.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "No saved accounts",
                            color = palette.textMuted,
                            fontSize = 12.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(accounts) { account ->
                            GlassRow(
                                title = "Saved account",
                                caption = "Tap to manage skins and profile",
                                leading = {
                                    PlayerFace(
                                        account = account,
                                        avatarSize = 32.dp,
                                        modifier = Modifier.size(32.dp)
                                    )
                                },
                                trailing = { Chevron(color = palette.textMuted) },
                                onClick = { actions.openAccountsUpstream() }
                            )
                        }
                    }
                }
            }
        }
    }
}

/* -------------------------------- Settings ------------------------------- */

@Composable
private fun SettingsPage(
    version: Version?,
    actions: AerixActions,
    onNavigate: (AerixRoute) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalAerixPalette.current
    var soundOn by remember { mutableStateOf(AerixSession.soundEnabled) }
    var animOn by remember { mutableStateOf(AerixSession.animationsEnabled) }
    var blur by remember { mutableStateOf(AerixSession.blurStrength) }

    PageFrame(
        title = "Settings",
        route = AerixRoute.SETTINGS,
        version = version,
        actions = actions,
        onNavigate = onNavigate,
        onBack = onBack
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlassPanel(modifier = Modifier.weight(1f).fillMaxHeight(), strong = true) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Appearance",
                        color = palette.text,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    SectionLabel("Theme colour")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AerixPalettes.all.forEach { entry ->
                            val active = entry.id == AerixSession.paletteId
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(listOf(entry.primary, entry.primaryAlt))
                                    )
                                    .aerixClickable { AerixSession.setPalette(entry.id) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (active) {
                                    Box(
                                        modifier = Modifier
                                            .size(11.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                    )
                                }
                            }
                        }
                    }
                    SectionLabel("Glass blur")
                    Slider(
                        value = blur,
                        onValueChange = {
                            blur = it
                            AerixSession.setBlur(it)
                        },
                        valueRange = 0f..1f
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().aerixClickable {
                            animOn = !animOn
                            AerixSession.setAnimations(animOn)
                        },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Animations",
                            color = palette.text,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = animOn,
                            onCheckedChange = {
                                animOn = it
                                AerixSession.setAnimations(it)
                            }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().aerixClickable {
                            soundOn = !soundOn
                            AerixSession.setSound(soundOn)
                        },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Sounds",
                            color = palette.text,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = soundOn,
                            onCheckedChange = {
                                soundOn = it
                                AerixSession.setSound(it)
                            }
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "This instance",
                        color = palette.textMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            GlassPanel(modifier = Modifier.weight(1f).fillMaxHeight()) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SectionLabel("Launcher")
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(AerixSettingsPage.entries) { page ->
                            GlassRow(
                                title = page.label,
                                caption = page.caption,
                                leading = { RowIcon(settingsIcon(page), palette.primary) },
                                trailing = { Chevron(color = palette.textMuted) },
                                onClick = { actions.openSettingsPage(page) }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun settingsIcon(page: AerixSettingsPage): Int = when (page) {
    AerixSettingsPage.RENDERER -> R.drawable.aerix_ic_monitor
    AerixSettingsPage.GAME -> R.drawable.aerix_ic_memory
    AerixSettingsPage.CONTROL -> R.drawable.aerix_ic_grid
    AerixSettingsPage.GAMEPAD -> R.drawable.aerix_ic_shirt
    AerixSettingsPage.LAUNCHER -> R.drawable.aerix_ic_tune
    AerixSettingsPage.JAVA -> R.drawable.aerix_ic_store
    AerixSettingsPage.CONTROL_MANAGER -> R.drawable.aerix_ic_layers
    AerixSettingsPage.ABOUT -> R.drawable.aerix_ic_spark
}

/* ---------------------------- Instance options --------------------------- */

@Composable
private fun InstancePage(
    version: Version?,
    actions: AerixActions,
    onNavigate: (AerixRoute) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalAerixPalette.current
    val target = version

    PageFrame(
        title = target?.getVersionName() ?: "Instance",
        route = AerixRoute.INSTANCE,
        version = target,
        actions = actions,
        onNavigate = onNavigate,
        onBack = onBack
    ) {
        if (target == null) {
            EmptyGlassPanel(
                title = "No instance selected",
                caption = "Pick an instance from the library to open its options.",
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassPanel(modifier = Modifier.width(290.dp).fillMaxHeight(), strong = true) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VersionLogo(version = target, size = 54.dp)
                        Text(
                            text = target.getVersionName(),
                            color = palette.text,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = AerixData.loadedText(target),
                            color = palette.textMuted,
                            fontSize = 11.sp
                        )
                        Spacer(Modifier.weight(1f))
                        GlassCapsule(
                            text = "Instance settings",
                            modifier = Modifier.fillMaxWidth(),
                            primary = true,
                            onClick = { actions.openVersionPage(target, AerixVersionPage.CONFIG) }
                        )
                        GlassCapsule(
                            text = "Export as modpack",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { actions.openVersionPage(target, AerixVersionPage.EXPORT) }
                        )
                        GlassCapsule(
                            text = "Open folder",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                val dir = AerixData.gameDir(target)
                                if (dir != null) actions.openFolder(dir) else actions.notify("Folder missing")
                            }
                        )
                    }
                }

                GlassPanel(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        item { SectionLabel("Overview") }
                        item {
                            GlassRow(
                                title = "Overview",
                                caption = "Details, logs and quick actions",
                                leading = { RowIcon(R.drawable.aerix_ic_monitor, palette.primary) },
                                trailing = { Chevron(color = palette.textMuted) },
                                onClick = { actions.openVersionPage(target, AerixVersionPage.OVERVIEW) }
                            )
                        }
                        item {
                            GlassRow(
                                title = "Modify version",
                                caption = "Change Minecraft or loader",
                                leading = { RowIcon(R.drawable.aerix_ic_store, palette.primary) },
                                trailing = { Chevron(color = palette.textMuted) },
                                onClick = { actions.openVersionPage(target, AerixVersionPage.MODIFY) }
                            )
                        }
                        item { SectionLabel("Content") }
                        item {
                            GlassRow(
                                title = "Mods",
                                caption = "${AerixData.addons(AerixData.modsDir(target), ".jar").size} installed",
                                leading = { RowIcon(R.drawable.aerix_ic_block, palette.primary) },
                                trailing = { Chevron(color = palette.textMuted) },
                                onClick = { onNavigate(AerixRoute.MODS) }
                            )
                        }
                        item {
                            GlassRow(
                                title = "Worlds",
                                caption = "${AerixData.worlds(target).size} saved",
                                leading = { RowIcon(R.drawable.aerix_ic_home, palette.primary) },
                                trailing = { Chevron(color = palette.textMuted) },
                                onClick = { onNavigate(AerixRoute.WORLDS) }
                            )
                        }
                        item {
                            GlassRow(
                                title = "Resource packs",
                                caption = "${AerixData.addons(AerixData.resourcePacksDir(target), ".zip").size} installed",
                                leading = { RowIcon(R.drawable.aerix_ic_layers, palette.primary) },
                                trailing = { Chevron(color = palette.textMuted) },
                                onClick = { onNavigate(AerixRoute.PACKS) }
                            )
                        }
                        item {
                            GlassRow(
                                title = "Shaders",
                                caption = "Shader packs and presets",
                                leading = { RowIcon(R.drawable.aerix_ic_spark, palette.primary) },
                                trailing = { Chevron(color = palette.textMuted) },
                                onClick = { actions.openVersionPage(target, AerixVersionPage.SHADERS) }
                            )
                        }
                        item {
                            GlassRow(
                                title = "Screenshots",
                                caption = "${AerixData.screenshots(target).size} captured",
                                leading = { RowIcon(R.drawable.aerix_ic_grid, palette.primary) },
                                trailing = { Chevron(color = palette.textMuted) },
                                onClick = { onNavigate(AerixRoute.SCREENSHOTS) }
                            )
                        }
                        item { SectionLabel("Tools") }
                        item {
                            GlassRow(
                                title = "Servers",
                                caption = "Saved multiplayer entries",
                                leading = { RowIcon(R.drawable.aerix_ic_grid, palette.primary) },
                                trailing = { Chevron(color = palette.textMuted) },
                                onClick = { onNavigate(AerixRoute.SERVERS) }
                            )
                        }
                        item {
                            GlassRow(
                                title = "Storage",
                                caption = "Disk usage of this instance",
                                leading = { RowIcon(R.drawable.aerix_ic_memory, palette.primary) },
                                trailing = { Chevron(color = palette.textMuted) },
                                onClick = { onNavigate(AerixRoute.STORAGE) }
                            )
                        }
                        item {
                            GlassRow(
                                title = "Logs",
                                caption = "Read the latest log here",
                                leading = { RowIcon(R.drawable.aerix_ic_store, palette.primary) },
                                trailing = { Chevron(color = palette.textMuted) },
                                onClick = { onNavigate(AerixRoute.LOGS) }
                            )
                        }
                        item {
                            GlassRow(
                                title = "Full log viewer",
                                caption = "Search and share the raw log",
                                leading = { RowIcon(R.drawable.aerix_ic_store, palette.primary) },
                                trailing = { Chevron(color = palette.textMuted) },
                                onClick = { actions.openLogView() }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RowIcon(iconRes: Int, tint: Color) {
    Icon(
        painter = painterResource(iconRes),
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(20.dp)
    )
}

/* ---------------------------------- Mods --------------------------------- */

@Composable
private fun ModsPage(
    version: Version?,
    actions: AerixActions,
    onNavigate: (AerixRoute) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalAerixPalette.current
    val dir = AerixData.modsDir(version)
    var mods by remember(version) { mutableStateOf(loadMods(dir)) }

    PageFrame(
        title = "Mods · ${mods.size}",
        route = AerixRoute.MODS,
        version = version,
        actions = actions,
        onNavigate = onNavigate,
        onBack = onBack,
        trailing = {
            GlassCapsule(
                text = "Folder",
                iconRes = R.drawable.aerix_ic_store,
                onClick = { if (dir != null) actions.openFolder(dir) }
            )
        }
    ) {
        if (mods.isEmpty()) {
            EmptyGlassPanel(
                title = "No mods installed",
                caption = "Drop .jar files into the mods folder, or install from Discover.",
                modifier = Modifier.align(Alignment.Center),
                action = {
                    GlassCapsule(
                        text = "Open mods folder",
                        primary = true,
                        onClick = { if (dir != null) actions.openFolder(dir) }
                    )
                }
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(mods) { file ->
                    val enabled = !file.name.endsWith(".disabled", ignoreCase = true)
                    GlassRow(
                        title = AerixData.addonName(file),
                        caption = AerixData.formatSize(file.length()) +
                            if (enabled) "" else " · disabled",
                        leading = { RowIcon(R.drawable.aerix_ic_block, palette.primary) },
                        trailing = {
                            Switch(
                                checked = enabled,
                                onCheckedChange = {
                                    toggleMod(file)
                                    mods = loadMods(dir)
                                }
                            )
                        },
                        onClick = {
                            toggleMod(file)
                            mods = loadMods(dir)
                        }
                    )
                }
            }
        }
    }
}

private fun loadMods(dir: File?): List<File> {
    val jars = AerixData.addons(dir, ".jar")
    val disabled = AerixData.addons(dir, ".jar.disabled")
    return (jars + disabled).sortedBy { it.name.lowercase() }
}

private fun toggleMod(file: File) {
    runCatching {
        val parent = file.parentFile ?: return
        if (file.name.endsWith(".disabled", ignoreCase = true)) {
            file.renameTo(File(parent, file.name.removeSuffix(".disabled")))
        } else {
            file.renameTo(File(parent, file.name + ".disabled"))
        }
    }
}

/* ----------------------------- Resource packs ---------------------------- */

@Composable
private fun PacksPage(
    version: Version?,
    actions: AerixActions,
    onNavigate: (AerixRoute) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalAerixPalette.current
    val dir = AerixData.resourcePacksDir(version)
    val packs = remember(version) { AerixData.addons(dir, ".zip") }

    PageFrame(
        title = "Resource packs · ${packs.size}",
        route = AerixRoute.PACKS,
        version = version,
        actions = actions,
        onNavigate = onNavigate,
        onBack = onBack,
        trailing = {
            GlassCapsule(
                text = "Folder",
                onClick = { if (dir != null) actions.openFolder(dir) }
            )
        }
    ) {
        if (packs.isEmpty()) {
            EmptyGlassPanel(
                title = "No resource packs",
                caption = "Add .zip packs to the resourcepacks folder.",
                modifier = Modifier.align(Alignment.Center),
                action = {
                    GlassCapsule(
                        text = "Open folder",
                        primary = true,
                        onClick = { if (dir != null) actions.openFolder(dir) }
                    )
                }
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(170.dp),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                items(packs) { file ->
                    GlassPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(104.dp)
                            .aerixClickable {
                                if (dir != null) actions.openFolder(dir)
                            },
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            RowIcon(R.drawable.aerix_ic_layers, palette.primary)
                            Column {
                                Text(
                                    text = AerixData.addonName(file),
                                    color = palette.text,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = AerixData.formatSize(file.length()),
                                    color = palette.textMuted,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/* --------------------------------- Worlds -------------------------------- */

@Composable
private fun WorldsPage(
    version: Version?,
    actions: AerixActions,
    onNavigate: (AerixRoute) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalAerixPalette.current
    val worlds = remember(version) { AerixData.worlds(version) }
    val dir = AerixData.savesDir(version)

    PageFrame(
        title = "Worlds · ${worlds.size}",
        route = AerixRoute.WORLDS,
        version = version,
        actions = actions,
        onNavigate = onNavigate,
        onBack = onBack,
        trailing = {
            GlassCapsule(
                text = "Folder",
                onClick = { if (dir != null) actions.openFolder(dir) }
            )
        }
    ) {
        if (worlds.isEmpty()) {
            EmptyGlassPanel(
                title = "No worlds yet",
                caption = "Worlds appear here once the game saves them.",
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(worlds) { world ->
                    GlassRow(
                        title = world.name,
                        caption = "Last played ${AerixData.formatDate(world.lastModified())}",
                        leading = { RowIcon(R.drawable.aerix_ic_monitor, palette.primary) },
                        trailing = { Chevron(color = palette.textMuted) },
                        onClick = { actions.openFolder(world) }
                    )
                }
            }
        }
    }
}

/* ------------------------------ Screenshots ------------------------------ */

@Composable
private fun ScreenshotsPage(
    version: Version?,
    actions: AerixActions,
    onNavigate: (AerixRoute) -> Unit,
    onBack: () -> Unit
) {
    val shots = remember(version) { AerixData.screenshots(version, 30) }
    val dir = AerixData.screenshotsDir(version)

    PageFrame(
        title = "Screenshots · ${shots.size}",
        route = AerixRoute.SCREENSHOTS,
        version = version,
        actions = actions,
        onNavigate = onNavigate,
        onBack = onBack,
        trailing = {
            GlassCapsule(
                text = "Folder",
                onClick = { if (dir != null) actions.openFolder(dir) }
            )
        }
    ) {
        if (shots.isEmpty()) {
            EmptyGlassPanel(
                title = "No screenshots",
                caption = "Press F2 in game and they show up here.",
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(150.dp),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(shots) { file ->
                    val thumb = remember(file) { decodeSampled(file, 320) }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(96.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .aerixClickable {
                                if (dir != null) actions.openFolder(dir)
                            }
                    ) {
                        if (thumb != null) {
                            Image(
                                bitmap = thumb,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }
}

/* -------------------------------- Servers -------------------------------- */

@Composable
private fun ServersPage(
    version: Version?,
    actions: AerixActions,
    onNavigate: (AerixRoute) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalAerixPalette.current
    var servers by remember(version) { mutableStateOf<List<ServerData>>(emptyList()) }
    var loaded by remember(version) { mutableStateOf(false) }

    LaunchedEffect(version) {
        val file = AerixData.gameDir(version)?.let { File(it, "servers.dat") }
        servers = if (file != null && file.isFile) {
            val reader = AllServers()
            runCatching { reader.loadServers(file) }
            runCatching { reader.serverList.toList() }.getOrDefault(emptyList())
        } else {
            emptyList()
        }
        loaded = true
    }

    PageFrame(
        title = "Servers · ${servers.size}",
        route = AerixRoute.SERVERS,
        version = version,
        actions = actions,
        onNavigate = onNavigate,
        onBack = onBack,
        trailing = {
            GlassCapsule(
                text = "Add server",
                onClick = { actions.notify("Open the in-game multiplayer menu to add a server") }
            )
        }
    ) {
        if (servers.isEmpty()) {
            EmptyGlassPanel(
                title = if (loaded) "No servers saved" else "Reading server list…",
                caption = "Servers added in game are listed here with quick play.",
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(servers) { server ->
                    GlassRow(
                        title = server.name.ifBlank { server.originIp },
                        caption = server.originIp,
                        leading = { RowIcon(R.drawable.aerix_ic_grid, palette.primary) },
                        trailing = {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(palette.primary, palette.primaryAlt)
                                        )
                                    )
                                    .aerixClickable { actions.playServer(server.originIp) },
                                contentAlignment = Alignment.Center
                            ) {
                                PlayGlyph(size = 12.dp, color = palette.onPrimary)
                            }
                        },
                        onClick = { actions.playServer(server.originIp) }
                    )
                }
            }
        }
    }
}

/* -------------------------------- Storage -------------------------------- */

@Composable
private fun StoragePage(
    version: Version?,
    actions: AerixActions,
    onNavigate: (AerixRoute) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalAerixPalette.current
    val entries = remember(version) { AerixData.storageEntries(version).take(8) }
    val stats = remember {
        runCatching {
            val stat = StatFs(Environment.getDataDirectory().absolutePath)
            val total = stat.blockCountLong * stat.blockSizeLong
            val free = stat.availableBlocksLong * stat.blockSizeLong
            Triple(total, free, (total - free).coerceAtLeast(0L))
        }.getOrElse { Triple(0L, 0L, 0L) }
    }
    val (total, free, used) = stats
    val fraction = if (total > 0L) used.toFloat() / total.toFloat() else 0f

    PageFrame(
        title = "Storage",
        route = AerixRoute.STORAGE,
        version = version,
        actions = actions,
        onNavigate = onNavigate,
        onBack = onBack,
        trailing = {
            GlassCapsule(
                text = "Files",
                onClick = { actions.openFiles() }
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlassPanel(modifier = Modifier.width(260.dp).fillMaxHeight(), strong = true) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(18.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${(fraction * 100).toInt()}%",
                        color = palette.text,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "used",
                        color = palette.textMuted,
                        fontSize = 11.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "${AerixData.formatSize(free)} free of ${AerixData.formatSize(total)}",
                        color = palette.textMuted,
                        fontSize = 11.sp
                    )
                }
            }

            GlassPanel(modifier = Modifier.weight(1f).fillMaxHeight()) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item { SectionLabel("Instance folders") }
                    if (entries.isEmpty()) {
                        item {
                            Text(
                                text = "No instance selected",
                                color = palette.textMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                    items(entries) { file ->
                        GlassRow(
                            title = file.name,
                            caption = if (file.isDirectory) {
                                AerixData.formatSize(AerixData.dirSize(file))
                            } else {
                                AerixData.formatSize(file.length())
                            },
                            leading = { RowIcon(R.drawable.aerix_ic_memory, palette.primary) },
                            trailing = { Chevron(color = palette.textMuted) },
                            onClick = { actions.openFolder(file) }
                        )
                    }
                }
            }
        }
    }
}

/* ---------------------------------- Logs --------------------------------- */

@Composable
private fun LogsPage(
    version: Version?,
    actions: AerixActions,
    onNavigate: (AerixRoute) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalAerixPalette.current
    val logFile = remember(version) { AerixData.latestLog(version) }
    val text = remember(logFile) {
        runCatching { logFile?.let { AerixData.tail(it, 400) } }.getOrNull().orEmpty()
    }

    PageFrame(
        title = "latest.log",
        route = AerixRoute.LOGS,
        version = version,
        actions = actions,
        onNavigate = onNavigate,
        onBack = onBack,
        trailing = {
            GlassCapsule(
                text = "Files",
                onClick = { actions.openFiles() }
            )
        }
    ) {
        GlassPanel(modifier = Modifier.fillMaxSize(), shape = RoundedCornerShape(20.dp)) {
            if (text.isBlank()) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No log file yet",
                        color = palette.text,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Start the game once and the log will appear here.",
                        color = palette.textMuted,
                        fontSize = 11.sp
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp)
                ) {
                    Text(
                        text = text,
                        color = palette.text.copy(alpha = 0.85f),
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 13.sp
                    )
                }
            }
        }
    }
}
