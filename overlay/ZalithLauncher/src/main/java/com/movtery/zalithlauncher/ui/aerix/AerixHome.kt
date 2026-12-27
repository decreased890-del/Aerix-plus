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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.version.installed.Version
import java.io.File

/** Download store destinations (all seven upstream download screens). */
enum class AerixDownloadPage(val label: String, val caption: String) {
    GAME("Game versions", "Install a fresh Minecraft version"),
    MODPACK("Modpacks", "Curated packs that install in one tap"),
    MOD("Mods", "Thousands of mods for every loader"),
    RESOURCE_PACK("Resource packs", "Textures for blocks, items and UI"),
    SAVES("Worlds", "Adventure and survival maps"),
    SHADERS("Shaders", "Lighting packs and depth effects"),
    FAVORITES("Favourites", "Everything you bookmarked")
}

/** Launcher settings destinations. */
enum class AerixSettingsPage(val label: String, val caption: String) {
    RENDERER("Renderer", "Rendering engine and driver"),
    GAME("Game", "Memory, resolution, JVM arguments"),
    CONTROL("Controls", "On screen controls and layout"),
    GAMEPAD("Gamepad", "Controller mapping"),
    LAUNCHER("Launcher", "Theme, language, downloads"),
    JAVA("Java runtime", "Manage installed runtimes"),
    CONTROL_MANAGER("Control layouts", "Import and organise layouts"),
    ABOUT("About", "Version, credits and licences")
}

/** Per-instance screens. */
enum class AerixVersionPage(val label: String, val caption: String) {
    OVERVIEW("Overview", "Everything about this instance"),
    CONFIG("Instance settings", "Java, memory and launch options"),
    MODIFY("Modify version", "Change loader or Minecraft version"),
    MODS("Mods", "Installed mod jars"),
    SAVES("Worlds", "Saved worlds"),
    PACKS("Resource packs", "Installed texture packs"),
    SHADERS("Shaders", "Installed shader packs"),
    SCREENSHOTS("Screenshots", "Captured in game"),
    SERVERS("Servers", "Saved multiplayer entries"),
    EXPORT("Export as modpack", "Package this instance")
}

/** Everything the shell can ask the host screen to do. */
class AerixActions(
    val launch: (Version) -> Unit,
    val select: (Version) -> Unit,
    val openDownloadPage: (AerixDownloadPage) -> Unit,
    val openAccountsUpstream: () -> Unit,
    val openSettingsPage: (AerixSettingsPage) -> Unit,
    val openVersionsUpstream: () -> Unit,
    val openVersionPage: (Version, AerixVersionPage) -> Unit,
    val openLogView: () -> Unit,
    val openWeb: (String) -> Unit,
    val openFolder: (File) -> Unit,
    val openFiles: () -> Unit,
    val playServer: (String) -> Unit,
    val notify: (String) -> Unit
)

