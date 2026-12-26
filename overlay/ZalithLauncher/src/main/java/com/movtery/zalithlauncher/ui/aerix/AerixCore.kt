/*
 * Zalith Launcher 2 — Aerix Launcher plus (reference-matched shell)
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.ui.aerix

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionIconImage
import com.movtery.zalithlauncher.ui.theme.AerixSkin

/**
 * The reference layout is authored on a 910 x 505 canvas. Every dimension used by
 * the Aerix shell is expressed in those design units and multiplied by the scale
 * factor reported by [LocalAerixScale], so the composition keeps its exact
 * proportions on any phone or tablet.
 */
@Immutable
class AerixScale(val factor: Float) {
    fun d(value: Number): Dp = (value.toFloat() * factor).dp
}

val LocalAerixScale = staticCompositionLocalOf { AerixScale(1f) }

/** All destinations that the Aerix shell can show. */
enum class AerixRoute(val label: String) {
    SPLASH("Splash"),
    HOME("Home"),
    DISCOVER("Discover"),
    INSTANCES("Instances"),
    WORLDS("Worlds"),
    BOOSTER("Booster"),
    SKINS("Skins"),
    INVENTORY("Inventory"),
    CONTROLS("Controls"),
    WALLPAPERS("Wallpapers"),
    RUST("Rust"),
    STORAGE("Storage"),
    LOGS("Logs"),
    SETTINGS("Settings"),
    MODS("Mods"),
    RESOURCE_PACKS("Resource Packs"),
    SHADERS("Shader Packs"),
    SCREENSHOTS("Screenshots"),
    ACCOUNTS("Accounts"),
    MULTIPLAYER("Multiplayer"),
    VERSION_SETTINGS("Instance Settings"),
    EXPORT("Export")
}

/** Bottom navigation order, exactly as the reference shell renders it. */
val AerixTabRoutes: List<AerixRoute> = listOf(
    AerixRoute.HOME,
    AerixRoute.DISCOVER,
    AerixRoute.INSTANCES,
    AerixRoute.WORLDS,
    AerixRoute.BOOSTER,
    AerixRoute.SKINS,
    AerixRoute.INVENTORY,
    AerixRoute.CONTROLS,
    AerixRoute.WALLPAPERS,
    AerixRoute.RUST,
    AerixRoute.STORAGE,
    AerixRoute.LOGS,
    AerixRoute.SETTINGS
)

/** Maps a detail screen back onto the tab that owns it. */
fun primaryTab(route: AerixRoute): AerixRoute = when (route) {
    AerixRoute.MODS, AerixRoute.RESOURCE_PACKS, AerixRoute.SHADERS -> AerixRoute.INVENTORY
    AerixRoute.SCREENSHOTS -> AerixRoute.WALLPAPERS
    AerixRoute.ACCOUNTS -> AerixRoute.SKINS
    AerixRoute.MULTIPLAYER -> AerixRoute.DISCOVER
    AerixRoute.VERSION_SETTINGS, AerixRoute.EXPORT -> AerixRoute.INSTANCES
    else -> route
}

/** Process-wide flag so the start gate only appears on a cold launch. */
object AerixSession {
    var splashShown: Boolean = false
}

@DrawableRes
fun tabIcon(route: AerixRoute): Int = when (route) {
    AerixRoute.HOME -> R.drawable.ic_home_filled
    AerixRoute.DISCOVER -> R.drawable.aerix_ic_compass
    AerixRoute.INSTANCES -> R.drawable.aerix_ic_instances
    AerixRoute.WORLDS -> R.drawable.ic_public
    AerixRoute.BOOSTER -> R.drawable.ic_rocket_launch_filled
    AerixRoute.SKINS -> R.drawable.aerix_ic_palette
    AerixRoute.INVENTORY -> R.drawable.aerix_ic_inventory
    AerixRoute.CONTROLS -> R.drawable.ic_sports_esports_filled
    AerixRoute.WALLPAPERS -> R.drawable.ic_image_filled
    AerixRoute.RUST -> R.drawable.aerix_ic_tent
    AerixRoute.STORAGE -> R.drawable.ic_archive_filled
    AerixRoute.LOGS -> R.drawable.aerix_ic_logs
    else -> R.drawable.ic_settings_filled
}

