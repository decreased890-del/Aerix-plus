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

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp

/**
 * The theme the whole shell runs on, including the upstream screens the Aerix pages still hand off to.
 *
 * Two things happen here:
 *  1. Material colours and shapes are replaced with the dashboard's palette, so nothing renders as a
 *     stock Material surface any more (dark aubergine surfaces, violet accents, 20-30dp corners).
 *  2. Every `Text` gets a thin black outline. Compose only allows a single `Shadow` per style and
 *     cannot stroke *and* fill, so this is a tight, almost unblurred black halo — visually the
 *     outline that keeps light text readable on top of a wallpaper.
 */
@Composable
fun AerixSurfaceTheme(content: @Composable () -> Unit) {
    val palette = LocalAerixPalette.current
    MaterialTheme(
        colorScheme = aerixColorScheme(palette),
        shapes = aerixShapes(),
        typography = MaterialTheme.typography.outlined()
    ) {
        CompositionLocalProvider(
            LocalTextStyle provides LocalTextStyle.current.copy(shadow = AERIX_TEXT_OUTLINE)
        ) {
            content()
        }
    }
}

/** Tight black halo used as the text outline everywhere. */
val AERIX_TEXT_OUTLINE = Shadow(
    color = Color.Black.copy(alpha = 0.90f),
    offset = Offset(0f, 0f),
    blurRadius = 2.2f
)

private fun aerixColorScheme(palette: AerixPalette) = darkColorScheme(
    primary = palette.primary,
    onPrimary = palette.onPrimary,
    primaryContainer = palette.primary.copy(alpha = 0.32f),
    onPrimaryContainer = palette.text,
    secondary = palette.primaryAlt,
    onSecondary = palette.onPrimary,
    secondaryContainer = palette.primaryAlt.copy(alpha = 0.24f),
    onSecondaryContainer = palette.text,
    tertiary = palette.primaryAlt,
    onTertiary = palette.onPrimary,
    background = palette.background,
    onBackground = palette.text,
    surface = palette.backgroundAlt,
    onSurface = palette.text,
    surfaceTint = palette.primary,
    inverseSurface = palette.text,
    inverseOnSurface = palette.background,
    error = Color(0xFFFF6B81),
    onError = Color.White,
    errorContainer = Color(0xFF5A1B26),
    onErrorContainer = Color(0xFFFFD7DD),
    outline = Color.White.copy(alpha = 0.26f),
    outlineVariant = Color.White.copy(alpha = 0.12f),
    scrim = Color.Black
)

private fun aerixShapes() = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

/** Same type ramp, every style carrying the outline. */
private fun Typography.outlined(): Typography = copy(
    displayLarge = displayLarge.copy(shadow = AERIX_TEXT_OUTLINE),
    displayMedium = displayMedium.copy(shadow = AERIX_TEXT_OUTLINE),
    displaySmall = displaySmall.copy(shadow = AERIX_TEXT_OUTLINE),
    headlineLarge = headlineLarge.copy(shadow = AERIX_TEXT_OUTLINE),
    headlineMedium = headlineMedium.copy(shadow = AERIX_TEXT_OUTLINE),
    headlineSmall = headlineSmall.copy(shadow = AERIX_TEXT_OUTLINE),
    titleLarge = titleLarge.copy(shadow = AERIX_TEXT_OUTLINE),
    titleMedium = titleMedium.copy(shadow = AERIX_TEXT_OUTLINE),
    titleSmall = titleSmall.copy(shadow = AERIX_TEXT_OUTLINE),
    bodyLarge = bodyLarge.copy(shadow = AERIX_TEXT_OUTLINE),
    bodyMedium = bodyMedium.copy(shadow = AERIX_TEXT_OUTLINE),
    bodySmall = bodySmall.copy(shadow = AERIX_TEXT_OUTLINE),
    labelLarge = labelLarge.copy(shadow = AERIX_TEXT_OUTLINE),
    labelMedium = labelMedium.copy(shadow = AERIX_TEXT_OUTLINE),
    labelSmall = labelSmall.copy(shadow = AERIX_TEXT_OUTLINE)
)
