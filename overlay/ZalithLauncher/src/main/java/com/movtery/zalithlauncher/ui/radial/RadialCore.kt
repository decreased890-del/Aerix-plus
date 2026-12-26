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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.ui.components.LocalImage
import com.movtery.zalithlauncher.ui.components.rememberLocalImageModel
import com.movtery.zalithlauncher.ui.screens.content.elements.PlayerFace
import java.io.File
import kotlinx.coroutines.delay

/* ------------------------------------------------------------------------- */
/* Routes and actions                                                        */
/* ------------------------------------------------------------------------- */

enum class RadialRoute(val title: String, val subtitle: String) {
    SPLASH("", ""),
    HOME("Play Minecraft", "CHOOSE AN INSTANCE"),
    MODS("Mods", "EXPAND YOUR WORLD"),
    PACKS("Resource packs", "CHANGE THE LOOK"),
    WORLDS("Worlds", "YOUR ADVENTURES AWAIT"),
    SCREENSHOTS("Screenshots", "YOUR MINECRAFT MOMENTS"),
    DISCOVER("Discover", "FIND SOMETHING NEW"),
    WARDROBE("Wardrobe", "SKINS, CAPES, YOUR STYLE"),
    MULTIPLAYER("Multiplayer", "PLAY TOGETHER"),
    SETTINGS("Settings", "MAKE IT YOURS"),
    STORAGE("Storage", "KNOW YOUR SPACE"),
    INSTANCE("Instance", "CONFIGURE THIS WORLD"),
    LOGS("Logs", "LATEST SESSION")
}

data class RadialActions(
    val launch: (Version?) -> Unit,
    val select: (Version) -> Unit,
    val navigate: (RadialRoute) -> Unit,
    val back: () -> Unit,
    val openDownload: () -> Unit,
    val openVersions: () -> Unit,
    val openAccounts: () -> Unit,
    val openMultiplayer: () -> Unit,
    val openSettings: () -> Unit,
    val openLogView: () -> Unit,
    val openInstanceSettings: (Version) -> Unit,
    val openExport: (Version) -> Unit,
    val openFolder: (File) -> Unit,
    val openFiles: () -> Unit,
    val playServer: (String) -> Unit,
    val notify: (String) -> Unit
)

object RadialSession {
    var splashShown: Boolean = false
    var soundEnabled: Boolean = true
    var motionEnabled: Boolean = true
}

/** Which dock entry is lit for a given page. */
fun primaryDock(route: RadialRoute): RadialRoute = when (route) {
    RadialRoute.MODS, RadialRoute.PACKS -> RadialRoute.MODS
    RadialRoute.WORLDS, RadialRoute.SCREENSHOTS -> RadialRoute.WORLDS
    RadialRoute.DISCOVER -> RadialRoute.DISCOVER
    RadialRoute.SETTINGS, RadialRoute.STORAGE, RadialRoute.LOGS, RadialRoute.INSTANCE -> RadialRoute.SETTINGS
    else -> RadialRoute.HOME
}

/* ------------------------------------------------------------------------- */
/* Background, chrome                                                        */
/* ------------------------------------------------------------------------- */

@Composable
fun RadialBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(listOf(RadialPalette.FieldTop, RadialPalette.FieldBottom))
        )
    ) {
        Image(
            painter = painterResource(R.drawable.radial_field),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.9f
        )
        content()
    }
}

@Composable
fun RadialWordmark(modifier: Modifier = Modifier) {
    val sc = LocalRadialScale.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(sc.d(6))
    ) {
        Icon(
            painter = painterResource(R.drawable.radial_ic_block),
            contentDescription = null,
            tint = RadialPalette.EmeraldLight,
            modifier = Modifier.size(sc.d(20))
        )
        Column {
            Text(
                text = "AERIX",
                color = RadialPalette.TextSecondary,
                fontSize = sc.d(11).value.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.6.sp
            )
            Text(
                text = "LAUNCHER PLUS",
                color = RadialPalette.TextTertiary,
                fontSize = sc.d(7).value.sp,
                letterSpacing = 2.sp
            )
        }
    }
}

@Composable
fun RadialBackCircle(onClick: () -> Unit, size: Dp = 34.dp) {
    RadialCircle(
        size = size,
        container = RadialPalette.Panel,
        border = RadialPalette.PanelBorder,
        onClick = onClick
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_arrow_back),
            contentDescription = null,
            tint = RadialPalette.TextPrimary,
            modifier = Modifier.size(size * 0.44f)
        )
    }
}

