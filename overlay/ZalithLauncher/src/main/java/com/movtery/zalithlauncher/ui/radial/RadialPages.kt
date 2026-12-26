/*
 * Zalith Launcher 2 — Aerix Launcher plus (radial light shell)
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.ui.radial

import android.os.Environment
import android.os.StatFs
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import kotlin.math.cos
import kotlin.math.sin

/* ------------------------------------------------------------------------- */
/* Shared pieces                                                             */
/* ------------------------------------------------------------------------- */

@Composable
private fun RadialSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    Switch(
        checked = checked,
        onCheckedChange = onChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = RadialPalette.Emerald,
            checkedBorderColor = Color.Transparent,
            uncheckedThumbColor = Color.White,
            uncheckedTrackColor = RadialPalette.SlateSoft,
            uncheckedBorderColor = RadialPalette.PanelBorder
        )
    )
}

/** Circular bubble with a caption underneath — the core content unit of every page. */
@Composable
private fun Bubble(
    title: String,
    subtitle: String?,
    size: androidx.compose.ui.unit.Dp,
    container: Color = RadialPalette.Panel,
    iconRes: Int? = null,
    iconTint: Color = RadialPalette.Emerald,
    badgeIconRes: Int? = null,
    onClick: () -> Unit,
    art: (@Composable () -> Unit)? = null
) {
    val sc = LocalRadialScale.current
    Column(
        modifier = Modifier.width(size + sc.d(28)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RadialCircle(
            size = size,
            container = container,
            border = RadialPalette.PanelBorder,
            onClick = onClick
        ) {
            when {
                art != null -> Box(
                    modifier = Modifier
                        .size(size - sc.d(8))
                        .clip(CircleShape)
                ) { art() }

                iconRes != null -> Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(size * 0.42f)
                )
            }
            if (badgeIconRes != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = sc.d(4), bottom = sc.d(4))
                        .size(sc.d(22))
                        .clip(CircleShape)
                        .background(RadialPalette.Panel)
                        .border(1.dp, RadialPalette.PanelBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(badgeIconRes),
                        contentDescription = null,
                        tint = RadialPalette.Emerald,
                        modifier = Modifier.size(sc.d(12))
                    )
                }
            }
        }
        Text(
            modifier = Modifier.padding(top = sc.d(7)),
            text = title,
            color = RadialPalette.TextPrimary,
            fontSize = sc.d(10.5).value.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                color = RadialPalette.TextTertiary,
                fontSize = sc.d(8).value.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BubbleRow(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    val sc = LocalRadialScale.current
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(sc.d(6)),
        verticalAlignment = Alignment.Top,
        content = content
    )
}

@Composable
private fun PageFooter(
    text: String,
    modifier: Modifier = Modifier,
    leading: @Composable RowScope.() -> Unit = {},
    trailing: @Composable RowScope.() -> Unit = {}
) {
    val sc = LocalRadialScale.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(sc.d(8))
    ) {
        RadialChip(text = text, iconRes = R.drawable.ic_check, selected = false)
        Spacer(Modifier.weight(1f))
        leading()
        trailing()
    }
}

/* ------------------------------------------------------------------------- */
/* Dispatcher                                                                */
/* ------------------------------------------------------------------------- */

@Composable
fun RadialScreen(
    route: RadialRoute,
    versions: List<Version>,
    currentVersion: Version?,
    actions: RadialActions,
    moreVisible: Boolean,
    onMore: () -> Unit
) {
    val trailing: @Composable RowScope.() -> Unit = {
        RadialWordmark()
        RadialMoreButton(visible = moreVisible, onVisibleChange = { onMore() })
    }
    when (route) {
        RadialRoute.SPLASH, RadialRoute.HOME -> Unit
        RadialRoute.MODS -> ModsPage(currentVersion, actions, trailing)
        RadialRoute.PACKS -> PacksPage(currentVersion, actions, trailing)
        RadialRoute.WORLDS -> WorldsPage(currentVersion, actions, trailing)
        RadialRoute.SCREENSHOTS -> ScreenshotsPage(currentVersion, actions, trailing)
        RadialRoute.DISCOVER -> DiscoverPage(actions, trailing)
        RadialRoute.WARDROBE -> WardrobePage(actions, trailing)
        RadialRoute.MULTIPLAYER -> MultiplayerPage(currentVersion, actions, trailing)
        RadialRoute.SETTINGS -> SettingsPage(actions, trailing)
        RadialRoute.STORAGE -> StoragePage(currentVersion, actions, trailing)
        RadialRoute.INSTANCE -> InstancePage(currentVersion, actions, trailing)
        RadialRoute.LOGS -> LogsPage(currentVersion, actions, trailing)
    }
}

