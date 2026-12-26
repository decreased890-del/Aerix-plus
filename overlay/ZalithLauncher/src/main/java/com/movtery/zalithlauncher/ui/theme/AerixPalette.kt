/*
 * Aerix Launcher plus — reference-matched Android design tokens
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

object AerixColors {
    val Background = Color(0xFF16181C)
    val Rail = Color(0xFF121417)
    val Surface = Color(0xFF1B1E23)
    val Card = Color(0xFF23262D)
    val CardHover = Color(0xFF2A2E37)
    val InputBg = Color(0xFF181A20)
    val Border = Color(0xFF32363E)
    val BorderLight = Color(0xFFD7DCE2)

    val Emerald = Color(0xFF1BD96A)
    val EmeraldPressed = Color(0xFF15B858)
    val EmeraldContainer = Color(0xFF0E3A22)
    val EmeraldOnContainer = Color(0xFF6EF5A2)
    val OnEmerald = Color(0xFF062010)

    val TextPrimary = Color(0xFFF2F4F7)
    val TextSecondary = Color(0xFF9CA3AF)
    val TextTertiary = Color(0xFF6B7280)

    val Danger = Color(0xFFEF4444)
    val Warning = Color(0xFFF59E0B)
    val Info = Color(0xFF38BDF8)

    val AccentBlue = Color(0xFF3B82F6)
    val AccentPurple = Color(0xFF8B5CF6)
    val AccentAmber = Color(0xFFF59E0B)

    val CardRadius = 14.dp
    val TopBarHeight = 46.dp
    val RailWidth = 64.dp
}

/**
 * Exact tokens sampled from the supplied reference dashboard.
 *
 * The launcher draws dark frosted-glass surfaces on top of a full-bleed
 * Minecraft scene, so every surface colour carries an alpha channel.
 */
object AerixSkin {
    /** Dark glass body of a dashboard / list card. */
    val Glass = Color(0xB2121610)
    val GlassStrong = Color(0xD60E120C)
    val GlassSoft = Color(0x99101410)

    /** 1px light border used by every glass card. */
    val GlassBorder = Color(0x2EFFFFFF)
    val GlassBorderSoft = Color(0x1FFFFFFF)

    /** Left icon rail. */
    val RailFill = Color(0xC910130B)
    val RailBorder = Color(0x24FFFFFF)
    val RailItem = Color(0x33FFFFFF)
    val RailItemSelected = Color(0x59FFFFFF)

    /** Bottom navigation pill bar. */
    val BottomFill = Color(0xC00B0E09)
    val BottomBorder = Color(0x1FFFFFFF)
    val BottomItemSelected = Color(0xD93A3B22)
    val BottomItemSelectedBorder = Color(0x26FFFFFF)

    /** Emerald launch action, sampled at rgb(101,199,99). */
    val Launch = Color(0xFF65C763)
    val LaunchPressed = Color(0xFF57B257)
    val LaunchContent = Color(0xFF0D1509)

    /** Teal "MANAGE ..." action links. */
    val Manage = Color(0xFF38C7AA)

    val TextPrimary = Color(0xFFF4F7F1)
    val TextSecondary = Color(0xFFCFD8CB)
    val TextMuted = Color(0xFFA6B2A2)

    val MetaIcon = Color(0xFFE7EDE3)
    val Divider = Color(0x26FFFFFF)

    val Warning = Color(0xFFF59E0B)
    val ChipFill = Color(0x6610140C)
    val ChipBorder = Color(0x24FFFFFF)

    /** Mod badge palette taken from the reference "231 Mods enabled" row. */
    val ModBadges = listOf(
        Color(0xFFDCE35B),
        Color(0xFFB15BDC),
        Color(0xFF8ED4C9),
        Color(0xFF6FCF4E),
        Color(0xFFD65B8F),
        Color(0xFFE76F51),
        Color(0xFFE9A23B),
        Color(0xFFE9C93B),
        Color(0xFF9AA0A6)
    )
}
