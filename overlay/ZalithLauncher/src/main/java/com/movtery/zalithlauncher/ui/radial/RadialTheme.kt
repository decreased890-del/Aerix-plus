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

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Light "field" palette: warm off-white paper, pale mint washes, white circles,
 * a single emerald accent and a warm amber selection ring.
 */
object RadialPalette {
    val FieldTop = Color(0xFFF9FCF9)
    val FieldBottom = Color(0xFFE4F4E9)

    val Panel = Color(0xFFFFFFFF)
    val PanelSoft = Color(0xFFF3F8F4)
    val PanelSunken = Color(0xFFEFF5F0)
    val PanelBorder = Color(0x1A1C2A20)
    val Hairline = Color(0x141C2A20)
    val Shadow = Color(0x1F16311F)

    val Emerald = Color(0xFF1FA75B)
    val EmeraldDeep = Color(0xFF137F45)
    val EmeraldSoft = Color(0xFFDCF2E4)
    val EmeraldLight = Color(0xFF8FD9AC)

    val Amber = Color(0xFFE8A33D)
    val AmberSoft = Color(0xFFFBF0DC)

    val TextPrimary = Color(0xFF16211A)
    val TextSecondary = Color(0xFF62736A)
    val TextTertiary = Color(0xFF93A29A)
    val OnEmerald = Color(0xFFFFFFFF)

    val Lavender = Color(0xFF9C8CF0)
    val LavenderSoft = Color(0xFFEDE9FD)
    val Sky = Color(0xFF5B9BF3)
    val SkySoft = Color(0xFFE4EEFD)
    val Blush = Color(0xFFEF8F8F)
    val BlushSoft = Color(0xFFFCE7E7)
    val Cream = Color(0xFFDDAF52)
    val CreamSoft = Color(0xFFFBF2DD)
    val Slate = Color(0xFF7C8B84)
    val SlateSoft = Color(0xFFEDF1EE)

    /** Pastel pairs used for row icons, mirroring the reference settings screen. */
    val pastels = listOf(
        EmeraldSoft to Emerald,
        LavenderSoft to Lavender,
        CreamSoft to Cream,
        SkySoft to Sky,
        BlushSoft to Blush,
        SlateSoft to Slate
    )
}

/**
 * Every dimension in the radial shell is authored on a 910 x 505 design canvas
 * and multiplied by the current factor, so the composition keeps its proportions
 * on any landscape phone or tablet.
 */
data class RadialScale(val factor: Float) {
    /** Accepts Int, Float and Double design units so call sites stay terse. */
    fun d(value: Number): Dp = (value.toFloat() * factor).dp
}

val LocalRadialScale = staticCompositionLocalOf { RadialScale(1f) }