@Composable
fun RadialTopBar(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    trailing: @Composable RowScope.() -> Unit = {}
) {
    val sc = LocalRadialScale.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(sc.d(10))
    ) {
        if (onBack != null) {
            RadialBackCircle(onClick = onBack, size = sc.d(36))
        }
        Column(modifier = Modifier.weight(1f, fill = false)) {
            Text(
                text = title,
                color = RadialPalette.TextPrimary,
                fontSize = sc.d(24).value.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.6).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    color = RadialPalette.TextSecondary,
                    fontSize = sc.d(8.5).value.sp,
                    letterSpacing = 1.8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.weight(1f))
        trailing()
    }
}

/* ------------------------------------------------------------------------- */
/* Surfaces and buttons                                                      */
/* ------------------------------------------------------------------------- */

@Composable
fun RadialPanel(
    modifier: Modifier = Modifier,
    color: Color = RadialPalette.Panel,
    radius: Dp = 26.dp,
    padding: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius)
    Column(
        modifier = modifier
            .shadow(10.dp, shape, clip = false, ambientColor = RadialPalette.Shadow, spotColor = RadialPalette.Shadow)
            .clip(shape)
            .background(color)
            .border(1.dp, RadialPalette.PanelBorder, shape)
            .padding(padding),
        content = content
    )
}

/**
 * The circular primitive that carries the whole design language:
 * white disc, hairline ring, springy press feedback and an optional
 * animated outer selection ring.
 */
@Composable
fun RadialCircle(
    size: Dp,
    modifier: Modifier = Modifier,
    container: Color = RadialPalette.Panel,
    border: Color? = RadialPalette.PanelBorder,
    ring: Color? = null,
    ringWidth: Dp = 3.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val sound = LocalRadialSound.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 1100f),
        label = "radial-circle-press"
    )
    val extra = if (ring != null) ringWidth else 0.dp

    Box(modifier = modifier.size(size + extra * 2f), contentAlignment = Alignment.Center) {
        if (ring != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .border(ringWidth, ring, CircleShape)
            )
        }
        Box(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .shadow(8.dp, CircleShape, clip = false, ambientColor = RadialPalette.Shadow, spotColor = RadialPalette.Shadow)
                .clip(CircleShape)
                .background(container)
                .then(
                    if (border != null) Modifier.border(1.dp, border, CircleShape) else Modifier
                )
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            interactionSource = interaction,
                            indication = null
                        ) {
                            sound?.tap()
                            onClick()
                        }
                    } else Modifier
                ),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}

@Composable
fun RadialIconCircle(
    iconRes: Int,
    size: Dp,
    modifier: Modifier = Modifier,
    container: Color = RadialPalette.Panel,
    tint: Color = RadialPalette.TextPrimary,
    border: Color? = RadialPalette.PanelBorder,
    iconFraction: Float = 0.44f,
    onClick: (() -> Unit)? = null
) {
    RadialCircle(
        size = size,
        modifier = modifier,
        container = container,
        border = border,
        onClick = onClick
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size * iconFraction)
        )
    }
}

