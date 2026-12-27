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

import android.graphics.BitmapFactory
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.version.installed.Version
import java.io.File

/**
 * The shared glass vocabulary: backdrop, panels, capsules, the bottom rail and
 * the page frame. Every screen in the shell is built from these pieces and the
 * palette it reads from [LocalAerixPalette].
 */

fun decodeSampled(file: File?, maxSide: Int = 512): ImageBitmap? = runCatching {
    if (file == null || !file.isFile) return null
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    var sample = 1
    while (bounds.outWidth / sample > maxSide || bounds.outHeight / sample > maxSide) sample *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    BitmapFactory.decodeFile(file.absolutePath, options)?.asImageBitmap()
}.getOrNull()

/** The instance icon, decoded once. Used for both the blurred backdrop and the small logos. */
@Composable
fun rememberVersionArt(version: Version?): ImageBitmap? = remember(version) {
    runCatching { decodeSampled(version?.getVersionIconFile(), 384) }.getOrNull()
}

@Composable
fun VersionLogo(version: Version?, size: Dp, modifier: Modifier = Modifier) {
    val palette = LocalAerixPalette.current
    val shape = RoundedCornerShape(size * 0.3f)
    val art = rememberVersionArt(version)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(palette.primary.copy(alpha = 0.55f), palette.primaryAlt.copy(alpha = 0.35f))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.25f), shape),
        contentAlignment = Alignment.Center
    ) {
        if (art != null) {
            Image(
                bitmap = art,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = (version?.getVersionName() ?: "?").take(1).uppercase(),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.42f).sp
            )
        }
    }
}

@Composable
fun PlayGlyph(size: Dp, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.16f, 0f)
            lineTo(w, h / 2f)
            lineTo(w * 0.16f, h)
            close()
        }
        drawPath(path, color)
    }
}

@Composable
fun Chevron(color: Color, modifier: Modifier = Modifier, size: Dp = 13.dp) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawLine(
            color = color,
            start = Offset(w * 0.28f, h * 0.12f),
            end = Offset(w * 0.74f, h * 0.5f),
            strokeWidth = w * 0.16f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(w * 0.74f, h * 0.5f),
            end = Offset(w * 0.28f, h * 0.88f),
            strokeWidth = w * 0.16f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}

/** Blurred instance art + colour washes. Everything else floats on top of this. */
@Composable
fun AerixBackdrop(
    version: Version?,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalAerixPalette.current
    // Light palettes (sunset default) must never get the black dim wash: cream stays cream
    // and only a soft warm veil sits over the art.
    val light = palette.background.luminance() > 0.55f
    val art = rememberVersionArt(version)
    val wallpaperPath = AerixSession.wallpaperPath
    val wallpaper = rememberWallpaperImage(wallpaperPath, AerixSession.wallpaperIsVideo)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(palette.background, palette.backgroundAlt, palette.background)
                )
            )
    ) {
        when {
            wallpaper != null -> Image(
                bitmap = wallpaper,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            AerixSession.wallpaperIsVideo && wallpaperPath != null -> VideoWallpaper(path = wallpaperPath)

            art != null -> {
                Image(
                bitmap = art,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.45f
                        scaleY = 1.45f
                    }
                    .blur(
                        radius = (8f + 46f * AerixSession.blurStrength).dp,
                        edgeTreatment = BlurredEdgeTreatment.Unbounded
                    )
                    .graphicsLayer { alpha = 0.62f }
                )
            }
        }

        Box(
            modifier = Modifier
                .size(620.dp)
                .offset(x = (-220).dp, y = (-300).dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            palette.primary.copy(alpha = if (light) 0.16f else 0.30f),
                            Color.Transparent
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .size(560.dp)
                .offset(x = 300.dp, y = 260.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            palette.primaryAlt.copy(alpha = if (light) 0.14f else 0.22f),
                            Color.Transparent
                        )
                    )
                )
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (light) {
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.10f + AerixSession.backgroundDim * 0.25f),
                                Color.White.copy(alpha = 0.04f + AerixSession.backgroundDim * 0.18f)
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = AerixSession.backgroundDim * 0.3f),
                                Color.Black.copy(alpha = AerixSession.backgroundDim * 0.7f),
                                Color.Black.copy(alpha = AerixSession.backgroundDim)
                            )
                        )
                    }
                )
        )

        content()
    }
}

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    strong: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalAerixPalette.current
    val light = palette.background.luminance() > 0.55f
    // Sunset direction: near-opaque white cards on cream (the approved mockups). Dark palettes
    // keep the original translucent glass.
    val fill = if (light) {
        Brush.verticalGradient(
            listOf(
                Color(0xFFFFFEFB).copy(alpha = if (strong) 0.99f else 0.96f),
                Color(0xFFFFF6EA).copy(alpha = if (strong) 0.96f else 0.90f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = if (strong) 0.26f else 0.18f),
                Color.White.copy(alpha = if (strong) 0.13f else 0.07f)
            )
        )
    }
    val border = if (light) {
        Brush.verticalGradient(
            listOf(
                palette.primary.copy(alpha = 0.20f),
                palette.primary.copy(alpha = 0.07f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.40f), Color.White.copy(alpha = 0.06f))
        )
    }
    Box(
        modifier = modifier
            .shadow(
                elevation = if (strong) 26.dp else 16.dp,
                shape = shape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = if (light) 0.16f else 0.5f),
                spotColor = Color.Black.copy(alpha = if (light) 0.20f else 0.55f)
            )
            .clip(shape)
            .background(fill)
            .border(width = 1.dp, brush = border, shape = shape),
        content = content
    )
}

