/*
 * Aerix Launcher plus — design tokens for the radial light shell
 * Built on Zalith Launcher 2 (GPL-3.0)
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Material token bridge.
 *
 * The radial shell paints its own light "field" surfaces, and these values keep
 * every upstream screen that still uses Material colours in the same world:
 * warm off-white paper, white panels, a single emerald accent.
 */
object AerixColors {
    val Background = Color(0xFFF7FAF7)
    val Rail = Color(0xFFEFF5F0)
    val Surface = Color(0xFFFFFFFF)
    val Card = Color(0xFFFFFFFF)
    val CardHover = Color(0xFFF0F6F1)
    val InputBg = Color(0xFFF3F8F4)
    val Border = Color(0x1A1C2A20)
    val BorderLight = Color(0x1A1C2A20)

    val Emerald = Color(0xFF1FA75B)
    val EmeraldPressed = Color(0xFF178A4A)
    val EmeraldContainer = Color(0xFFDCF2E4)
    val EmeraldOnContainer = Color(0xFF0F5F35)
    val OnEmerald = Color(0xFFFFFFFF)

    val TextPrimary = Color(0xFF16211A)
    val TextSecondary = Color(0xFF62736A)
    val TextTertiary = Color(0xFF93A29A)

    val Danger = Color(0xFFE05B5B)
    val Warning = Color(0xFFE8A33D)
    val Info = Color(0xFF5B9BF3)

    val AccentBlue = Color(0xFF5B9BF3)
    val AccentPurple = Color(0xFF9C8CF0)
    val AccentAmber = Color(0xFFE8A33D)

    val CardRadius = 26.dp
    val TopBarHeight = 46.dp
    val RailWidth = 64.dp
}
