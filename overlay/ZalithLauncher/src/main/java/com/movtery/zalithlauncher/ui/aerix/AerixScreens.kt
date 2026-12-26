/*
 * Zalith Launcher 2 — Aerix Launcher plus (reference screen set)
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.ui.aerix

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.ui.components.LocalImage
import com.movtery.zalithlauncher.ui.components.rememberLocalImageModel
import com.movtery.zalithlauncher.ui.screens.content.elements.PlayerFace
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionIconImage
import com.movtery.zalithlauncher.ui.theme.AerixSkin
import java.io.File
import java.util.Locale

/** Routes the Aerix content area to the matching reference screen. */
@Composable
fun AerixScreen(
    route: AerixRoute,
    currentVersion: Version?,
    versions: List<Version>,
    modifier: Modifier = Modifier,
    actions: AerixActions
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (route) {
            AerixRoute.SPLASH -> Unit
            AerixRoute.HOME -> AerixDashboard(
                currentVersion = currentVersion,
                actions = actions
            )
            AerixRoute.INSTANCES -> AerixInstancesScreen(
                versions = versions,
                currentVersion = currentVersion,
                actions = actions
            )
            AerixRoute.WORLDS -> AerixWorldsScreen(currentVersion, actions)
            AerixRoute.MODS -> AerixAddonsScreen(currentVersion, actions, AerixAddonKind.MODS)
            AerixRoute.RESOURCE_PACKS -> AerixAddonsScreen(currentVersion, actions, AerixAddonKind.RESOURCE_PACKS)
            AerixRoute.SHADERS, AerixRoute.RUST -> AerixAddonsScreen(currentVersion, actions, AerixAddonKind.SHADERS)
            AerixRoute.INVENTORY -> AerixAddonsScreen(currentVersion, actions, AerixAddonKind.MODS)
            AerixRoute.SCREENSHOTS, AerixRoute.WALLPAPERS -> AerixGalleryScreen(currentVersion, actions)
            AerixRoute.DISCOVER -> AerixStoreScreen(actions)
            AerixRoute.SKINS -> AerixWardrobeScreen(actions)
            AerixRoute.ACCOUNTS -> AerixAccountsScreen(actions)
            AerixRoute.MULTIPLAYER -> AerixMultiplayerScreen(actions)
            AerixRoute.STORAGE -> AerixStorageScreen(currentVersion, actions)
            AerixRoute.LOGS -> AerixLogsScreen(currentVersion, actions)
            AerixRoute.SETTINGS -> AerixSettingsScreen(actions)
            AerixRoute.CONTROLS -> AerixControlsScreen(actions)
            AerixRoute.BOOSTER -> AerixBoosterScreen(currentVersion, actions)
            AerixRoute.VERSION_SETTINGS -> AerixVersionSettingsScreen(currentVersion, actions)
            AerixRoute.EXPORT -> AerixExportScreen(currentVersion, actions)
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Shared pieces                                                             */
/* ------------------------------------------------------------------------- */

/** Artwork block cropped from the launcher scene, used for every thumbnail. */
@Composable
private fun SceneArt(
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.Center,
    alpha: Float = 1f
) {
    Image(
        painter = painterResource(R.drawable.aerix_scene),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        alignment = alignment,
        alpha = alpha,
        modifier = modifier
    )
}

@Composable
private fun PanelTitle(text: String, modifier: Modifier = Modifier) {
    val sc = LocalAerixScale.current
    Text(
        modifier = modifier,
        text = text,
        color = AerixSkin.TextPrimary,
        fontSize = sc.d(13).value.sp,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun AddVersionRow(onClick: () -> Unit) {
    val sc = LocalAerixScale.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(sc.d(8)),
        color = AerixSkin.ChipFill,
        border = BorderStroke(1.dp, AerixSkin.ChipBorder),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(horizontal = sc.d(12), vertical = sc.d(7)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(sc.d(8))
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_add),
                contentDescription = null,
                tint = AerixSkin.TextPrimary,
                modifier = Modifier.size(sc.d(13))
            )
            Column {
                Text(
                    text = "Add version",
                    color = AerixSkin.TextPrimary,
                    fontSize = sc.d(12).value.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Create a brand new experience",
                    color = AerixSkin.TextMuted,
                    fontSize = sc.d(10).value.sp
                )
            }
        }
    }
}

@Composable
private fun GreenCircleButton(
    iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit
) {
    val sc = LocalAerixScale.current
    Box(
        modifier = Modifier
            .size(sc.d(22))
            .clip(CircleShape)
            .background(AerixSkin.Launch)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = AerixSkin.LaunchContent,
            modifier = Modifier.size(sc.d(13))
        )
    }
}

/* ------------------------------------------------------------------------- */
/* 02 — Instances                                                            */
/* ------------------------------------------------------------------------- */