/** Press feedback + tap sound, shared by every interactive surface. */
@Composable
fun Modifier.aerixClickable(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier {
    val sound = LocalAerixSound.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && AerixSession.animationsEnabled) 0.955f else 1f,
        animationSpec = AerixMotion.press,
        label = "aerix-press"
    )
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            enabled = enabled,
            interactionSource = interaction,
            indication = androidx.compose.foundation.LocalIndication.current
        ) {
            onClick()
            sound?.tap()
        }
}

@Composable
fun GlassChip(
    text: String,
    modifier: Modifier = Modifier,
    iconRes: Int? = null,
    onClick: (() -> Unit)? = null
) {
    val palette = LocalAerixPalette.current
    val shape = RoundedCornerShape(50)
    GlassPanel(
        modifier = modifier
            .height(44.dp)
            .then(if (onClick != null) Modifier.aerixClickable(onClick = onClick) else Modifier),
        shape = shape
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .wrapContentWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (iconRes != null) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = palette.text,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = text,
                color = palette.text,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GlassCapsule(
    text: String,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    iconRes: Int? = null,
    trailingArrow: Boolean = false,
    primary: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val palette = LocalAerixPalette.current
    val shape = RoundedCornerShape(50)
    val contentColor = when {
        !enabled -> palette.textMuted.copy(alpha = 0.65f)
        primary -> palette.onPrimary
        else -> palette.text
    }
    val light = palette.background.luminance() > 0.55f
    val fill = if (primary) {
        Brush.horizontalGradient(listOf(palette.primary, palette.primaryAlt))
    } else if (light) {
        Brush.verticalGradient(listOf(Color(0xFFFFFEFB), Color(0xFFFFF1DF)))
    } else {
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.08f)))
    }
    Row(
        modifier = modifier
            .height(58.dp)
            .shadow(
                elevation = if (primary) 20.dp else 12.dp,
                shape = shape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.45f),
                spotColor = Color.Black.copy(alpha = 0.5f)
            )
            .clip(shape)
            .background(fill)
            .border(
                1.dp,
                when {
                    primary -> Color.White.copy(alpha = 0.42f)
                    light -> palette.primary.copy(alpha = 0.24f)
                    else -> Color.White.copy(alpha = 0.24f)
                },
                shape
            )
            .aerixClickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        leading?.invoke()
        if (iconRes != null) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = text,
            color = contentColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (trailingArrow) {
            Spacer(Modifier.weight(1f))
            Chevron(color = contentColor.copy(alpha = 0.85f))
        }
    }
}