@Composable
fun AerixHome(
    versions: List<Version>,
    currentVersion: Version?,
    actions: AerixActions,
    onOpenTab: (AerixRoute) -> Unit
) {
    val palette = LocalAerixPalette.current
    val sound = LocalAerixSound.current
    var pickerOpen by remember { mutableStateOf(false) }

    var addSheet by remember { mutableStateOf(false) }
    val editing = AerixSession.editing

    Box(modifier = Modifier.fillMaxSize()) {
        AerixBackdrop(version = currentVersion) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                DashboardWidgets(
                    versions = versions,
                    onOpenRoute = onOpenTab,
                    onSelectVersion = { version -> actions.select(version) },
                    containerWidth = maxWidth,
                    containerHeight = maxHeight
                )

                if (!editing) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 20.dp, top = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (AerixSession.showWordmark) {
                            GlassChip(text = "AERIX")
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GlassChip(
                                text = "Backgrounds",
                                iconRes = R.drawable.aerix_ic_layers,
                                onClick = { onOpenTab(AerixRoute.BACKGROUNDS) }
                            )
                            GlassChip(
                                text = "Edit",
                                iconRes = R.drawable.aerix_ic_tune,
                                onClick = { AerixSession.toggleEditing() }
                            )
                        }
                    }

                    if (AerixSession.showRail) {
                        AerixRail(
                            selected = AerixRoute.HOME,
                            onSelect = onOpenTab,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 20.dp, bottom = 18.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 20.dp, bottom = 18.dp),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (AerixSession.showVersionChip) GlassCapsule(
                            text = currentVersion?.getVersionName() ?: "Choose version",
                            modifier = Modifier.width(252.dp),
                            leading = {
                                if (currentVersion != null) {
                                    VersionLogo(version = currentVersion, size = 26.dp)
                                }
                            },
                            iconRes = if (currentVersion == null) R.drawable.aerix_ic_layers else null,
                            trailingArrow = true,
                            onClick = { pickerOpen = true }
                        )

                        if (AerixSession.showPlay) GlassCapsule(
                            text = "Play",
                            modifier = Modifier.width(252.dp),
                            primary = true,
                            // Always tappable: with no instance it opens the picker instead of
                            // swallowing the tap on a disabled button.
                            enabled = true,
                            leading = { PlayGlyph(size = 16.dp, color = palette.onPrimary) },
                            onClick = {
                                val target = currentVersion
                                if (target != null) {
                                    sound?.launch()
                                    actions.launch(target)
                                } else {
                                    pickerOpen = true
                                }
                            }
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DashboardEditRail(onAddClick = { addSheet = true })
                        Text(
                            text = "Drag a widget to move it · tap it for size, media and colours",
                            color = palette.textMuted,
                            fontSize = 10.sp
                        )
                    }

                    DashboardWidgetOptions(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 18.dp)
                    )

                    // Declared after the options bar so it is drawn on top of it: the glass bar used to
                    // swallow the tap, which made "Done" look dead.
                    GlassCapsule(
                        text = "Done",
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 20.dp, bottom = 128.dp),
                        primary = true,
                        onClick = { AerixSession.toggleEditing() }
                    )
                }
            }
        }
    }

    if (addSheet) {
        DashboardAddSheet(
            versions = versions,
            onDismiss = { addSheet = false }
        )
    }

    if (pickerOpen) {
        InstancePickerDialog(
            versions = versions,
            current = currentVersion,
            onSelect = { version ->
                actions.select(version)
                pickerOpen = false
            },
            onNewInstance = {
                pickerOpen = false
                actions.openVersionsUpstream()
            },
            onDismiss = { pickerOpen = false }
        )
    }
}

@Composable
fun InstancePickerDialog(
    versions: List<Version>,
    current: Version?,
    onSelect: (Version) -> Unit,
    onNewInstance: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalAerixPalette.current
    Dialog(onDismissRequest = onDismiss) {
        GlassPanel(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(min = 220.dp, max = 420.dp),
            shape = RoundedCornerShape(30.dp),
            strong = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Choose instance",
                        color = palette.text,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = "Close",
                            tint = palette.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (versions.isEmpty()) {
                    Text(
                        text = "No instances yet — create one to start playing.",
                        color = palette.textMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 18.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(versions) { version ->
                            PickerRow(
                                version = version,
                                selected = current != null &&
                                    version.getVersionName() == current.getVersionName(),
                                onClick = { onSelect(version) }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassCapsule(
                        text = "New instance",
                        iconRes = R.drawable.aerix_ic_store,
                        onClick = onNewInstance
                    )
                    Spacer(Modifier.weight(1f))
                    GlassCapsule(
                        text = "Done",
                        primary = true,
                        onClick = onDismiss
                    )
                }
            }
        }
    }
}

@Composable
private fun PickerRow(
    version: Version,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalAerixPalette.current
    GlassRow(
        modifier = Modifier.fillMaxWidth(),
        title = version.getVersionName(),
        caption = AerixData.loadedText(version),
        leading = { VersionLogo(version = version, size = 38.dp) },
        trailing = {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) {
                            Brush.verticalGradient(listOf(palette.primary, palette.primaryAlt))
                        } else {
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.04f))
                            )
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Text(text = "✓", color = palette.onPrimary, fontSize = 11.sp)
                }
            }
        },
        onClick = onClick
    )
}