/** Navigation + data callbacks handed to every Aerix screen. */
@Immutable
class AerixActions(
    val launch: (Version?) -> Unit,
    val selectVersion: (Version) -> Unit,
    val openInstances: () -> Unit,
    val openStore: () -> Unit,
    val openAccounts: () -> Unit,
    val openMultiplayer: () -> Unit,
    val openSettings: () -> Unit,
    val openFiles: () -> Unit,
    val openLogs: () -> Unit,
    val openExport: (Version) -> Unit,
    val openInstanceConfig: (Version) -> Unit,
    val navigate: (AerixRoute) -> Unit,
    val switchTab: (AerixRoute) -> Unit,
    val back: () -> Unit,
    val notify: (String) -> Unit
)

/** Full-bleed Minecraft scene with the reference's bottom-weighted dark scrim. */
@Composable
fun AerixBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier) {
        Image(
            painter = painterResource(R.drawable.aerix_scene),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color(0x66060A05),
                        0.45f to Color(0x3D060A05),
                        1f to Color(0x8C060A05)
                    )
                )
        )
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(LocalAerixScale.current.d(10)),
    color: Color = AerixSkin.Glass,
    borderColor: Color = AerixSkin.GlassBorder,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = color,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(content = content)
    }
}

/** Frosted chip with a leading glyph, label and value (header metadata row). */
@Composable
fun AerixMetaChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null
) {
    val sc = LocalAerixScale.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(sc.d(7))
    ) {
        icon?.invoke()
        Column(verticalArrangement = Arrangement.spacedBy(sc.d(1))) {
            Text(
                text = label,
                color = AerixSkin.TextMuted,
                fontSize = sc.d(11.5).value.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 1
            )
            Text(
                text = value,
                color = AerixSkin.TextPrimary,
                fontSize = sc.d(11.5).value.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Teal "MANAGE ..." action link used by the dashboard cards. */
@Composable
fun AerixLink(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val sc = LocalAerixScale.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(sc.d(4)))
            .clickable(onClick = onClick)
            .padding(vertical = sc.d(2))
    ) {
        Text(
            text = text,
            color = AerixSkin.Manage,
            fontSize = sc.d(11.5).value.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.4.sp,
            maxLines = 1
        )
    }
}

/** Card heading: icon + title + em dash, exactly like "Mods —". */
@Composable
fun AerixCardTitle(
    title: String,
    @DrawableRes iconRes: Int,
    modifier: Modifier = Modifier
) {
    val sc = LocalAerixScale.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(sc.d(8))
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = AerixSkin.TextPrimary,
            modifier = Modifier.size(sc.d(15))
        )
        Text(
            text = "$title —",
            color = AerixSkin.TextPrimary,
            fontSize = sc.d(15).value.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun AerixBodyText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = AerixSkin.TextSecondary,
    fontSize: Float = 12.5f,
    maxLines: Int = 2,
    fontWeight: FontWeight = FontWeight.Normal
) {
    val sc = LocalAerixScale.current
    Text(
        modifier = modifier,
        text = text,
        color = color,
        fontSize = sc.d(fontSize).value.sp,
        fontWeight = fontWeight,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
fun AerixSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onSubmit: () -> Unit = {}
) {
    val sc = LocalAerixScale.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(sc.d(8)),
        color = AerixSkin.ChipFill,
        border = BorderStroke(1.dp, AerixSkin.GlassBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = sc.d(12), vertical = sc.d(8)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(sc.d(8))
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_search),
                contentDescription = null,
                tint = AerixSkin.TextMuted,
                modifier = Modifier.size(sc.d(14))
            )
            androidx.compose.foundation.text.BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = AerixSkin.TextPrimary,
                    fontSize = sc.d(12).value.sp
                ),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = AerixSkin.TextMuted,
                            fontSize = sc.d(12).value.sp,
                            maxLines = 1
                        )
                    }
                    inner()
                }
            )
            if (value.isNotEmpty()) {
                Icon(
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = null,
                    tint = AerixSkin.TextMuted,
                    modifier = Modifier
                        .size(sc.d(14))
                        .clip(CircleShape)
                        .clickable {
                            onValueChange("")
                            onSubmit()
                        }
                )
            }
        }
    }
}