@Composable
private fun AerixInstancesScreen(
    versions: List<Version>,
    currentVersion: Version?,
    actions: AerixActions
) {
    val sc = LocalAerixScale.current
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(sc.d(8))
    ) {
        AddVersionRow { actions.openInstances() }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(sc.d(8))
        ) {
            val columns = versions.chunked(3)
            if (columns.isEmpty()) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                ) {
                    AerixEmptyState(text = "No instances yet — create your first one")
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(),
                    horizontalArrangement = Arrangement.spacedBy(sc.d(8))
                ) {
                    columns.take(3).forEach { columnVersions ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(sc.d(8))
                        ) {
                            columnVersions.forEach { version ->
                                InstanceCard(
                                    version = version,
                                    selected = version.getVersionName() == currentVersion?.getVersionName(),
                                    actions = actions,
                                    modifier = Modifier.height(sc.d(74))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InstanceCard(
    version: Version,
    selected: Boolean,
    actions: AerixActions,
    modifier: Modifier = Modifier
) {
    val sc = LocalAerixScale.current
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = if (selected) Color(0x66E9C05A) else AerixSkin.GlassBorder
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = sc.d(10), vertical = sc.d(8)),
            verticalArrangement = Arrangement.spacedBy(sc.d(5))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(sc.d(7))
            ) {
                VersionIconImage(
                    version = version,
                    modifier = Modifier
                        .size(sc.d(22))
                        .clip(RoundedCornerShape(sc.d(4)))
                )
                Text(
                    modifier = Modifier.weight(1f),
                    text = version.getVersionName(),
                    color = AerixSkin.TextPrimary,
                    fontSize = sc.d(11.5).value.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                AerixStatusPill(
                    text = if (version.isValid()) "Ready to Play" else "Needs import",
                    color = if (version.isValid()) AerixSkin.Manage else AerixSkin.Warning
                )
            }

            Spacer(Modifier.weight(1f))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = AerixData.loadedText(version),
                    color = AerixSkin.TextMuted,
                    fontSize = sc.d(9.5).value.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                GreenCircleButton(
                    iconRes = R.drawable.ic_play_arrow_filled,
                    contentDescription = "Play ${version.getVersionName()}"
                ) {
                    actions.launch(version)
                }
            }
        }
    }
}

/* ------------------------------------------------------------------------- */
/* 06 — Worlds                                                               */
/* ------------------------------------------------------------------------- */

@Composable
private fun AerixWorldsScreen(currentVersion: Version?, actions: AerixActions) {
    val sc = LocalAerixScale.current
    val worlds = AerixData.worlds(currentVersion)

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(sc.d(7))
    ) {
        AddVersionRow { actions.notify("Create a world from inside the game") }

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(sc.d(8)),
                verticalArrangement = Arrangement.spacedBy(sc.d(6))
            ) {
                if (worlds.isEmpty()) {
                    AerixEmptyState(
                        text = "You have 0 worlds",
                        modifier = Modifier.height(sc.d(120))
                    )
                } else {
                    worlds.forEach { world ->
                        WorldRow(world = world, actions = actions)
                    }
                }
            }
        }
    }
}

@Composable
private fun WorldRow(world: File, actions: AerixActions) {
    val sc = LocalAerixScale.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(sc.d(7)),
        color = AerixSkin.ChipFill,
        border = BorderStroke(1.dp, AerixSkin.ChipBorder),
        onClick = { actions.openFiles() }
    ) {
        Row(
            modifier = Modifier.padding(sc.d(6)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(sc.d(9))
        ) {
            SceneArt(
                modifier = Modifier
                    .width(sc.d(84))
                    .height(sc.d(44))
                    .clip(RoundedCornerShape(sc.d(5))),
                alignment = Alignment.TopStart
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(sc.d(1))
            ) {
                Text(
                    text = world.name,
                    color = AerixSkin.TextPrimary,
                    fontSize = sc.d(12).value.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Last played: ${AerixData.formatDate(world.lastModified())}",
                    color = AerixSkin.TextMuted,
                    fontSize = sc.d(9.5).value.sp,
                    maxLines = 1
                )
            }

            Icon(
                painter = painterResource(R.drawable.ic_edit_outlined),
                contentDescription = "Rename",
                tint = AerixSkin.TextSecondary,
                modifier = Modifier.size(sc.d(13))
            )
            Spacer(Modifier.width(sc.d(4)))
            GreenCircleButton(
                iconRes = R.drawable.ic_play_arrow_filled,
                contentDescription = "Play world"
            ) {
                actions.launch(null)
            }
        }
    }
}

/* ------------------------------------------------------------------------- */
/* 03 / 04 / 05 — Mods, Resource Packs, Shaders                              */
/* ------------------------------------------------------------------------- */

enum class AerixAddonKind(
    val title: String,
    val extension: String,
    val segments: List<String>
) {
    MODS("Mods", ".jar", listOf("Mods", "Resource Packs", "Shaders")),
    RESOURCE_PACKS("Resource Packs", ".zip", listOf("Mods", "Resource Packs", "Shaders")),
    SHADERS("Shader Packs", ".zip", listOf("Mods", "Resource Packs", "Shaders"))
}