@Composable
fun AerixRail(
    selected: AerixRoute?,
    onSelect: (AerixRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAerixPalette.current
    // Keep the rail the same width as the original five tabs once more tabs are added.
    val tabs = AerixTab.entries.size
    val slot = AerixSession.railIconSize.dp * (5f / tabs.coerceAtLeast(1))
    GlassPanel(modifier = modifier.height(slot + 16.dp), shape = RoundedCornerShape(50)) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .wrapContentWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            AerixTab.entries.forEach { tab ->
                val active = selected == tab.route
                Box(
                    modifier = Modifier
                        .size(slot)
                        .clip(CircleShape)
                        .then(
                            if (active) {
                                Modifier.background(
                                    Brush.horizontalGradient(
                                        listOf(palette.primary, palette.primaryAlt)
                                    )
                                )
                            } else {
                                Modifier
                            }
                        )
                        .aerixClickable { onSelect(tab.route) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(tab.icon),
                        contentDescription = tab.label,
                        tint = if (active) palette.onPrimary else palette.textMuted,
                        modifier = Modifier.size(slot * 0.46f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SunsetTabItem(
    tab: AerixTab,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAerixPalette.current
    Column(
        modifier = modifier.fillMaxHeight().aerixClickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(tab.icon),
            contentDescription = tab.label,
            tint = if (active) palette.primary else palette.textMuted,
            modifier = Modifier.size(23.dp)
        )
        Text(
            text = tab.label,
            color = if (active) palette.primary else palette.textMuted,
            fontSize = 10.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

/**
 * Approved-mockup bottom bar: cream bar, icon+label tabs, and the raised orange
 * circular Play button overlapping the centre. Pages that pass showPlay = false
 * (the AI screens) get the same bar without the centre button.
 */
@Composable
fun SunsetBottomBar(
    selected: AerixRoute?,
    onSelect: (AerixRoute) -> Unit,
    playEnabled: Boolean,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
    showCenterPlay: Boolean = true
) {
    val palette = LocalAerixPalette.current
    val light = palette.background.luminance() > 0.55f
    val tabs = AerixTab.entries
    val split = (tabs.size + 1) / 2
    Box(modifier = modifier.fillMaxWidth().height(80.dp)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 12.dp)
                .shadow(
                    elevation = 18.dp,
                    shape = RoundedCornerShape(26.dp),
                    clip = false,
                    ambientColor = Color.Black.copy(alpha = if (light) 0.14f else 0.5f),
                    spotColor = Color.Black.copy(alpha = if (light) 0.18f else 0.55f)
                )
                .clip(RoundedCornerShape(26.dp))
                .background(
                    if (light) {
                        Brush.verticalGradient(
                            listOf(Color(0xFFFFFEFB), Color(0xFFFFF6EA))
                        )
                    } else {
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.20f),
                                Color.White.copy(alpha = 0.08f)
                            )
                        )
                    }
                )
                .border(1.dp, palette.primary.copy(alpha = 0.18f), RoundedCornerShape(26.dp))
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.take(split).forEach { tab ->
                    SunsetTabItem(
                        tab = tab,
                        active = selected == tab.route,
                        onClick = { onSelect(tab.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (showCenterPlay) Spacer(Modifier.width(78.dp))
                tabs.drop(split).forEach { tab ->
                    SunsetTabItem(
                        tab = tab,
                        active = selected == tab.route,
                        onClick = { onSelect(tab.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        if (showCenterPlay) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = 2.dp)
                    .size(62.dp)
                    .shadow(
                        elevation = 20.dp,
                        shape = CircleShape,
                        clip = false,
                        ambientColor = Color.Black.copy(alpha = 0.35f),
                        spotColor = Color.Black.copy(alpha = 0.4f)
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(listOf(palette.primary, palette.primaryAlt))
                    )
                    .border(2.dp, Color.White.copy(alpha = 0.75f), CircleShape)
                    .aerixClickable(enabled = playEnabled, onClick = onPlay),
                contentAlignment = Alignment.Center
            ) {
                PlayGlyph(size = 24.dp, color = palette.onPrimary)
            }
        }
    }
}

@Composable
fun AerixTopBar(
    title: String,
    onBack: (() -> Unit)?,
    topTrailing: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlassChip(
            text = title,
            iconRes = if (onBack != null) R.drawable.ic_arrow_left_rounded else null,
            onClick = onBack
        )
        Spacer(Modifier.weight(1f))
        topTrailing()
    }
}

/**
 * Standard page: glass top bar, page body, the bottom-left rail and a single
 * play capsule in the bottom-right.
 */
@Composable
fun AerixFrame(
    version: Version?,
    title: String,
    onBack: (() -> Unit)?,
    selected: AerixRoute?,
    onSelectTab: (AerixRoute) -> Unit,
    playLabel: String,
    playEnabled: Boolean,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
    showPlay: Boolean = true,
    topTrailing: @Composable RowScope.() -> Unit = {},
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier.fillMaxSize()) {
        AerixBackdrop(version) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                AerixTopBar(title = title, onBack = onBack, topTrailing = topTrailing)
                Box(modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 12.dp)) {
                    content()
                }
                // Approved-mockup bottom bar (cream bar + raised centre Play). playLabel is kept
                // in the signature for callers; the centre button is icon-only like the mockups.
                if (AerixSession.showRail) {
                    SunsetBottomBar(
                        selected = selected,
                        onSelect = onSelectTab,
                        playEnabled = playEnabled,
                        onPlay = onPlay,
                        modifier = Modifier.padding(top = 10.dp),
                        showCenterPlay = showPlay
                    )
                }
            }
        }
    }
}

/** A glass list row: leading slot, title + caption, trailing slot. */
@Composable
fun GlassRow(
    modifier: Modifier = Modifier,
    title: String,
    caption: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val palette = LocalAerixPalette.current
    GlassPanel(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.aerixClickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            leading?.invoke()
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = palette.text,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (caption != null) {
                    Text(
                        text = caption,
                        color = palette.textMuted,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            trailing?.invoke(this)
        }
    }
}

@Composable
fun EmptyGlassPanel(
    title: String,
    caption: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    val palette = LocalAerixPalette.current
    GlassPanel(modifier = modifier.fillMaxWidth(), strong = true) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.aerix_ic_block),
                contentDescription = null,
                tint = palette.primary,
                modifier = Modifier.size(34.dp)
            )
            Text(
                text = title,
                color = palette.text,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = caption,
                color = palette.textMuted,
                fontSize = 12.sp
            )
            action?.invoke()
        }
    }
}

/**
 * Chrome for the original launcher screens: they keep their own content and
 * behaviour, but inherit the glass palette and sit inside the glass frame so the
 * whole launcher looks like one app.
 */
@Composable
fun AerixGlassHost(
    palette: AerixPalette,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = palette.primary,
            onPrimary = palette.onPrimary,
            primaryContainer = palette.primary.copy(alpha = 0.45f),
            onPrimaryContainer = palette.text,
            inversePrimary = palette.primaryAlt,
            secondary = palette.primaryAlt,
            onSecondary = palette.onPrimary,
            secondaryContainer = palette.primaryAlt.copy(alpha = 0.35f),
            onSecondaryContainer = palette.text,
            tertiary = palette.primaryAlt,
            background = palette.background,
            onBackground = palette.text,
            surface = palette.backgroundAlt,
            onSurface = palette.text,
            surfaceVariant = palette.backgroundAlt,
            onSurfaceVariant = palette.textMuted,
            outline = Color.White.copy(alpha = 0.30f),
            outlineVariant = Color.White.copy(alpha = 0.14f)
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AerixBackdrop(version = null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GlassChip(
                            text = "Back",
                            iconRes = R.drawable.ic_arrow_left_rounded,
                            onClick = onBack
                        )
                        Spacer(Modifier.weight(1f))
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(top = 10.dp)
                    ) {
                        content()
                    }
                }
            }
        }
    }
}