/** Small rounded chip used by the store / wardrobe category rows. */
@Composable
fun AerixChip(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int? = null,
    onClick: () -> Unit
) {
    val sc = LocalAerixScale.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(sc.d(7)),
        color = if (selected) AerixSkin.BottomItemSelected else AerixSkin.ChipFill,
        border = BorderStroke(
            1.dp,
            if (selected) AerixSkin.BottomItemSelectedBorder else AerixSkin.ChipBorder
        ),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(horizontal = sc.d(10), vertical = sc.d(6)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(sc.d(6))
        ) {
            if (iconRes != null) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = if (selected) AerixSkin.TextPrimary else AerixSkin.TextMuted,
                    modifier = Modifier.size(sc.d(13))
                )
            }
            Text(
                text = text,
                color = if (selected) AerixSkin.TextPrimary else AerixSkin.TextMuted,
                fontSize = sc.d(11.5).value.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

/** Two or three way segment control (Skins / Capes, addon categories). */
@Composable
fun AerixSegmented(
    options: List<String>,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
    onSelect: (Int) -> Unit
) {
    val sc = LocalAerixScale.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(sc.d(9)),
        color = AerixSkin.ChipFill,
        border = BorderStroke(1.dp, AerixSkin.ChipBorder)
    ) {
        Row(modifier = Modifier.padding(sc.d(3))) {
            options.forEachIndexed { index, option ->
                val isSelected = index == selectedIndex
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(sc.d(7)))
                        .background(if (isSelected) AerixSkin.BottomItemSelected else Color.Transparent)
                        .clickable { onSelect(index) }
                        .padding(horizontal = sc.d(16), vertical = sc.d(5)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = option,
                        color = if (isSelected) AerixSkin.TextPrimary else AerixSkin.TextMuted,
                        fontSize = sc.d(11.5).value.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

/** Sectioned list row used by Settings / Controls / Booster. */
@Composable
fun AerixListRow(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val sc = LocalAerixScale.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(sc.d(8)))
            .clickable(onClick = onClick)
            .padding(horizontal = sc.d(10), vertical = sc.d(8)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(sc.d(10))
    ) {
        Box(
            modifier = Modifier
                .size(sc.d(30))
                .clip(RoundedCornerShape(sc.d(8)))
                .background(Color(0x33FFFFFF)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = AerixSkin.TextPrimary,
                modifier = Modifier.size(sc.d(16))
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(sc.d(1))
        ) {
            Text(
                text = title,
                color = AerixSkin.TextPrimary,
                fontSize = sc.d(12.5).value.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                color = AerixSkin.TextMuted,
                fontSize = sc.d(10.5).value.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_arrow_right_rounded),
            contentDescription = null,
            tint = AerixSkin.TextMuted,
            modifier = Modifier.size(sc.d(14))
        )
    }
}

/** Small status pill ("Ready to Play", "Updates Available", "Online"). */
@Composable
fun AerixStatusPill(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = AerixSkin.Manage
) {
    val sc = LocalAerixScale.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(sc.d(5)),
        color = color.copy(alpha = 0.22f)
    ) {
        Text(
            modifier = Modifier.padding(horizontal = sc.d(6), vertical = sc.d(3)),
            text = text,
            color = color,
            fontSize = sc.d(9.5).value.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

/** Reference header: instance title, metadata chips, versions column and LAUNCH. */
@Composable
fun AerixHeader(
    title: String,
    minecraft: String,
    loaderLabel: String,
    loaderVersion: String,
    playtime: String,
    lastPlayed: String,
    versionsValue: String,
    currentVersion: Version?,
    versions: List<Version>,
    modifier: Modifier = Modifier,
    onLaunch: (Version?) -> Unit,
    onVersionsMenu: () -> Unit
) {
    val sc = LocalAerixScale.current
    var menuExpanded by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                modifier = Modifier.weight(1f, fill = false),
                text = title,
                color = AerixSkin.TextPrimary,
                fontSize = sc.d(25).value.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.width(sc.d(12)))

            // Versions column
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(sc.d(7))
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_assignment_filled),
                    contentDescription = null,
                    tint = AerixSkin.TextSecondary,
                    modifier = Modifier.size(sc.d(14))
                )
                Column(verticalArrangement = Arrangement.spacedBy(sc.d(1))) {
                    Text(
                        text = "Versions",
                        color = AerixSkin.TextSecondary,
                        fontSize = sc.d(10.5).value.sp,
                        maxLines = 1
                    )
                    Text(
                        text = versionsValue,
                        color = AerixSkin.TextPrimary,
                        fontSize = sc.d(10.5).value.sp,
                        maxLines = 1
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // LAUNCH split button
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    onClick = { onLaunch(currentVersion) },
                    shape = RoundedCornerShape(
                        topStart = sc.d(6),
                        bottomStart = sc.d(6),
                        topEnd = sc.d(2),
                        bottomEnd = sc.d(2)
                    ),
                    color = AerixSkin.Launch
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = sc.d(22),
                            vertical = sc.d(9)
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(sc.d(8))
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_play_arrow_filled),
                            contentDescription = null,
                            tint = AerixSkin.LaunchContent,
                            modifier = Modifier.size(sc.d(13))
                        )
                        Text(
                            text = "LAUNCH",
                            color = AerixSkin.LaunchContent,
                            fontSize = sc.d(13.5).value.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.3.sp
                        )
                    }
                }

                Spacer(Modifier.width(sc.d(3)))

                Box {
                    Surface(
                        onClick = { menuExpanded = true },
                        shape = RoundedCornerShape(
                            topStart = sc.d(2),
                            bottomStart = sc.d(2),
                            topEnd = sc.d(6),
                            bottomEnd = sc.d(6)
                        ),
                        color = AerixSkin.Launch
                    ) {
                        Box(
                            modifier = Modifier.padding(
                                horizontal = sc.d(5),
                                vertical = sc.d(9)
                            )
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_keyboard_arrow_down),
                                contentDescription = "Select version",
                                tint = AerixSkin.LaunchContent,
                                modifier = Modifier.size(sc.d(13))
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        if (versions.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("No instances installed") },
                                onClick = {
                                    menuExpanded = false
                                    onVersionsMenu()
                                }
                            )
                        } else {
                            versions.forEach { version ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = version.getVersionName(),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onLaunch(version)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(sc.d(12)))

        // Metadata row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(sc.d(18))
        ) {
            AerixMetaChip(
                label = "Minecraft",
                value = minecraft,
                icon = {
                    Image(
                        painter = painterResource(R.drawable.img_minecraft),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(sc.d(22))
                    )
                }
            )

            Box(
                modifier = Modifier
                    .height(sc.d(26))
                    .width(1.dp)
                    .background(AerixSkin.Divider)
            )

            AerixMetaChip(
                label = loaderLabel,
                value = loaderVersion,
                icon = {
                    Box(
                        modifier = Modifier.size(sc.d(22)),
                        contentAlignment = Alignment.Center
                    ) {
                        VersionIconImage(
                            version = currentVersion,
                            modifier = Modifier
                                .size(sc.d(20))
                                .clip(RoundedCornerShape(sc.d(4)))
                        )
                    }
                }
            )

            Box(
                modifier = Modifier
                    .height(sc.d(26))
                    .width(1.dp)
                    .background(AerixSkin.Divider)
            )

            AerixMetaChip(
                label = "Playtime",
                value = playtime,
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_schedule_outlined),
                        contentDescription = null,
                        tint = AerixSkin.MetaIcon,
                        modifier = Modifier.size(sc.d(17))
                    )
                }
            )

            Box(
                modifier = Modifier
                    .height(sc.d(26))
                    .width(1.dp)
                    .background(AerixSkin.Divider)
            )

            AerixMetaChip(
                label = "Last Played",
                value = lastPlayed,
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_autorenew),
                        contentDescription = null,
                        tint = AerixSkin.MetaIcon,
                        modifier = Modifier.size(sc.d(17))
                    )
                }
            )
        }
    }
}