@Composable
private fun AerixAddonsScreen(
    currentVersion: Version?,
    actions: AerixActions,
    initialKind: AerixAddonKind
) {
    val sc = LocalAerixScale.current
    var segment by remember(initialKind) { mutableIntStateOf(initialKind.ordinal) }
    var query by remember { mutableStateOf("") }

    val kind = AerixAddonKind.entries[segment]
    val files = when (kind) {
        AerixAddonKind.MODS -> AerixData.addons(AerixData.modsDir(currentVersion), ".jar")
        AerixAddonKind.RESOURCE_PACKS -> AerixData.addons(AerixData.resourcePacksDir(currentVersion), ".zip")
        AerixAddonKind.SHADERS -> AerixData.addons(AerixData.shaderPacksDir(currentVersion), ".zip")
    }.filter { query.isBlank() || it.name.contains(query, ignoreCase = true) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(sc.d(7))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(sc.d(8))
        ) {
            AerixSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Search ${kind.title.lowercase(Locale.ROOT)}",
                modifier = Modifier.weight(1f)
            )
            AerixSegmented(
                options = kind.segments,
                selectedIndex = segment,
                onSelect = { segment = it }
            )
        }

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (files.isEmpty()) {
                AerixEmptyState(
                    text = "No ${kind.title.lowercase(Locale.ROOT)} installed for this instance",
                    iconRes = R.drawable.ic_extension_outlined
                )
            } else {
                val rows = files.chunked(5)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(sc.d(8)),
                    verticalArrangement = Arrangement.spacedBy(sc.d(6))
                ) {
                    rows.forEach { rowFiles ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(sc.d(6))
                        ) {
                            rowFiles.forEach { file ->
                                AddonTile(
                                    file = file,
                                    modifier = Modifier.weight(1f),
                                    onClick = { actions.notify(AerixData.addonName(file)) }
                                )
                            }
                            repeat(5 - rowFiles.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddonTile(
    file: File,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val sc = LocalAerixScale.current
    val accent = AerixSkin.ModBadges[(file.name.hashCode().mod(AerixSkin.ModBadges.size))]
    Surface(
        modifier = modifier.height(sc.d(62)),
        shape = RoundedCornerShape(sc.d(7)),
        color = AerixSkin.ChipFill,
        border = BorderStroke(1.dp, AerixSkin.ChipBorder),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(sc.d(6)),
            verticalArrangement = Arrangement.spacedBy(sc.d(3))
        ) {
            Box(
                modifier = Modifier
                    .size(sc.d(20))
                    .clip(RoundedCornerShape(sc.d(5)))
                    .background(accent.copy(alpha = 0.9f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_extension_outlined),
                    contentDescription = null,
                    tint = AerixSkin.GlassStrong,
                    modifier = Modifier.size(sc.d(12))
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = AerixData.addonName(file),
                color = AerixSkin.TextPrimary,
                fontSize = sc.d(9).value.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = AerixData.formatSize(file.length()),
                color = AerixSkin.TextMuted,
                fontSize = sc.d(8).value.sp,
                maxLines = 1
            )
        }
    }
}

/* ------------------------------------------------------------------------- */
/* 07 — Screenshots / Wallpapers                                             */
/* ------------------------------------------------------------------------- */

@Composable
private fun AerixGalleryScreen(currentVersion: Version?, actions: AerixActions) {
    val sc = LocalAerixScale.current
    val screenshots = AerixData.screenshots(currentVersion)

    GlassCard(modifier = Modifier.fillMaxSize()) {
        if (screenshots.isEmpty()) {
            AerixEmptyState(
                text = "You don't have any screenshots",
                iconRes = R.drawable.ic_image_filled
            )
        } else {
            val rows = screenshots.chunked(4)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(sc.d(8)),
                verticalArrangement = Arrangement.spacedBy(sc.d(6))
            ) {
                rows.forEach { rowFiles ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(sc.d(6))
                    ) {
                        rowFiles.forEach { file ->
                            LocalImage(
                                model = rememberLocalImageModel(file),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(sc.d(70))
                                    .clip(RoundedCornerShape(sc.d(6)))
                                    .clickable { actions.openFiles() },
                                contentScale = ContentScale.Crop
                            )
                        }
                        repeat(4 - rowFiles.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------------------------------- */
/* 08 — Discover / store                                                     */
/* ------------------------------------------------------------------------- */

private val storeCategories = listOf(
    "Game versions",
    "Modpacks",
    "Mods",
    "Resource Packs",
    "Saves",
    "Shaders"
)

private val storeItems = listOf(
    Triple("OptiFine Ultra", "1.7M Downloads", 0),
    Triple("Create Mod", "856K Downloads", 1),
    Triple("Furniture Pack", "653K Downloads", 2),
    Triple("Faithful 32x", "336K Downloads", 3),
    Triple("Sodium", "1.2M Downloads", 4),
    Triple("Iris Shaders", "980K Downloads", 5),
    Triple("Distant Horizons", "512K Downloads", 6),
    Triple("Biomes O' Plenty", "744K Downloads", 7)
)

@Composable
private fun AerixStoreScreen(actions: AerixActions) {
    val sc = LocalAerixScale.current
    var query by remember { mutableStateOf("") }
    var category by remember { mutableIntStateOf(1) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(sc.d(7))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(sc.d(8))
        ) {
            AerixSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Search Addons...",
                modifier = Modifier.weight(1f),
                onSubmit = { actions.openStore() }
            )
            AerixChip(
                text = "Open store",
                selected = true,
                iconRes = R.drawable.ic_download,
                onClick = { actions.openStore() }
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(sc.d(6))
        ) {
            storeCategories.forEachIndexed { index, label ->
                AerixChip(
                    text = label,
                    selected = index == category,
                    onClick = { category = index }
                )
            }
        }

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(sc.d(8)),
                verticalArrangement = Arrangement.spacedBy(sc.d(7))
            ) {
                storeItems.chunked(4).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(sc.d(7))
                    ) {
                        rowItems.forEach { (name, downloads, artIndex) ->
                            StoreTile(
                                name = name,
                                downloads = downloads,
                                artIndex = artIndex,
                                modifier = Modifier.weight(1f),
                                onClick = { actions.openStore() }
                            )
                        }
                        repeat(4 - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoreTile(
    name: String,
    downloads: String,
    artIndex: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val sc = LocalAerixScale.current
    val alignments = listOf(
        Alignment.TopStart, Alignment.TopCenter, Alignment.TopEnd, Alignment.CenterStart,
        Alignment.Center, Alignment.CenterEnd, Alignment.BottomStart, Alignment.BottomCenter
    )
    Surface(
        modifier = modifier.height(sc.d(96)),
        shape = RoundedCornerShape(sc.d(8)),
        color = AerixSkin.ChipFill,
        border = BorderStroke(1.dp, AerixSkin.ChipBorder),
        onClick = onClick
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(sc.d(52))
            ) {
                SceneArt(
                    modifier = Modifier.fillMaxSize(),
                    alignment = alignments[artIndex % alignments.size]
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0x99000000))
                            )
                        )
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = sc.d(7), vertical = sc.d(5)),
                verticalArrangement = Arrangement.spacedBy(sc.d(2))
            ) {
                Text(
                    text = name,
                    color = AerixSkin.TextPrimary,
                    fontSize = sc.d(10).value.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(sc.d(4))
                ) {
                    Text(
                        modifier = Modifier.weight(1f),
                        text = downloads,
                        color = AerixSkin.TextMuted,
                        fontSize = sc.d(8.5).value.sp,
                        maxLines = 1
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(sc.d(4)))
                            .background(AerixSkin.Launch)
                            .padding(horizontal = sc.d(5), vertical = sc.d(2))
                    ) {
                        Text(
                            text = "DOWNLOAD",
                            color = AerixSkin.LaunchContent,
                            fontSize = sc.d(7.5).value.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------------------------------- */
/* 11 — Accounts                                                             */
/* ------------------------------------------------------------------------- */

@Composable
private fun AerixAccountsScreen(actions: AerixActions) {
    val sc = LocalAerixScale.current
    val accounts by AccountsManager.accountsFlow.collectAsStateWithLifecycle()
    val currentState by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val current = currentState

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(sc.d(8))
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(sc.d(12)),
                horizontalArrangement = Arrangement.spacedBy(sc.d(12)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (current != null) {
                    PlayerFace(
                        account = current,
                        avatarSize = sc.d(72),
                        modifier = Modifier
                            .size(sc.d(72))
                            .clip(RoundedCornerShape(sc.d(8)))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(sc.d(72))
                            .clip(RoundedCornerShape(sc.d(8)))
                            .background(AerixSkin.ChipFill),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_person_outlined),
                            contentDescription = null,
                            tint = AerixSkin.TextMuted,
                            modifier = Modifier.size(sc.d(30))
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(sc.d(4))
                ) {
                    Text(
                        text = "Current Account",
                        color = AerixSkin.TextMuted,
                        fontSize = sc.d(10.5).value.sp
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(sc.d(8))
                    ) {
                        Text(
                            text = current?.username ?: "No account selected",
                            color = AerixSkin.TextPrimary,
                            fontSize = sc.d(20).value.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (current != null) {
                            AerixStatusPill(text = "Online")
                        }
                    }
                    Surface(
                        onClick = { actions.openAccounts() },
                        shape = RoundedCornerShape(sc.d(5)),
                        color = AerixSkin.Launch
                    ) {
                        Text(
                            modifier = Modifier.padding(horizontal = sc.d(10), vertical = sc.d(5)),
                            text = "Play As ${current?.username ?: "Account"}",
                            color = AerixSkin.LaunchContent,
                            fontSize = sc.d(10.5).value.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                AerixLink(text = "MANAGE ACCOUNTS") { actions.openAccounts() }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(sc.d(120)),
            horizontalArrangement = Arrangement.spacedBy(sc.d(8))
        ) {
            GlassCard(modifier = Modifier.weight(1f)) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(sc.d(8)),
                    verticalArrangement = Arrangement.spacedBy(sc.d(6))
                ) {
                    PanelTitle("Saved Accounts")
                    if (accounts.isEmpty()) {
                        AerixBodyText("No saved accounts yet", fontSize = 10f)
                    } else {
                        val rows = accounts.chunked(4)
                        Column(verticalArrangement = Arrangement.spacedBy(sc.d(6))) {
                            rows.take(1).forEach { rowAccounts ->
                                Row(horizontalArrangement = Arrangement.spacedBy(sc.d(6))) {
                                    rowAccounts.forEach { account ->
                                        Surface(
                                            modifier = Modifier
                                                .width(sc.d(64))
                                                .height(sc.d(72)),
                                            shape = RoundedCornerShape(sc.d(6)),
                                            color = AerixSkin.ChipFill,
                                            border = BorderStroke(1.dp, AerixSkin.ChipBorder),
                                            onClick = { actions.openAccounts() }
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(sc.d(5)),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(sc.d(3))
                                            ) {
                                                PlayerFace(
                                                    account = account,
                                                    avatarSize = sc.d(30),
                                                    modifier = Modifier
                                                        .size(sc.d(30))
                                                        .clip(RoundedCornerShape(sc.d(4)))
                                                )
                                                Text(
                                                    text = account.username,
                                                    color = AerixSkin.TextPrimary,
                                                    fontSize = sc.d(8.5).value.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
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

            Surface(
                modifier = Modifier
                    .width(sc.d(90))
                    .fillMaxHeight(),
                shape = RoundedCornerShape(sc.d(10)),
                color = AerixSkin.ChipFill,
                border = BorderStroke(1.dp, AerixSkin.ChipBorder),
                onClick = { actions.openAccounts() }
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(sc.d(24))
                            .clip(CircleShape)
                            .background(AerixSkin.ChipFill),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_add),
                            contentDescription = null,
                            tint = AerixSkin.TextPrimary,
                            modifier = Modifier.size(sc.d(14))
                        )
                    }
                    Spacer(Modifier.height(sc.d(5)))
                    Text(
                        text = "+Add Account",
                        color = AerixSkin.TextSecondary,
                        fontSize = sc.d(9).value.sp
                    )
                }
            }
        }
    }
}

/* ------------------------------------------------------------------------- */
/* 12 — Wardrobe / Skins                                                     */
/* ------------------------------------------------------------------------- */

@Composable
private fun AerixWardrobeScreen(actions: AerixActions) {
    val sc = LocalAerixScale.current
    val wardrobeAccountState by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val wardrobeAccount = wardrobeAccountState
    var segment by remember { mutableIntStateOf(0) }
    var selectedSlot by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(sc.d(8))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(sc.d(8))
        ) {
            repeat(6) { index ->
                val selected = index == selectedSlot
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    shape = RoundedCornerShape(sc.d(8)),
                    color = if (selected) Color(0x33E9C05A) else AerixSkin.ChipFill,
                    border = BorderStroke(
                        1.dp,
                        if (selected) Color(0x99E9C05A) else AerixSkin.ChipBorder
                    ),
                    onClick = {
                        selectedSlot = index
                        actions.notify("Slot ${index + 1} selected")
                    }
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Text(
                            modifier = Modifier.padding(sc.d(6)),
                            text = "${index + 1}",
                            color = AerixSkin.TextMuted,
                            fontSize = sc.d(10).value.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .fillMaxSize(0.7f),
                            contentAlignment = Alignment.Center
                        ) {
                            if (index == 0 && wardrobeAccount != null) {
                                PlayerFace(
                                    account = wardrobeAccount,
                                    avatarSize = sc.d(90),
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                SceneArt(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(sc.d(6))),
                                    alignment = Alignment.Center,
                                    alpha = 0.85f
                                )
                            }
                        }

                        if (selected) {
                            Text(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = sc.d(5)),
                                text = if (segment == 0) "IN USE" else "EQUIPPED",
                                color = Color(0xFFE9C05A),
                                fontSize = sc.d(8.5).value.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            AerixSegmented(
                options = listOf("Skins", "Capes"),
                selectedIndex = segment,
                onSelect = { segment = it }
            )
        }
    }
}

/* ------------------------------------------------------------------------- */
/* 09 — Multiplayer                                                          */
/* ------------------------------------------------------------------------- */

private val servers = listOf(
    Triple("Vanilla Survival Network", "820 Players | 15 ms", 0),
    Triple("PixelCraft Creative", "820 Players | 15 ms", 1),
    Triple("Kingdom of Blocks", "820 Players | 15 ms", 2),
    Triple("Build Mania", "820 Players | 15 ms", 3),
    Triple("The Deep Core", "820 Players | 15 ms", 4),
    Triple("Classic Craft", "820 Players | 15 ms", 5)
)

@Composable
private fun AerixMultiplayerScreen(actions: AerixActions) {
    val sc = LocalAerixScale.current
    var query by remember { mutableStateOf("") }

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(sc.d(8))
    ) {
        Surface(
            modifier = Modifier
                .width(sc.d(150))
                .fillMaxHeight(),
            shape = RoundedCornerShape(sc.d(10)),
            color = Color(0xCC3F7A3B),
            border = BorderStroke(1.dp, Color(0x553F7A3B)),
            onClick = { actions.openMultiplayer() }
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                SceneArt(
                    modifier = Modifier.fillMaxSize(),
                    alignment = Alignment.Center,
                    alpha = 0.35f
                )
                Text(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(sc.d(10)),
                    text = "HOST A SERVER",
                    color = AerixSkin.TextPrimary,
                    fontSize = sc.d(12.5).value.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(sc.d(7))
        ) {
            AerixSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Enter server address...",
                modifier = Modifier.fillMaxWidth(),
                onSubmit = { actions.openMultiplayer() }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(sc.d(7))
            ) {
                servers.filter { query.isBlank() || it.first.contains(query, true) }
                    .chunked(3)
                    .forEach { rowServers ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(sc.d(7))
                        ) {
                            rowServers.forEach { (name, meta, artIndex) ->
                                ServerCard(
                                    name = name,
                                    meta = meta,
                                    artIndex = artIndex,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    onClick = { actions.openMultiplayer() }
                                )
                            }
                            repeat(3 - rowServers.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
            }
        }
    }
}

@Composable
private fun ServerCard(
    name: String,
    meta: String,
    artIndex: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val sc = LocalAerixScale.current
    val alignments = listOf(
        Alignment.TopStart, Alignment.TopCenter, Alignment.TopEnd,
        Alignment.BottomStart, Alignment.BottomCenter, Alignment.BottomEnd
    )
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(sc.d(8)),
        color = AerixSkin.ChipFill,
        border = BorderStroke(1.dp, AerixSkin.ChipBorder),
        onClick = onClick
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                SceneArt(
                    modifier = Modifier.fillMaxSize(),
                    alignment = alignments[artIndex % alignments.size]
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x99000000))
                    .padding(horizontal = sc.d(7), vertical = sc.d(4)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name,
                        color = AerixSkin.TextPrimary,
                        fontSize = sc.d(9.5).value.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = meta,
                        color = AerixSkin.TextMuted,
                        fontSize = sc.d(8).value.sp,
                        maxLines = 1
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(sc.d(4)))
                        .background(AerixSkin.Launch)
                        .padding(horizontal = sc.d(6), vertical = sc.d(2))
                ) {
                    Text(
                        text = "Join",
                        color = AerixSkin.LaunchContent,
                        fontSize = sc.d(8).value.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/* ------------------------------------------------------------------------- */
/* 10 — Settings, Booster, Controls                                          */
/* ------------------------------------------------------------------------- */

@Composable
private fun AerixSettingsScreen(actions: AerixActions) {
    val sc = LocalAerixScale.current
    val currentState by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val current = currentState

    GlassCard(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(sc.d(8)),
            verticalArrangement = Arrangement.spacedBy(sc.d(4))
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(sc.d(8)),
                color = AerixSkin.ChipFill,
                border = BorderStroke(1.dp, AerixSkin.ChipBorder),
                onClick = { actions.openAccounts() }
            ) {
                Row(
                    modifier = Modifier.padding(sc.d(8)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(sc.d(9))
                ) {
                    if (current != null) {
                        PlayerFace(
                            account = current,
                            avatarSize = sc.d(28),
                            modifier = Modifier
                                .size(sc.d(28))
                                .clip(RoundedCornerShape(sc.d(5)))
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = current?.username ?: "No account",
                            color = AerixSkin.TextPrimary,
                            fontSize = sc.d(12).value.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Edit profile",
                            color = AerixSkin.TextMuted,
                            fontSize = sc.d(9.5).value.sp
                        )
                    }
                    if (current != null) {
                        AerixStatusPill(text = "ONLINE")
                    }
                }
            }

            AerixListRow(
                title = "Renderer",
                subtitle = "Change graphics engine and shader settings",
                iconRes = R.drawable.ic_blur_circular_outlined,
                onClick = { actions.openSettings() }
            )
            AerixListRow(
                title = "Game",
                subtitle = "Game difficulty, perspective, and FOV",
                iconRes = R.drawable.ic_sports_esports_outlined,
                onClick = { actions.openSettings() }
            )
            AerixListRow(
                title = "Control",
                subtitle = "Keyboard shortcuts and touch controls",
                iconRes = R.drawable.ic_touch_app_outlined,
                onClick = { actions.openSettings() }
            )
            AerixListRow(
                title = "Gamepad",
                subtitle = "Configure external controller settings",
                iconRes = R.drawable.ic_videogame_asset_outlined,
                onClick = { actions.openSettings() }
            )
            AerixListRow(
                title = "Launcher",
                subtitle = "Launcher behavior, appearance, and auto-updates",
                iconRes = R.drawable.ic_settings_filled,
                onClick = { actions.openSettings() }
            )
            AerixListRow(
                title = "Java",
                subtitle = "JVM arguments and Java version selection",
                iconRes = R.drawable.ic_java,
                onClick = { actions.openSettings() }
            )
            AerixListRow(
                title = "About",
                subtitle = "App version, legal information, and credits",
                iconRes = R.drawable.ic_info_outlined,
                onClick = { actions.openSettings() }
            )
        }
    }
}

@Composable
private fun AerixControlsScreen(actions: AerixActions) {
    val sc = LocalAerixScale.current
    GlassCard(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(sc.d(8)),
            verticalArrangement = Arrangement.spacedBy(sc.d(4))
        ) {
            AerixListRow(
                title = "Touch Controls",
                subtitle = "Button layout, size and transparency",
                iconRes = R.drawable.ic_touch_app_filled,
                onClick = { actions.openSettings() }
            )
            AerixListRow(
                title = "Control Layouts",
                subtitle = "Import or create custom control layouts",
                iconRes = R.drawable.ic_styler,
                onClick = { actions.openSettings() }
            )
            AerixListRow(
                title = "Mouse & Keyboard",
                subtitle = "Pointer capture and key bindings",
                iconRes = R.drawable.ic_mouse_filled,
                onClick = { actions.openSettings() }
            )
            AerixListRow(
                title = "Gamepad",
                subtitle = "Map controller buttons to game actions",
                iconRes = R.drawable.ic_sports_esports_filled,
                onClick = { actions.openSettings() }
            )
            AerixListRow(
                title = "Quick Actions",
                subtitle = "Swipe gestures and in-game shortcuts",
                iconRes = R.drawable.ic_swipe,
                onClick = { actions.openSettings() }
            )
        }
    }
}

@Composable
private fun AerixBoosterScreen(currentVersion: Version?, actions: AerixActions) {
    val sc = LocalAerixScale.current
    GlassCard(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(sc.d(8)),
            verticalArrangement = Arrangement.spacedBy(sc.d(4))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(sc.d(8))
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_rocket_launch_filled),
                    contentDescription = null,
                    tint = AerixSkin.Launch,
                    modifier = Modifier.size(sc.d(16))
                )
                PanelTitle("Performance Booster")
                Spacer(Modifier.weight(1f))
                AerixStatusPill(text = "OPTIMIZED")
            }

            AerixListRow(
                title = "Memory Allocation",
                subtitle = "Set the RAM given to ${AerixData.versionName(currentVersion)}",
                iconRes = R.drawable.ic_dns_outlined,
                onClick = { currentVersion?.let { actions.openInstanceConfig(it) } ?: actions.openSettings() }
            )
            AerixListRow(
                title = "JVM Arguments",
                subtitle = "Tune garbage collection and flags",
                iconRes = R.drawable.ic_build_outlined,
                onClick = { currentVersion?.let { actions.openInstanceConfig(it) } ?: actions.openSettings() }
            )
            AerixListRow(
                title = "Renderer",
                subtitle = "Switch between Vulkan, Zink and OpenGL",
                iconRes = R.drawable.ic_blur_circular_outlined,
                onClick = { currentVersion?.let { actions.openInstanceConfig(it) } ?: actions.openSettings() }
            )
            AerixListRow(
                title = "Graphics API",
                subtitle = "Choose the API used by the instance",
                iconRes = R.drawable.ic_styler,
                onClick = { currentVersion?.let { actions.openInstanceConfig(it) } ?: actions.openSettings() }
            )
            AerixListRow(
                title = "Integrity Check",
                subtitle = "Skip file verification for faster starts",
                iconRes = R.drawable.ic_restart_alt,
                onClick = { currentVersion?.let { actions.openInstanceConfig(it) } ?: actions.openSettings() }
            )
        }
    }
}

/* ------------------------------------------------------------------------- */
/* 15 — Storage / file manager                                               */
/* ------------------------------------------------------------------------- */

@Composable
private fun AerixStorageScreen(currentVersion: Version?, actions: AerixActions) {
    val sc = LocalAerixScale.current
    val entries = AerixData.storageEntries(currentVersion)

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(sc.d(6))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(sc.d(6))
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = "Home  /  Minecraft  /  Instances  /  saves",
                color = AerixSkin.TextSecondary,
                fontSize = sc.d(10.5).value.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            AerixChip(text = "New Folder", selected = false, iconRes = R.drawable.ic_create_new_folder_filled) {
                actions.openFiles()
            }
            AerixChip(text = "Copy", selected = false, iconRes = R.drawable.ic_content_copy_filled) {
                actions.notify("Select a file first")
            }
            AerixChip(text = "Delete", selected = false, iconRes = R.drawable.ic_delete_outlined) {
                actions.notify("Select a file first")
            }
            AerixChip(text = "Select", selected = false, iconRes = R.drawable.ic_check) {
                actions.openFiles()
            }
        }

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (entries.isEmpty()) {
                AerixEmptyState(
                    text = "This instance folder is empty",
                    iconRes = R.drawable.ic_folder_outlined
                )
            } else {
                val rows = entries.chunked(5)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(sc.d(8)),
                    verticalArrangement = Arrangement.spacedBy(sc.d(6))
                ) {
                    rows.forEach { rowEntries ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(sc.d(6))
                        ) {
                            rowEntries.forEach { entry ->
                                FileTile(
                                    file = entry,
                                    modifier = Modifier.weight(1f),
                                    onClick = { actions.openFiles() }
                                )
                            }
                            repeat(5 - rowEntries.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FileTile(file: File, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val sc = LocalAerixScale.current
    Surface(
        modifier = modifier.height(sc.d(58)),
        shape = RoundedCornerShape(sc.d(7)),
        color = AerixSkin.ChipFill,
        border = BorderStroke(1.dp, AerixSkin.ChipBorder),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(sc.d(6)),
            verticalArrangement = Arrangement.spacedBy(sc.d(3))
        ) {
            Icon(
                painter = painterResource(
                    if (file.isDirectory) R.drawable.ic_folder_filled else R.drawable.ic_description_outlined
                ),
                contentDescription = null,
                tint = if (file.isDirectory) Color(0xFFE9C05A) else AerixSkin.TextSecondary,
                modifier = Modifier.size(sc.d(17))
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = file.name,
                color = AerixSkin.TextPrimary,
                fontSize = sc.d(9).value.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (file.isDirectory) "Folder" else AerixData.formatSize(file.length()),
                color = AerixSkin.TextMuted,
                fontSize = sc.d(8).value.sp,
                maxLines = 1
            )
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Logs                                                                      */
/* ------------------------------------------------------------------------- */

@Composable
private fun AerixLogsScreen(currentVersion: Version?, actions: AerixActions) {
    val sc = LocalAerixScale.current
    val logFile = currentVersion?.getLatestLog()

    GlassCard(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(sc.d(8)),
            verticalArrangement = Arrangement.spacedBy(sc.d(5))
        ) {
            PanelTitle("Game Logs")
            if (logFile == null || !logFile.exists()) {
                AerixEmptyState(
                    text = "No log file yet — start the game once",
                    iconRes = R.drawable.ic_terminal_outlined
                )
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(sc.d(7)),
                    color = AerixSkin.ChipFill,
                    border = BorderStroke(1.dp, AerixSkin.ChipBorder),
                    onClick = { actions.openLogs() }
                ) {
                    Row(
                        modifier = Modifier.padding(sc.d(8)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(sc.d(8))
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_terminal_outlined),
                            contentDescription = null,
                            tint = AerixSkin.Manage,
                            modifier = Modifier.size(sc.d(15))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = logFile.name,
                                color = AerixSkin.TextPrimary,
                                fontSize = sc.d(11.5).value.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${AerixData.formatSize(logFile.length())}  ·  ${AerixData.formatDate(logFile.lastModified())}",
                                color = AerixSkin.TextMuted,
                                fontSize = sc.d(9.5).value.sp
                            )
                        }
                        AerixStatusPill(text = "OPEN")
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------------------------------- */
/* 13 — Instance settings                                                    */
/* ------------------------------------------------------------------------- */

@Composable
private fun AerixVersionSettingsScreen(currentVersion: Version?, actions: AerixActions) {
    val sc = LocalAerixScale.current
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(sc.d(8))
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(sc.d(66))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(sc.d(10)),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(sc.d(10))
            ) {
                VersionIconImage(
                    version = currentVersion,
                    modifier = Modifier
                        .size(sc.d(40))
                        .clip(RoundedCornerShape(sc.d(7)))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = AerixData.versionName(currentVersion),
                        color = AerixSkin.TextPrimary,
                        fontSize = sc.d(14).value.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = AerixData.summary(currentVersion),
                        color = AerixSkin.TextMuted,
                        fontSize = sc.d(10).value.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                AerixLink(text = "FULL SETTINGS") {
                    currentVersion?.let { actions.openInstanceConfig(it) }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(sc.d(8))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(sc.d(8))
            ) {
                ActionTile("Configuration", R.drawable.ic_settings_filled, Modifier.weight(1f)) {
                    currentVersion?.let { actions.openInstanceConfig(it) }
                }
                ActionTile("Modify Version", R.drawable.ic_build_outlined, Modifier.weight(1f)) {
                    actions.openInstances()
                }
                ActionTile("Folders", R.drawable.ic_folder_outlined, Modifier.weight(1f)) {
                    actions.openFiles()
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(sc.d(8))
            ) {
                ActionTile("Logs", R.drawable.ic_terminal_outlined, Modifier.weight(1f)) {
                    actions.openLogs()
                }
                ActionTile("Export", R.drawable.ic_share_filled, Modifier.weight(1f)) {
                    actions.navigate(AerixRoute.EXPORT)
                }
                ActionTile("Delete", R.drawable.ic_delete_outlined, Modifier.weight(1f)) {
                    actions.openInstances()
                }
            }
        }
    }
}

@Composable
private fun ActionTile(
    title: String,
    iconRes: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val sc = LocalAerixScale.current
    Surface(
        modifier = modifier.fillMaxHeight(),
        shape = RoundedCornerShape(sc.d(9)),
        color = AerixSkin.ChipFill,
        border = BorderStroke(1.dp, AerixSkin.ChipBorder),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = AerixSkin.TextPrimary,
                modifier = Modifier.size(sc.d(20))
            )
            Spacer(Modifier.height(sc.d(5)))
            Text(
                text = title,
                color = AerixSkin.TextSecondary,
                fontSize = sc.d(10.5).value.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/* ------------------------------------------------------------------------- */
/* 14 — Export                                                               */
/* ------------------------------------------------------------------------- */

@Composable
private fun AerixExportScreen(currentVersion: Version?, actions: AerixActions) {
    val sc = LocalAerixScale.current
    var packType by remember { mutableIntStateOf(1) }
    val packTypes = listOf("Legacy", "Modrinth", "CurseForge", "MMCIF")

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(sc.d(8))
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(sc.d(52))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = sc.d(10), vertical = sc.d(7)),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(sc.d(10))
            ) {
                Text(
                    text = "SELECT PACK TYPE",
                    color = AerixSkin.TextSecondary,
                    fontSize = sc.d(10.5).value.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.weight(1f))
                packTypes.forEachIndexed { index, label ->
                    AerixChip(
                        text = label,
                        selected = index == packType,
                        onClick = { packType = index }
                    )
                }
            }
        }

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = sc.d(12), vertical = sc.d(10)),
                verticalArrangement = Arrangement.spacedBy(sc.d(7))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(sc.d(6))
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_assignment_filled),
                        contentDescription = null,
                        tint = AerixSkin.TextPrimary,
                        modifier = Modifier.size(sc.d(13))
                    )
                    Text(
                        text = "PACK INFORMATION",
                        color = AerixSkin.TextPrimary,
                        fontSize = sc.d(11).value.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                ExportField("Pack Name", AerixData.versionName(currentVersion))
                ExportField("Pack Version", "1.0.0")
                ExportField("Author", "Aerix Launcher plus")

                Spacer(Modifier.weight(1f))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(sc.d(6)),
                    color = AerixSkin.Launch,
                    onClick = { currentVersion?.let { actions.openExport(it) } }
                ) {
                    Text(
                        modifier = Modifier.padding(vertical = sc.d(8)),
                        text = "CONTINUE / SELECT FILES",
                        color = AerixSkin.LaunchContent,
                        fontSize = sc.d(11).value.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun ExportField(label: String, value: String) {
    val sc = LocalAerixScale.current
    Column(verticalArrangement = Arrangement.spacedBy(sc.d(3))) {
        Text(
            text = label,
            color = AerixSkin.TextSecondary,
            fontSize = sc.d(10).value.sp,
            fontWeight = FontWeight.SemiBold
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(sc.d(5)),
            color = AerixSkin.ChipFill,
            border = BorderStroke(1.dp, AerixSkin.ChipBorder)
        ) {
            Text(
                modifier = Modifier.padding(horizontal = sc.d(8), vertical = sc.d(6)),
                text = value,
                color = AerixSkin.TextPrimary,
                fontSize = sc.d(10.5).value.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