@Composable
fun RadialPrimaryPill(
    text: String,
    modifier: Modifier = Modifier,
    iconRes: Int = R.drawable.ic_play_arrow_filled,
    onClick: () -> Unit
) {
    val sc = LocalRadialScale.current
    val sound = LocalRadialSound.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 900f),
        label = "radial-pill-press"
    )
    Surface(
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        shape = RoundedCornerShape(50),
        color = RadialPalette.Emerald,
        shadowElevation = 6.dp,
        interactionSource = interaction,
        onClick = {
            sound?.tap()
            onClick()
        }
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = sc.d(22),
                vertical = sc.d(11)
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(sc.d(9))
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = RadialPalette.OnEmerald,
                modifier = Modifier.size(sc.d(15))
            )
            Text(
                text = text,
                color = RadialPalette.OnEmerald,
                fontSize = sc.d(12.5).value.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.4.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
fun RadialChip(
    text: String,
    selected: Boolean = false,
    modifier: Modifier = Modifier,
    iconRes: Int? = null,
    onClick: (() -> Unit)? = null
) {
    val sc = LocalRadialScale.current
    val sound = LocalRadialSound.current
    val background by animateColorAsState(
        targetValue = if (selected) RadialPalette.Emerald else RadialPalette.Panel,
        animationSpec = tween(220),
        label = "radial-chip-bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) RadialPalette.OnEmerald else RadialPalette.TextSecondary,
        animationSpec = tween(220),
        label = "radial-chip-fg"
    )
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 1000f),
        label = "radial-chip-press"
    )

    Surface(
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        shape = RoundedCornerShape(50),
        color = background,
        border = BorderStroke(1.dp, if (selected) Color.Transparent else RadialPalette.PanelBorder),
        shadowElevation = if (selected) 4.dp else 0.dp,
        interactionSource = interaction,
        onClick = {
            sound?.tap()
            onClick?.invoke()
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = sc.d(14), vertical = sc.d(7)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(sc.d(6))
        ) {
            if (iconRes != null) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(sc.d(11))
                )
            }
            Text(
                text = text,
                color = contentColor,
                fontSize = sc.d(9.5).value.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
fun RadialSegmented(
    options: List<String>,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
    onSelect: (Int) -> Unit
) {
    val sc = LocalRadialScale.current
    val sound = LocalRadialSound.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = RadialPalette.Panel,
        border = BorderStroke(1.dp, RadialPalette.PanelBorder)
    ) {
        Row(
            modifier = Modifier.padding(sc.d(3)),
            horizontalArrangement = Arrangement.spacedBy(sc.d(2))
        ) {
            options.forEachIndexed { index, option ->
                val selected = index == selectedIndex
                val background by animateColorAsState(
                    targetValue = if (selected) RadialPalette.Emerald else Color.Transparent,
                    animationSpec = tween(220),
                    label = "radial-segment-bg"
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(background)
                        .clickable {
                            if (!selected) {
                                sound?.tap()
                                onSelect(index)
                            }
                        }
                        .padding(horizontal = sc.d(18), vertical = sc.d(7)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = option,
                        color = if (selected) RadialPalette.OnEmerald else RadialPalette.TextSecondary,
                        fontSize = sc.d(9.5).value.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun RadialRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    iconRes: Int? = null,
    iconContainer: Color = RadialPalette.EmeraldSoft,
    iconTint: Color = RadialPalette.Emerald,
    trailingText: String? = null,
    showChevron: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val sc = LocalRadialScale.current
    val sound = LocalRadialSound.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(sc.d(18)))
            .then(
                if (onClick != null) {
                    Modifier.clickable {
                        sound?.tap()
                        onClick()
                    }
                } else Modifier
            )
            .padding(horizontal = sc.d(8), vertical = sc.d(8)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(sc.d(10))
    ) {
        if (iconRes != null) {
            Box(
                modifier = Modifier
                    .size(sc.d(30))
                    .clip(CircleShape)
                    .background(iconContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(sc.d(15))
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = RadialPalette.TextPrimary,
                fontSize = sc.d(11).value.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    color = RadialPalette.TextTertiary,
                    fontSize = sc.d(8.5).value.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailingText != null) {
            Text(
                text = trailingText,
                color = RadialPalette.TextSecondary,
                fontSize = sc.d(9.5).value.sp,
                maxLines = 1
            )
        }
        if (showChevron) {
            Icon(
                painter = painterResource(R.drawable.ic_keyboard_arrow_right),
                contentDescription = null,
                tint = RadialPalette.TextTertiary,
                modifier = Modifier.size(sc.d(14))
            )
        }
    }
}

@Composable
fun RadialLabel(text: String, modifier: Modifier = Modifier, color: Color = RadialPalette.TextTertiary) {
    val sc = LocalRadialScale.current
    Text(
        modifier = modifier,
        text = text,
        color = color,
        fontSize = sc.d(8).value.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 1.6.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
fun RadialEmpty(text: String, modifier: Modifier = Modifier) {
    val sc = LocalRadialScale.current
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(sc.d(6))
    ) {
        RadialIconCircle(
            iconRes = R.drawable.radial_ic_spark,
            size = sc.d(46),
            container = RadialPalette.Panel,
            tint = RadialPalette.TextTertiary,
            iconFraction = 0.4f
        )
        Text(
            text = text,
            color = RadialPalette.TextTertiary,
            fontSize = sc.d(9.5).value.sp,
            textAlign = TextAlign.Center
        )
    }
}

/* ------------------------------------------------------------------------- */
/* Data backed primitives                                                    */
/* ------------------------------------------------------------------------- */

@Composable
fun InstanceArt(version: Version?, modifier: Modifier = Modifier) {
    val iconFile = remember(version) { version?.getVersionIconFile() }
    val model = rememberLocalImageModel(iconFile)
    LocalImage(
        model = model,
        modifier = modifier,
        fallback = painterResource(R.drawable.img_minecraft),
        contentScale = ContentScale.Crop
    )
}

@Composable
fun ScreenshotArt(file: File, modifier: Modifier = Modifier) {
    val model = rememberLocalImageModel(file)
    LocalImage(
        model = model,
        modifier = modifier,
        fallback = painterResource(R.drawable.ic_image_outlined),
        contentScale = ContentScale.Crop
    )
}

@Composable
fun RadialAvatar(size: Dp, modifier: Modifier = Modifier) {
    val state by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val account = state
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(RadialPalette.Panel)
            .border(1.dp, RadialPalette.PanelBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (account != null) {
            PlayerFace(
                account = account,
                avatarSize = size,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                painter = painterResource(R.drawable.ic_person_outlined),
                contentDescription = null,
                tint = RadialPalette.TextTertiary,
                modifier = Modifier.size(size * 0.5f)
            )
        }
    }
}

@Composable
fun RadialDonut(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = RadialPalette.Emerald,
    track: Color = RadialPalette.EmeraldSoft,
    strokeWidth: Dp = 14.dp,
    center: @Composable BoxScope.() -> Unit = {}
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(900),
        label = "radial-donut"
    )
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            drawArc(
                color = track,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke
            )
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * animated,
                useCenter = false,
                style = stroke
            )
        }
        center()
    }
}

/* ------------------------------------------------------------------------- */
/* Dock, page frame, splash                                                  */
/* ------------------------------------------------------------------------- */

private data class DockItem(val route: RadialRoute, val label: String, val iconRes: Int)

private val dockItems = listOf(
    DockItem(RadialRoute.HOME, "Home", R.drawable.radial_ic_home),
    DockItem(RadialRoute.MODS, "Mods", R.drawable.ic_extension_outlined),
    DockItem(RadialRoute.WORLDS, "Worlds", R.drawable.ic_public),
    DockItem(RadialRoute.DISCOVER, "Discover", R.drawable.radial_ic_store),
    DockItem(RadialRoute.SETTINGS, "Settings", R.drawable.ic_settings_filled)
)

@Composable
fun RadialDock(
    selected: RadialRoute,
    onSelect: (RadialRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    val sc = LocalRadialScale.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(sc.d(26))) {
            dockItems.forEach { item ->
                val isSelected = item.route == selected
                val container by animateColorAsState(
                    targetValue = if (isSelected) RadialPalette.Emerald else RadialPalette.Panel,
                    animationSpec = tween(240),
                    label = "dock-container"
                )
                val tint by animateColorAsState(
                    targetValue = if (isSelected) RadialPalette.OnEmerald else RadialPalette.Slate,
                    animationSpec = tween(240),
                    label = "dock-tint"
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(sc.d(4))
                ) {
                    RadialCircle(
                        size = sc.d(34),
                        container = container,
                        border = if (isSelected) null else RadialPalette.PanelBorder,
                        onClick = { if (!isSelected) onSelect(item.route) }
                    ) {
                        Icon(
                            painter = painterResource(item.iconRes),
                            contentDescription = item.label,
                            tint = tint,
                            modifier = Modifier.size(sc.d(15))
                        )
                    }
                    Text(
                        text = item.label,
                        color = if (isSelected) RadialPalette.EmeraldDeep else RadialPalette.TextTertiary,
                        fontSize = sc.d(7.5).value.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun RadialPage(
    route: RadialRoute,
    actions: RadialActions,
    modifier: Modifier = Modifier,
    showDock: Boolean = true,
    trailing: @Composable RowScope.() -> Unit = { RadialWordmark() },
    content: @Composable ColumnScope.() -> Unit
) {
    val sc = LocalRadialScale.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(
                start = sc.d(28),
                end = sc.d(28),
                top = sc.d(14),
                bottom = sc.d(8)
            )
    ) {
        RadialTopBar(
            title = route.title,
            subtitle = route.subtitle,
            onBack = actions.back,
            trailing = trailing
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(top = sc.d(10)),
            verticalArrangement = Arrangement.spacedBy(sc.d(9))
        ) {
            content()
        }
        if (showDock) {
            RadialDock(
                selected = primaryDock(route),
                onSelect = actions.navigate,
                modifier = Modifier.padding(top = sc.d(6), bottom = sc.d(2))
            )
        }
    }
}

@Composable
fun RadialSplash(onFinished: () -> Unit) {
    val sc = LocalRadialScale.current
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(0.72f, animationSpec = tween(1100))
        delay(260)
        progress.animateTo(1f, animationSpec = tween(240))
        onFinished()
    }
    val pulse = rememberInfiniteTransition(label = "splash-pulse")
    val glow by pulse.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "splash-glow"
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(sc.d(16))
        ) {
            Box(contentAlignment = Alignment.Center) {
                RadialDonut(
                    progress = progress.value,
                    modifier = Modifier
                        .size(sc.d(126))
                        .graphicsLayer {
                            scaleX = glow
                            scaleY = glow
                        },
                    color = RadialPalette.Emerald,
                    track = RadialPalette.EmeraldSoft,
                    strokeWidth = sc.d(6)
                ) {
                    RadialCircle(
                        size = sc.d(96),
                        container = RadialPalette.Emerald,
                        border = null
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.radial_ic_block),
                            contentDescription = null,
                            tint = RadialPalette.OnEmerald,
                            modifier = Modifier.size(sc.d(44))
                        )
                    }
                }
            }
            Text(
                text = "AERIX LAUNCHER",
                color = RadialPalette.TextPrimary,
                fontSize = sc.d(15).value.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 4.sp
            )
            Text(
                text = "Checking core systems…",
                color = RadialPalette.TextTertiary,
                fontSize = sc.d(9).value.sp
            )
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Overflow sheet                                                            */
/* ------------------------------------------------------------------------- */

private val moreItems = listOf(
    MoreItem(RadialRoute.SCREENSHOTS, "Screenshots", R.drawable.ic_image_outlined),
    MoreItem(RadialRoute.WARDROBE, "Wardrobe", R.drawable.radial_ic_shirt),
    MoreItem(RadialRoute.MULTIPLAYER, "Multiplayer", R.drawable.ic_group_filled),
    MoreItem(RadialRoute.STORAGE, "Storage", R.drawable.ic_dns_outlined),
    MoreItem(RadialRoute.INSTANCE, "Instance options", R.drawable.ic_setting_launcher),
    MoreItem(RadialRoute.LOGS, "Logs", R.drawable.ic_terminal_outlined)
)

private data class MoreItem(val route: RadialRoute, val label: String, val iconRes: Int)


@Composable
fun RadialMoreButton(
    visible: Boolean,
    onVisibleChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val sc = LocalRadialScale.current
    RadialIconCircle(
        iconRes = R.drawable.ic_more_horiz,
        size = sc.d(32),
        modifier = modifier,
        tint = RadialPalette.TextSecondary,
        onClick = { onVisibleChange(!visible) }
    )
}

@Composable
fun RadialMoreSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    actions: RadialActions
) {
    val sc = LocalRadialScale.current
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.94f),
        exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.96f)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x33101A14))
                    .clickable { onDismiss() }
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = sc.d(58), end = sc.d(28))
            ) {
                RadialPanel(
                    modifier = Modifier.width(sc.d(198)),
                    radius = sc.d(24),
                    padding = sc.d(10)
                ) {
                    moreItems.forEach { item ->
                        RadialRow(
                            title = item.label,
                            iconRes = item.iconRes,
                            showChevron = true,
                            onClick = {
                                onDismiss()
                                actions.navigate(item.route)
                            }
                        )
                    }
                    RadialRow(
                        title = "Close",
                        iconRes = R.drawable.ic_close,
                        iconContainer = RadialPalette.SlateSoft,
                        iconTint = RadialPalette.Slate,
                        onClick = onDismiss
                    )
                }
            }
        }
    }
}


@Composable
fun RadialTaskTray(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    RadialPanel(
        modifier = modifier,
        color = RadialPalette.Panel,
        radius = 22.dp,
        padding = 10.dp,
        content = content
    )
}

/** Small monospace block used by the log page. */
@Composable
fun RadialLogText(text: String, modifier: Modifier = Modifier) {
    val sc = LocalRadialScale.current
    Text(
        modifier = modifier,
        text = text,
        color = RadialPalette.TextSecondary,
        fontSize = sc.d(7.5).value.sp,
        fontFamily = FontFamily.Monospace,
        lineHeight = sc.d(11).value.sp
    )
}