/** Narrow vertical instance rail on the far left of the reference shell. */
@Composable
fun AerixSideRail(
    versions: List<Version>,
    currentVersion: Version?,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onOpenInstances: () -> Unit,
    onSelectVersion: (Version) -> Unit,
    onOpenScreenshots: () -> Unit
) {
    val sc = LocalAerixScale.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(sc.d(18)),
        color = AerixSkin.RailFill,
        border = BorderStroke(1.dp, AerixSkin.RailBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = sc.d(8)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            RailGlyphButton(
                iconRes = R.drawable.ic_arrow_left_rounded,
                size = 15f,
                contentDescription = "Back",
                onClick = onBack
            )

            Spacer(Modifier.height(sc.d(4)))

            RailGlyphButton(
                iconRes = R.drawable.ic_keyboard_arrow_up,
                size = 15f,
                contentDescription = "Instances",
                onClick = onOpenInstances
            )

            Spacer(Modifier.height(sc.d(6)))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(sc.d(7))
            ) {
                versions.take(6).forEach { version ->
                    val selected = version.getVersionName() == currentVersion?.getVersionName()
                    Surface(
                        onClick = { onSelectVersion(version) },
                        modifier = Modifier.size(sc.d(30)),
                        shape = CircleShape,
                        color = if (selected) Color(0xFF5A4B22) else Color(0x33FFFFFF),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) Color(0xFFE9C05A) else AerixSkin.RailItem
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            VersionIconImage(
                                version = version,
                                modifier = Modifier
                                    .size(sc.d(22))
                                    .clip(CircleShape)
                            )
                        }
                    }
                }

                if (versions.isEmpty()) {
                    Surface(
                        onClick = onOpenInstances,
                        modifier = Modifier.size(sc.d(30)),
                        shape = CircleShape,
                        color = Color(0x33FFFFFF),
                        border = BorderStroke(1.dp, AerixSkin.RailItem)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(R.drawable.ic_add),
                                contentDescription = "Add instance",
                                tint = AerixSkin.TextPrimary,
                                modifier = Modifier.size(sc.d(14))
                            )
                        }
                    }
                }
            }

            RailGlyphButton(
                iconRes = R.drawable.ic_star_filled,
                size = 15f,
                contentDescription = "Favourites",
                onClick = onOpenInstances
            )

            Spacer(Modifier.height(sc.d(6)))

            RailGlyphButton(
                iconRes = R.drawable.ic_image_outlined,
                size = 15f,
                contentDescription = "Screenshots",
                onClick = onOpenScreenshots
            )
        }
    }
}