/* ------------------------------------------------------------------------- */
/* Mods                                                                      */
/* ------------------------------------------------------------------------- */

@Composable
private fun ModsPage(
    version: Version?,
    actions: RadialActions,
    trailing: @Composable RowScope.() -> Unit
) {
    val sc = LocalRadialScale.current
    var filter by remember { mutableIntStateOf(0) }
    var refresh by remember { mutableIntStateOf(0) }

    val files = remember(version, refresh) {
        RadialData.modsDir(version)?.listFiles()
            ?.filter { it.isFile && it.name.contains(".jar", ignoreCase = true) }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }
    val enabled = files.filterNot { it.name.endsWith(".disabled", ignoreCase = true) }
    val shown = when (filter) {
        1 -> enabled
        2 -> files - enabled
        else -> files
    }.take(5)

    RadialPage(RadialRoute.MODS, actions, trailing = trailing) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(sc.d(8)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadialChip(
                text = "All",
                selected = filter == 0,
                onClick = { filter = 0 }
            )
            RadialChip(
                text = "Enabled",
                selected = filter == 1,
                onClick = { filter = 1 }
            )
            RadialChip(
                text = "Disabled",
                selected = filter == 2,
                onClick = { filter = 2 }
            )
            Spacer(Modifier.weight(1f))
            RadialIconCircle(
                iconRes = R.drawable.ic_refresh,
                size = sc.d(30),
                tint = RadialPalette.TextSecondary,
                onClick = { refresh++ }
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (shown.isEmpty()) {
                RadialEmpty(
                    text = "No mods here yet — drop .jar files into this instance",
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                BubbleRow(
                    modifier = Modifier.fillMaxWidth().padding(top = sc.d(6)),
                    content = {
                        shown.forEach { file ->
                            Bubble(
                                title = RadialData.addonName(file),
                                subtitle = RadialData.formatSize(file.length()),
                                size = sc.d(104),
                                art = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(RadialPalette.EmeraldSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_extension_outlined),
                                            contentDescription = null,
                                            tint = RadialPalette.Emerald,
                                            modifier = Modifier.size(sc.d(38))
                                        )
                                    }
                                },
                                badgeIconRes = if (file.name.endsWith(".disabled", true)) {
                                    R.drawable.ic_pause_filled
                                } else {
                                    R.drawable.ic_check
                                },
                                onClick = { actions.openFolder(file.parentFile ?: return@Bubble) }
                            )
                        }
                    }
                )
            }
        }

        PageFooter(text = "${enabled.size} mods enabled") {
            RadialIconCircle(
                iconRes = R.drawable.ic_folder_outlined,
                size = sc.d(32),
                tint = RadialPalette.TextSecondary,
                onClick = { RadialData.modsDir(version)?.let(actions.openFolder) }
            )
            RadialIconCircle(
                iconRes = R.drawable.ic_add,
                size = sc.d(32),
                tint = RadialPalette.Emerald,
                onClick = actions.openDownload
            )
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Resource packs                                                            */
/* ------------------------------------------------------------------------- */

@Composable
private fun PacksPage(
    version: Version?,
    actions: RadialActions,
    trailing: @Composable RowScope.() -> Unit
) {
    val sc = LocalRadialScale.current
    var refresh by remember { mutableIntStateOf(0) }
    val packs = remember(version, refresh) {
        RadialData.addons(RadialData.resourcePacksDir(version), ".zip")
    }

    RadialPage(RadialRoute.PACKS, actions, trailing = trailing) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (packs.isEmpty()) {
                RadialEmpty(
                    text = "No resource packs installed for this instance",
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                BubbleRow(
                    modifier = Modifier.fillMaxWidth().padding(top = sc.d(6)),
                    content = {
                        packs.take(5).forEachIndexed { index, file ->
                            Bubble(
                                title = RadialData.addonName(file),
                                subtitle = RadialData.formatSize(file.length()),
                                size = if (index == 1) sc.d(118) else sc.d(100),
                                container = RadialPalette.Panel,
                                art = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                if (index == 1) RadialPalette.EmeraldSoft else RadialPalette.PanelSoft
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.radial_ic_layers),
                                            contentDescription = null,
                                            tint = RadialPalette.Emerald,
                                            modifier = Modifier.size(sc.d(34))
                                        )
                                    }
                                },
                                onClick = { actions.openFolder(file.parentFile ?: return@Bubble) }
                            )
                        }
                    }
                )
            }
        }

        PageFooter(text = "${packs.size} packs installed") {
            RadialIconCircle(
                iconRes = R.drawable.ic_refresh,
                size = sc.d(32),
                tint = RadialPalette.TextSecondary,
                onClick = { refresh++ }
            )
            RadialIconCircle(
                iconRes = R.drawable.ic_add,
                size = sc.d(32),
                tint = RadialPalette.Emerald,
                onClick = actions.openDownload
            )
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Worlds                                                                    */
/* ------------------------------------------------------------------------- */

@Composable
private fun WorldsPage(
    version: Version?,
    actions: RadialActions,
    trailing: @Composable RowScope.() -> Unit
) {
    val sc = LocalRadialScale.current
    var refresh by remember { mutableIntStateOf(0) }
    val worlds = remember(version, refresh) { RadialData.worlds(version) }

    RadialPage(RadialRoute.WORLDS, actions, trailing = trailing) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (worlds.isEmpty()) {
                RadialEmpty(
                    text = "No worlds yet — start the game and create one",
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                BubbleRow(
                    modifier = Modifier.fillMaxWidth().padding(top = sc.d(6)),
                    content = {
                        worlds.take(4).forEachIndexed { index, world ->
                            Bubble(
                                title = world.name,
                                subtitle = RadialData.formatDate(world.lastModified()),
                                size = if (index == 0) sc.d(122) else sc.d(104),
                                art = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(RadialPalette.PanelSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_public),
                                            contentDescription = null,
                                            tint = RadialPalette.Emerald,
                                            modifier = Modifier.size(sc.d(40))
                                        )
                                    }
                                },
                                badgeIconRes = if (index == 0) R.drawable.ic_play_arrow_filled else null,
                                onClick = { actions.openFolder(world) }
                            )
                        }
                    }
                )
            }
        }

        PageFooter(text = "${worlds.size} worlds") {
            RadialIconCircle(
                iconRes = R.drawable.ic_refresh,
                size = sc.d(32),
                tint = RadialPalette.TextSecondary,
                onClick = { refresh++ }
            )
            RadialIconCircle(
                iconRes = R.drawable.ic_folder_outlined,
                size = sc.d(32),
                tint = RadialPalette.Emerald,
                onClick = { RadialData.savesDir(version)?.let(actions.openFolder) }
            )
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Screenshots                                                               */
/* ------------------------------------------------------------------------- */

@Composable
private fun ScreenshotsPage(
    version: Version?,
    actions: RadialActions,
    trailing: @Composable RowScope.() -> Unit
) {
    val sc = LocalRadialScale.current
    val shots = remember(version) { RadialData.screenshots(version) }
    var index by remember(shots) { mutableIntStateOf(0) }
    var refresh by remember { mutableIntStateOf(0) }

    RadialPage(RadialRoute.SCREENSHOTS, actions, trailing = trailing) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (shots.isEmpty()) {
                RadialEmpty(
                    text = "You don't have any screenshots yet",
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                val orbit = remember(shots.size) {
                    List(shots.size) { i ->
                        val angle = (i.toFloat() / shots.size) * (2f * Math.PI.toFloat())
                        Pair(cos(angle) * 250f, sin(angle) * 132f)
                    }
                }
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    shots.forEachIndexed { i, file ->
                        val selected = i == index
                        val point = orbit[i]
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .offset(
                                    x = if (selected) 0.dp else sc.d(point.first),
                                    y = if (selected) 0.dp else sc.d(point.second)
                                )
                        ) {
                            RadialCircle(
                                size = if (selected) sc.d(168) else sc.d(74),
                                container = RadialPalette.Panel,
                                border = if (selected) RadialPalette.EmeraldSoft else RadialPalette.PanelBorder,
                                ring = if (selected) RadialPalette.Emerald else null,
                                ringWidth = sc.d(2),
                                onClick = {
                                    if (selected) {
                                        actions.openFolder(file)
                                    } else {
                                        index = i
                                    }
                                }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(if (selected) sc.d(158) else sc.d(66))
                                        .clip(CircleShape)
                                ) {
                                    ScreenshotArt(file = file, modifier = Modifier.fillMaxSize())
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.align(Alignment.BottomCenter),
                        horizontalArrangement = Arrangement.spacedBy(sc.d(12)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadialIconCircle(
                            iconRes = R.drawable.ic_keyboard_arrow_left,
                            size = sc.d(34),
                            onClick = { index = (index - 1 + shots.size) % shots.size }
                        )
                        RadialChip(
                            text = RadialData.formatDate(shots.getOrNull(index)?.lastModified() ?: 0L),
                            iconRes = R.drawable.ic_schedule_outlined
                        )
                        RadialIconCircle(
                            iconRes = R.drawable.ic_keyboard_arrow_right,
                            size = sc.d(34),
                            onClick = { index = (index + 1) % shots.size }
                        )
                        RadialIconCircle(
                            iconRes = R.drawable.ic_refresh,
                            size = sc.d(34),
                            tint = RadialPalette.TextSecondary,
                            onClick = { refresh++ }
                        )
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Discover                                                                  */
/* ------------------------------------------------------------------------- */

@Composable
private fun DiscoverPage(
    actions: RadialActions,
    trailing: @Composable RowScope.() -> Unit
) {
    val sc = LocalRadialScale.current
    RadialPage(RadialRoute.DISCOVER, actions, trailing = trailing) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(sc.d(8))
        ) {
            RadialChip(text = "Mods", iconRes = R.drawable.ic_extension_outlined, selected = true)
            RadialChip(text = "Packs", iconRes = R.drawable.radial_ic_layers)
            RadialChip(text = "Worlds", iconRes = R.drawable.ic_public)
            RadialChip(text = "Shaders", iconRes = R.drawable.radial_ic_spark)
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            BubbleRow(
                modifier = Modifier.fillMaxWidth().padding(top = sc.d(4)),
                content = {
                    Bubble(
                        title = "Mods",
                        subtitle = "12,000+ available",
                        size = sc.d(118),
                        art = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(RadialPalette.EmeraldSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_extension_outlined),
                                    contentDescription = null,
                                    tint = RadialPalette.Emerald,
                                    modifier = Modifier.size(sc.d(44))
                                )
                            }
                        },
                        badgeIconRes = R.drawable.ic_download,
                        onClick = actions.openDownload
                    )
                    Bubble(
                        title = "Resource packs",
                        subtitle = "Textures & sounds",
                        size = sc.d(104),
                        art = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(RadialPalette.CreamSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.radial_ic_layers),
                                    contentDescription = null,
                                    tint = RadialPalette.Cream,
                                    modifier = Modifier.size(sc.d(38))
                                )
                            }
                        },
                        badgeIconRes = R.drawable.ic_download,
                        onClick = actions.openDownload
                    )
                    Bubble(
                        title = "Worlds",
                        subtitle = "Adventure maps",
                        size = sc.d(104),
                        art = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(RadialPalette.SkySoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_public),
                                    contentDescription = null,
                                    tint = RadialPalette.Sky,
                                    modifier = Modifier.size(sc.d(38))
                                )
                            }
                        },
                        badgeIconRes = R.drawable.ic_download,
                        onClick = actions.openDownload
                    )
                    Bubble(
                        title = "Shaders",
                        subtitle = "Next level light",
                        size = sc.d(104),
                        art = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(RadialPalette.LavenderSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.radial_ic_spark),
                                    contentDescription = null,
                                    tint = RadialPalette.Lavender,
                                    modifier = Modifier.size(sc.d(38))
                                )
                            }
                        },
                        badgeIconRes = R.drawable.ic_download,
                        onClick = actions.openDownload
                    )
                }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            RadialPrimaryPill(
                text = "Browse content",
                iconRes = R.drawable.radial_ic_store,
                onClick = actions.openDownload
            )
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Wardrobe                                                                  */
/* ------------------------------------------------------------------------- */