/** Small cache so rotating / recomposing never re-decodes the wallpaper off the UI thread twice. */
private object WallpaperBitmapCache {
    private val entries = LinkedHashMap<String, ImageBitmap>()
    // One decoded wallpaper only: a full screen ARGB_8888 bitmap is already ~10-25 MB.
    private const val MAX_ENTRIES = 1

    @Synchronized
    fun get(path: String): ImageBitmap? = entries[path]

    @Synchronized
    fun put(path: String, bitmap: ImageBitmap) {
        entries[path] = bitmap
        while (entries.size > MAX_ENTRIES) {
            val oldest = entries.keys.firstOrNull() ?: break
            entries.remove(oldest)
        }
    }
}

/**
 * Decodes an applied wallpaper at screen resolution (never upscaled, never downscaled below the
 * device's own pixel size) on a background thread so page transitions stay smooth.
 */
@Composable
fun rememberWallpaperImage(path: String?, isVideo: Boolean): ImageBitmap? {
    val context = LocalContext.current
    val maxSide = remember(context) {
        runCatching {
            val metrics = context.resources.displayMetrics
            maxOf(metrics.widthPixels, metrics.heightPixels).coerceIn(1280, 2560)
        }.getOrDefault(2048)
    }
    val state = produceState<ImageBitmap?>(
        initialValue = if (path == null || isVideo) null else WallpaperBitmapCache.get(path),
        path,
        isVideo,
        maxSide
    ) {
        if (path == null || isVideo) {
            value = null
            return@produceState
        }
        WallpaperBitmapCache.get(path)?.let {
            value = it
            return@produceState
        }
        val bitmap = withContext(Dispatchers.IO) {
            runCatching { decodeSampled(File(path), maxSide) }.getOrNull()
        }
        if (bitmap != null) WallpaperBitmapCache.put(path, bitmap)
        value = bitmap
    }
    return state.value
}

/**
 * Looping, muted video surface at native quality.
 *
 * [android.widget.VideoView] hosts a SurfaceView: its surface lives in a separate layer behind the
 * window, so anything Compose draws on top of it (like the glass gradient) hides the video. A
 * TextureView is rendered inside the view hierarchy instead, so the video actually shows up behind
 * the shell, can be clipped to rounded corners and composites with the rest of the UI.
 */