private const val levelRailSlots = 5

@Composable
private fun RailGlyphButton(
    @DrawableRes iconRes: Int,
    size: Float,
    contentDescription: String,
    onClick: () -> Unit
) {
    val sc = LocalAerixScale.current
    Box(
        modifier = Modifier
            .size(sc.d(26))
            .clip(RoundedCornerShape(sc.d(7)))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = AerixSkin.TextSecondary,
            modifier = Modifier.size(sc.d(size))
        )
    }
}

/** Floating bottom navigation pill with the thirteen reference tabs. */
@Composable
fun AerixBottomBar(
    selected: AerixRoute,
    modifier: Modifier = Modifier,
    onSelect: (AerixRoute) -> Unit
) {
    val sc = LocalAerixScale.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(sc.d(22)),
        color = AerixSkin.BottomFill,
        border = BorderStroke(1.dp, AerixSkin.BottomBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = sc.d(8), vertical = sc.d(5)),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AerixTabRoutes.forEach { route ->
                val isSelected = route == selected
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(sc.d(8)))
                        .background(
                            if (isSelected) AerixSkin.BottomItemSelected else Color.Transparent
                        )
                        .clickable { onSelect(route) }
                        .padding(horizontal = sc.d(7), vertical = sc.d(4)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(sc.d(3))
                ) {
                    Icon(
                        painter = painterResource(tabIcon(route)),
                        contentDescription = route.label,
                        tint = if (isSelected) AerixSkin.TextPrimary else AerixSkin.TextMuted,
                        modifier = Modifier.size(sc.d(16))
                    )
                    Text(
                        text = route.label,
                        color = if (isSelected) AerixSkin.TextPrimary else AerixSkin.TextMuted,
                        fontSize = sc.d(8.5).value.sp,
                        fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/** Splash / start gate from the reference screen set. */
@Composable
fun AerixSplash(
    modifier: Modifier = Modifier,
    onStart: () -> Unit
) {
    val sc = LocalAerixScale.current
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(sc.d(6))
        ) {
            Image(
                painter = painterResource(R.drawable.aerix_logo_badge),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(sc.d(64))
            )
            Text(
                text = "AERIX LAUNCHER",
                color = AerixSkin.TextPrimary,
                fontSize = sc.d(20).value.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
            Text(
                text = "Your Premium Gateway to Enhanced Play",
                color = AerixSkin.TextSecondary,
                fontSize = sc.d(11).value.sp
            )

            Spacer(Modifier.height(sc.d(10)))

            Surface(
                onClick = onStart,
                shape = RoundedCornerShape(sc.d(6)),
                color = AerixSkin.Launch
            ) {
                Text(
                    modifier = Modifier.padding(horizontal = sc.d(34), vertical = sc.d(8)),
                    text = "START",
                    color = AerixSkin.LaunchContent,
                    fontSize = sc.d(13).value.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )
            }

            Spacer(Modifier.height(sc.d(4)))

            Text(
                text = "Checking Core Systems...  v1.01",
                color = AerixSkin.TextMuted,
                fontSize = sc.d(9.5).value.sp
            )
        }
    }
}

/** Shared empty placeholder used by the gallery style screens. */
@Composable
fun AerixEmptyState(
    text: String,
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int = R.drawable.ic_image_filled
) {
    val sc = LocalAerixScale.current
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(sc.d(8))
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = AerixSkin.TextSecondary,
                modifier = Modifier.size(sc.d(15))
            )
            Text(
                text = text,
                color = AerixSkin.TextSecondary,
                fontSize = sc.d(12).value.sp
            )
        }
    }
}
