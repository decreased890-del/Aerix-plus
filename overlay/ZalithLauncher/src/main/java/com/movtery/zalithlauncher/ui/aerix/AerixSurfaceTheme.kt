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
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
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
    // The black halo exists only to keep light text readable over a wallpaper. On the light
    // sunset palettes it would just fuzz the ink, so light themes get no outline at all.
    val shadow = if (palette.background.luminance() > 0.55f) AERIX_TEXT_NONE else AERIX_TEXT_OUTLINE
    MaterialTheme(
        colorScheme = aerixColorScheme(palette),
        shapes = aerixShapes(),
        typography = MaterialTheme.typography.outlined(shadow)
    ) {
        CompositionLocalProvider(
            LocalTextStyle provides LocalTextStyle.current.copy(shadow = shadow)
        ) {
            content()
        }
    }
}

/** Tight black halo used as the text outline everywhere (dark palettes only). */
val AERIX_TEXT_OUTLINE = Shadow(
    color = Color.Black.copy(alpha = 0.90f),
    offset = Offset(0f, 0f),
    blurRadius = 2.2f
)

/** Invisible shadow used in place of the halo on light palettes. */
val AERIX_TEXT_NONE = Shadow(
    color = Color.Transparent,
    offset = Offset(0f, 0f),
    blurRadius = 0f
)

private fun aerixColorScheme(palette: AerixPalette) =
    if (palette.background.luminance() > 0.55f) {
        lightColorScheme(
            primary = palette.primary,
            onPrimary = palette.onPrimary,
            primaryContainer = palette.primary.copy(alpha = 0.16f),
            onPrimaryContainer = palette.text,
            secondary = palette.primaryAlt,
            onSecondary = palette.onPrimary,
            secondaryContainer = palette.primaryAlt.copy(alpha = 0.18f),
            onSecondaryContainer = palette.text,
            tertiary = palette.primaryAlt,
            onTertiary = palette.onPrimary,
            background = palette.background,
            onBackground = palette.text,
            surface = Color(0xFFFFFBF5),
            onSurface = palette.text,
            surfaceVariant = palette.backgroundAlt,
            onSurfaceVariant = palette.textMuted,
            surfaceTint = palette.primary,
            inverseSurface = palette.text,
            inverseOnSurface = palette.background,
            error = Color(0xFFB3261E),
            onError = Color.White,
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002),
            outline = palette.textMuted.copy(alpha = 0.55f),
            outlineVariant = palette.textMuted.copy(alpha = 0.28f),
            scrim = Color.Black
        )
    } else {
        darkColorScheme(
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
    }

private fun aerixShapes() = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

/** Same type ramp, every style carrying the given text shadow (halo on dark, none on light). */
private fun Typography.outlined(shadow: Shadow): Typography = copy(
    displayLarge = displayLarge.copy(shadow = shadow),
    displayMedium = displayMedium.copy(shadow = shadow),
    displaySmall = displaySmall.copy(shadow = shadow),
    headlineLarge = headlineLarge.copy(shadow = shadow),
    headlineMedium = headlineMedium.copy(shadow = shadow),
    headlineSmall = headlineSmall.copy(shadow = shadow),
    titleLarge = titleLarge.copy(shadow = shadow),
    titleMedium = titleMedium.copy(shadow = shadow),
    titleSmall = titleSmall.copy(shadow = shadow),
    bodyLarge = bodyLarge.copy(shadow = shadow),
    bodyMedium = bodyMedium.copy(shadow = shadow),
    bodySmall = bodySmall.copy(shadow = shadow),
    labelLarge = labelLarge.copy(shadow = shadow),
    labelMedium = labelMedium.copy(shadow = shadow),
    labelSmall = labelSmall.copy(shadow = shadow)
)