@Composable
private fun WardrobePage(
    actions: RadialActions,
    trailing: @Composable RowScope.() -> Unit
) {
    val sc = LocalRadialScale.current
    val accountsState by AccountsManager.accountsFlow.collectAsStateWithLifecycle()
    val currentState by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val accounts = accountsState
    val current = currentState

    RadialPage(RadialRoute.WARDROBE, actions, trailing = trailing) {
        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(sc.d(14)),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.width(sc.d(260)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                RadialCircle(
                    size = sc.d(196),
                    container = RadialPalette.Panel,
                    ring = RadialPalette.EmeraldLight,
                    ringWidth = sc.d(2),
                    border = RadialPalette.PanelBorder,
                    onClick = actions.openAccounts
                ) {
                    Box(
                        modifier = Modifier
                            .size(sc.d(186))
                            .clip(CircleShape)
                            .background(RadialPalette.PanelSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        if (current != null) {
                            PlayerFace(
                                account = current,
                                avatarSize = sc.d(160),
                                modifier = Modifier.size(sc.d(160))
                            )
                        } else {
                            Icon(
                                painter = painterResource(R.drawable.ic_person_outlined),
                                contentDescription = null,
                                tint = RadialPalette.TextTertiary,
                                modifier = Modifier.size(sc.d(64))
                            )
                        }
                    }
                }
                Spacer(Modifier.height(sc.d(10)))
                RadialChip(
                    text = if (current != null) "Microsoft account" else "No account linked",
                    iconRes = R.drawable.ic_person_outlined
                )
                Spacer(Modifier.height(sc.d(10)))
                RadialPrimaryPill(
                    text = "Manage accounts",
                    iconRes = R.drawable.ic_person_outlined,
                    onClick = actions.openAccounts
                )
            }

            RadialPanel(modifier = Modifier.weight(1f).fillMaxHeight(), radius = sc.d(24)) {
                RadialRow(
                    title = "Accounts",
                    subtitle = "${accounts.size} saved",
                    iconRes = R.drawable.ic_person_outlined,
                    iconContainer = RadialPalette.EmeraldSoft,
                    iconTint = RadialPalette.Emerald,
                    showChevron = true,
                    onClick = actions.openAccounts
                )
                RadialRow(
                    title = "Skins",
                    subtitle = "Change how you look",
                    iconRes = R.drawable.radial_ic_shirt,
                    iconContainer = RadialPalette.LavenderSoft,
                    iconTint = RadialPalette.Lavender,
                    showChevron = true,
                    onClick = actions.openAccounts
                )
                RadialRow(
                    title = "Capes",
                    subtitle = "A little something behind you",
                    iconRes = R.drawable.ic_style_outlined,
                    iconContainer = RadialPalette.SkySoft,
                    iconTint = RadialPalette.Sky,
                    showChevron = true,
                    onClick = actions.openAccounts
                )
                RadialRow(
                    title = "Multiplayer",
                    subtitle = "Servers and friends",
                    iconRes = R.drawable.ic_group_filled,
                    iconContainer = RadialPalette.CreamSoft,
                    iconTint = RadialPalette.Cream,
                    showChevron = true,
                    onClick = actions.openMultiplayer
                )
                Spacer(Modifier.weight(1f))
                BubbleRow {
                    accounts.take(5).forEach { account ->
                        RadialCircle(size = sc.d(46), onClick = actions.openAccounts) {
                            PlayerFace(
                                account = account,
                                avatarSize = sc.d(46),
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Multiplayer                                                               */
/* ------------------------------------------------------------------------- */

@Composable
private fun MultiplayerPage(
    version: Version?,
    actions: RadialActions,
    trailing: @Composable RowScope.() -> Unit
) {
    val sc = LocalRadialScale.current
    var servers by remember { mutableStateOf<List<ServerData>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }

    LaunchedEffect(version) {
        val dataFile = RadialData.gameDir(version)?.let { File(it, "servers.dat") }
        if (dataFile != null && dataFile.isFile) {
            val reader = AllServers()
            runCatching { reader.loadServers(dataFile) }
            servers = reader.serverList.toList()
        } else {
            servers = emptyList()
        }
        loaded = true
    }

    RadialPage(RadialRoute.MULTIPLAYER, actions, trailing = trailing) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (servers.isEmpty()) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(sc.d(12))
                ) {
                    RadialEmpty(text = if (loaded) "No servers saved in this instance yet" else "Reading server list…")
                    RadialPrimaryPill(
                        text = "Open server list",
                        iconRes = R.drawable.ic_group_filled,
                        onClick = actions.openMultiplayer
                    )
                }
            } else {
                BubbleRow(
                    modifier = Modifier.fillMaxWidth().padding(top = sc.d(6)),
                    content = {
                        servers.take(4).forEachIndexed { index, server ->
                            Bubble(
                                title = server.name.ifBlank { server.originIp },
                                subtitle = server.originIp,
                                size = if (index == 0) sc.d(116) else sc.d(100),
                                art = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(RadialPalette.PanelSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_dns_outlined),
                                            contentDescription = null,
                                            tint = RadialPalette.Emerald,
                                            modifier = Modifier.size(sc.d(38))
                                        )
                                    }
                                },
                                badgeIconRes = R.drawable.ic_play_arrow_filled,
                                onClick = { actions.playServer(server.originIp) }
                            )
                        }
                    }
                )
            }
        }

        PageFooter(text = "${servers.size} servers") {
            RadialIconCircle(
                iconRes = R.drawable.ic_add,
                size = sc.d(32),
                tint = RadialPalette.Emerald,
                onClick = actions.openMultiplayer
            )
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Settings                                                                  */
/* ------------------------------------------------------------------------- */

@Composable
private fun SettingsPage(
    actions: RadialActions,
    trailing: @Composable RowScope.() -> Unit
) {
    val sc = LocalRadialScale.current
    val sound = LocalRadialSound.current
    var soundEnabled by remember { mutableStateOf(RadialSession.soundEnabled) }

    RadialPage(RadialRoute.SETTINGS, actions, trailing = trailing) {
        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(sc.d(12))
        ) {
            RadialPanel(modifier = Modifier.weight(1f).fillMaxHeight(), radius = sc.d(24)) {
                RadialRow(
                    title = "Interface sounds",
                    subtitle = "Taps, transitions and launch chime",
                    iconRes = R.drawable.ic_volume_down,
                    iconContainer = RadialPalette.EmeraldSoft,
                    iconTint = RadialPalette.Emerald
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = sc.d(8), bottom = sc.d(4)),
                    horizontalArrangement = Arrangement.End
                ) {
                    RadialSwitch(checked = soundEnabled) { checked ->
                        soundEnabled = checked
                        RadialSession.soundEnabled = checked
                        sound?.enabled = checked
                        if (checked) sound?.tap()
                    }
                }
                RadialRow(
                    title = "Instances",
                    subtitle = "Add, import or edit versions",
                    iconRes = R.drawable.ic_dashboard_filled,
                    iconContainer = RadialPalette.LavenderSoft,
                    iconTint = RadialPalette.Lavender,
                    showChevron = true,
                    onClick = actions.openVersions
                )
                RadialRow(
                    title = "Accounts",
                    subtitle = "Microsoft and offline profiles",
                    iconRes = R.drawable.ic_person_outlined,
                    iconContainer = RadialPalette.SkySoft,
                    iconTint = RadialPalette.Sky,
                    showChevron = true,
                    onClick = actions.openAccounts
                )
                RadialRow(
                    title = "Downloads",
                    subtitle = "Games, mods and packs",
                    iconRes = R.drawable.ic_download,
                    iconContainer = RadialPalette.CreamSoft,
                    iconTint = RadialPalette.Cream,
                    showChevron = true,
                    onClick = actions.openDownload
                )
                Spacer(Modifier.weight(1f))
            }

            RadialPanel(modifier = Modifier.weight(1f).fillMaxHeight(), radius = sc.d(24)) {
                RadialRow(
                    title = "Storage",
                    subtitle = "What is using your space",
                    iconRes = R.drawable.ic_dns_outlined,
                    iconContainer = RadialPalette.EmeraldSoft,
                    iconTint = RadialPalette.Emerald,
                    showChevron = true,
                    onClick = { actions.navigate(RadialRoute.STORAGE) }
                )
                RadialRow(
                    title = "Instance options",
                    subtitle = "Launch options for this world",
                    iconRes = R.drawable.ic_setting_launcher,
                    iconContainer = RadialPalette.LavenderSoft,
                    iconTint = RadialPalette.Lavender,
                    showChevron = true,
                    onClick = { actions.navigate(RadialRoute.INSTANCE) }
                )
                RadialRow(
                    title = "Logs",
                    subtitle = "Latest game session output",
                    iconRes = R.drawable.ic_terminal_outlined,
                    iconContainer = RadialPalette.SlateSoft,
                    iconTint = RadialPalette.Slate,
                    showChevron = true,
                    onClick = { actions.navigate(RadialRoute.LOGS) }
                )
                RadialRow(
                    title = "Multiplayer",
                    subtitle = "Servers and quick play",
                    iconRes = R.drawable.ic_group_filled,
                    iconContainer = RadialPalette.CreamSoft,
                    iconTint = RadialPalette.Cream,
                    showChevron = true,
                    onClick = actions.openMultiplayer
                )
                RadialRow(
                    title = "Full launcher settings",
                    subtitle = "Every option from the original launcher",
                    iconRes = R.drawable.ic_settings_filled,
                    iconContainer = RadialPalette.PanelSoft,
                    iconTint = RadialPalette.TextSecondary,
                    showChevron = true,
                    onClick = actions.openSettings
                )
                Spacer(Modifier.weight(1f))
            }
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Storage                                                                   */
/* ------------------------------------------------------------------------- */

@Composable
private fun StoragePage(
    version: Version?,
    actions: RadialActions,
    trailing: @Composable RowScope.() -> Unit
) {
    val sc = LocalRadialScale.current
    var refresh by remember { mutableIntStateOf(0) }

    val stats = remember(refresh) {
        runCatching {
            val stat = StatFs(Environment.getDataDirectory().absolutePath)
            val total = stat.blockCountLong * stat.blockSizeLong
            val free = stat.availableBlocksLong * stat.blockSizeLong
            Pair(total, free)
        }.getOrDefault(Pair(0L, 0L))
    }
    val entries = remember(version, refresh) {
        RadialData.storageEntries(version)
            .take(4)
            .map { file -> file to RadialData.dirSize(file) }
            .sortedByDescending { it.second }
    }
    val gameSize = remember(version, refresh) { RadialData.dirSize(RadialData.gameDir(version), 8000) }
    val used = (stats.first - stats.second).coerceAtLeast(0L)
    val fraction = if (stats.first > 0L) used.toFloat() / stats.first else 0f

    RadialPage(RadialRoute.STORAGE, actions, trailing = trailing) {
        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(sc.d(16))
        ) {
            Column(
                modifier = Modifier.width(sc.d(300)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(sc.d(10))
            ) {
                RadialDonut(
                    progress = fraction,
                    modifier = Modifier.size(sc.d(196)),
                    color = RadialPalette.Emerald,
                    track = RadialPalette.EmeraldSoft,
                    strokeWidth = sc.d(20)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${(fraction * 100).toInt()}%",
                            color = RadialPalette.TextPrimary,
                            fontSize = sc.d(30).value.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        RadialLabel(text = "USED")
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(sc.d(10)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadialChip(
                        text = "${RadialData.formatSize(gameSize)} game data",
                        iconRes = R.drawable.radial_ic_block
                    )
                    RadialIconCircle(
                        iconRes = R.drawable.ic_refresh,
                        size = sc.d(30),
                        tint = RadialPalette.TextSecondary,
                        onClick = { refresh++ }
                    )
                }
                RadialPrimaryPill(
                    text = "Open game folder",
                    iconRes = R.drawable.ic_folder_outlined,
                    onClick = { RadialData.gameDir(version)?.let(actions.openFolder) ?: actions.notify("No instance selected") }
                )
            }

            RadialPanel(modifier = Modifier.weight(1f).fillMaxHeight(), radius = sc.d(24)) {
                RadialLabel(text = "INSIDE THIS INSTANCE", modifier = Modifier.padding(start = sc.d(8)))
                Spacer(Modifier.height(sc.d(6)))
                if (entries.isEmpty()) {
                    RadialRow(
                        title = "Nothing to measure yet",
                        subtitle = "Start the game once to build this folder",
                        iconRes = R.drawable.ic_folder_outlined,
                        iconContainer = RadialPalette.SlateSoft,
                        iconTint = RadialPalette.Slate
                    )
                } else {
                    entries.forEach { (file, size) ->
                        RadialRow(
                            title = file.name,
                            subtitle = RadialData.formatSize(size),
                            iconRes = if (file.isDirectory) R.drawable.ic_folder_outlined else R.drawable.ic_archive_filled,
                            iconContainer = RadialPalette.PanelSoft,
                            iconTint = RadialPalette.TextSecondary,
                            showChevron = true,
                            onClick = { actions.openFolder(file) }
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(sc.d(10)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadialChip(
                        text = "${RadialData.formatSize(stats.first - used)} free",
                        iconRes = R.drawable.ic_dns_outlined
                    )
                    Spacer(Modifier.weight(1f))
                    RadialIconCircle(
                        iconRes = R.drawable.ic_folder_outlined,
                        size = sc.d(32),
                        tint = RadialPalette.Emerald,
                        onClick = { RadialData.gameDir(version)?.let(actions.openFolder) }
                    )
                    RadialIconCircle(
                        iconRes = R.drawable.ic_more_horiz,
                        size = sc.d(32),
                        tint = RadialPalette.TextSecondary,
                        onClick = actions.openFiles
                    )
                }
            }
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Instance options                                                          */
/* ------------------------------------------------------------------------- */

@Composable
private fun InstancePage(
    version: Version?,
    actions: RadialActions,
    trailing: @Composable RowScope.() -> Unit
) {
    val sc = LocalRadialScale.current
    val mods = remember(version) { RadialData.modsDir(version)?.listFiles()?.count { it.isFile } ?: 0 }
    val packs = remember(version) { RadialData.addons(RadialData.resourcePacksDir(version), ".zip").size }
    val worlds = remember(version) { RadialData.worlds(version).size }
    val shots = remember(version) { RadialData.screenshots(version).size }

    RadialPage(RadialRoute.INSTANCE, actions, trailing = trailing) {
        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(sc.d(16))
        ) {
            Column(
                modifier = Modifier.width(sc.d(240)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(sc.d(10))
            ) {
                RadialCircle(
                    size = sc.d(170),
                    container = RadialPalette.Panel,
                    ring = RadialPalette.EmeraldLight,
                    ringWidth = sc.d(2),
                    onClick = { version?.let(actions.openInstanceSettings) }
                ) {
                    Box(
                        modifier = Modifier
                            .size(sc.d(160))
                            .clip(CircleShape)
                    ) {
                        InstanceArt(version = version, modifier = Modifier.fillMaxSize())
                    }
                }
                Text(
                    text = RadialData.versionName(version),
                    color = RadialPalette.TextPrimary,
                    fontSize = sc.d(16).value.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                RadialChip(text = RadialData.loadedText(version), iconRes = R.drawable.radial_ic_block)
                RadialPrimaryPill(
                    text = "Launch",
                    onClick = { actions.launch(version) }
                )
                RadialRow(
                    title = "Ready to play",
                    subtitle = "Last played ${RadialData.lastPlayed(version)}",
                    showChevron = false
                )
            }

            RadialPanel(modifier = Modifier.weight(1f).fillMaxHeight(), radius = sc.d(24)) {
                RadialLabel(text = "CONTENT", modifier = Modifier.padding(start = sc.d(8)))
                RadialRow(
                    title = "Mods",
                    subtitle = "Manage installed mods",
                    iconRes = R.drawable.ic_extension_outlined,
                    iconContainer = RadialPalette.EmeraldSoft,
                    iconTint = RadialPalette.Emerald,
                    trailingText = mods.toString(),
                    showChevron = true,
                    onClick = { actions.navigate(RadialRoute.MODS) }
                )
                RadialRow(
                    title = "Resource packs",
                    subtitle = "Textures and sounds",
                    iconRes = R.drawable.radial_ic_layers,
                    iconContainer = RadialPalette.CreamSoft,
                    iconTint = RadialPalette.Cream,
                    trailingText = packs.toString(),
                    showChevron = true,
                    onClick = { actions.navigate(RadialRoute.PACKS) }
                )
                RadialRow(
                    title = "Worlds",
                    subtitle = "Your saved worlds",
                    iconRes = R.drawable.ic_public,
                    iconContainer = RadialPalette.SkySoft,
                    iconTint = RadialPalette.Sky,
                    trailingText = worlds.toString(),
                    showChevron = true,
                    onClick = { actions.navigate(RadialRoute.WORLDS) }
                )
                RadialRow(
                    title = "Screenshots",
                    subtitle = "View and manage captures",
                    iconRes = R.drawable.ic_image_outlined,
                    iconContainer = RadialPalette.BlushSoft,
                    iconTint = RadialPalette.Blush,
                    trailingText = shots.toString(),
                    showChevron = true,
                    onClick = { actions.navigate(RadialRoute.SCREENSHOTS) }
                )
                Spacer(Modifier.weight(1f))
                RadialRow(
                    title = "Launch options",
                    subtitle = "Java, memory, resolution and arguments",
                    iconRes = R.drawable.ic_settings_filled,
                    iconContainer = RadialPalette.PanelSoft,
                    iconTint = RadialPalette.TextSecondary,
                    showChevron = true,
                    onClick = { version?.let(actions.openInstanceSettings) }
                )
            }
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Logs                                                                      */
/* ------------------------------------------------------------------------- */

@Composable
private fun LogsPage(
    version: Version?,
    actions: RadialActions,
    trailing: @Composable RowScope.() -> Unit
) {
    val sc = LocalRadialScale.current
    var refresh by remember { mutableIntStateOf(0) }
    val logFile = remember(version, refresh) { RadialData.latestLog(version) }
    val content = remember(logFile) { RadialData.tail(logFile, 240) }

    RadialPage(RadialRoute.LOGS, actions, trailing = trailing) {
        RadialPanel(modifier = Modifier.weight(1f).fillMaxWidth(), radius = sc.d(22)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(sc.d(8))
            ) {
                RadialLabel(text = logFile?.name ?: "NO LOG FILE")
                Spacer(Modifier.weight(1f))
                RadialIconCircle(
                    iconRes = R.drawable.ic_refresh,
                    size = sc.d(28),
                    tint = RadialPalette.TextSecondary,
                    onClick = { refresh++ }
                )
                RadialIconCircle(
                    iconRes = R.drawable.ic_terminal_outlined,
                    size = sc.d(28),
                    tint = RadialPalette.Emerald,
                    onClick = actions.openLogView
                )
            }
            Spacer(Modifier.height(sc.d(6)))
            if (content.isBlank()) {
                RadialEmpty(text = "Nothing logged yet — launch the game once")
            } else {
                RadialLogText(
                    text = content,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                )
            }
        }
    }
}