@Composable
fun AerixVideoSurface(
    path: String,
    modifier: Modifier = Modifier,
    loop: Boolean = true,
    muted: Boolean = true
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val holder = remember(path) { AerixVideoHolder(path, loop, muted) }

    key(path) {
        androidx.compose.ui.viewinterop.AndroidView(
            modifier = modifier,
            factory = { context -> holder.createView(context) }
        )
    }

    LaunchedEffect(loop, muted) { holder.update(loop, muted) }

    DisposableEffect(holder, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> holder.resume()
                Lifecycle.Event.ON_STOP -> holder.pause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            holder.release()
        }
    }
}

/** Owns one [android.media.MediaPlayer] + [android.view.TextureView] pair. */
private class AerixVideoHolder(
    private val path: String,
    private var loop: Boolean,
    private var muted: Boolean
) {
    private var player: android.media.MediaPlayer? = null
    private var textureView: android.view.TextureView? = null
    private var videoWidth = 0
    private var videoHeight = 0

    fun createView(context: android.content.Context): android.view.TextureView {
        val view = android.view.TextureView(context)
        view.isOpaque = true
        textureView = view
        view.surfaceTextureListener = object : android.view.TextureView.SurfaceTextureListener {
            override fun onSurfaceTextureAvailable(
                surface: android.graphics.SurfaceTexture,
                width: Int,
                height: Int
            ) {
                start(surface)
            }

            override fun onSurfaceTextureSizeChanged(
                surface: android.graphics.SurfaceTexture,
                width: Int,
                height: Int
            ) {
                applyCoverTransform()
            }

            override fun onSurfaceTextureDestroyed(surface: android.graphics.SurfaceTexture): Boolean {
                stopSurface()
                return true
            }

            override fun onSurfaceTextureUpdated(surface: android.graphics.SurfaceTexture) = Unit
        }
        return view
    }

    private fun start(surface: android.graphics.SurfaceTexture) {
        player?.let { existing ->
            runCatching { existing.setSurface(android.view.Surface(surface)) }
            return
        }
        runCatching {
            val media = android.media.MediaPlayer()
            media.setDataSource(path)
            media.setSurface(android.view.Surface(surface))
            media.isLooping = loop
            media.setVolume(if (muted) 0f else 1f, if (muted) 0f else 1f)
            media.setOnPreparedListener { prepared ->
                videoWidth = prepared.videoWidth
                videoHeight = prepared.videoHeight
                applyCoverTransform()
                runCatching { prepared.start() }
            }
            media.setOnVideoSizeChangedListener { _, width, height ->
                videoWidth = width
                videoHeight = height
                applyCoverTransform()
            }
            media.setOnErrorListener { _, _, _ -> true }
            media.prepareAsync()
            player = media
        }
    }

    /** Center-crop ("cover") the video so it fills the panel without letterboxing or stretching. */
    private fun applyCoverTransform() {
        val view = textureView ?: return
        if (videoWidth <= 0 || videoHeight <= 0) return
        val viewWidth = view.width.toFloat()
        val viewHeight = view.height.toFloat()
        if (viewWidth <= 0f || viewHeight <= 0f) return
        val scale = maxOf(viewWidth / videoWidth, viewHeight / videoHeight)
        val dx = (viewWidth - videoWidth * scale) / 2f
        val dy = (viewHeight - videoHeight * scale) / 2f
        val matrix = android.graphics.Matrix()
        matrix.setScale(scale, scale)
        matrix.postTranslate(dx, dy)
        runCatching { view.setTransform(matrix) }
    }

    fun update(loop: Boolean, muted: Boolean) {
        this.loop = loop
        this.muted = muted
        runCatching {
            player?.isLooping = loop
            player?.setVolume(if (muted) 0f else 1f, if (muted) 0f else 1f)
        }
    }

    fun resume() {
        runCatching { player?.start() }
    }

    fun pause() {
        runCatching { player?.takeIf { it.isPlaying }?.pause() }
    }

    private fun stopSurface() {
        runCatching { player?.setSurface(null) }
    }

    fun release() {
        val media = player
        player = null
        runCatching {
            if (media?.isPlaying == true) media.stop()
        }
        runCatching { media?.release() }
        textureView = null
    }
}

/** Looping, muted video wallpaper rendered behind the glass. */
@Composable
fun VideoWallpaper(path: String) {
    AerixVideoSurface(
        path = path,
        modifier = Modifier.fillMaxSize(),
        loop = true,
        muted = true
    )
}
