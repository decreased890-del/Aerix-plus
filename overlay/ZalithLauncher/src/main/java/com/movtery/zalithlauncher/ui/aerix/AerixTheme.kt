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

import android.content.Context
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.movtery.zalithlauncher.R

/**
 * A colour set for the glass shell. Every screen reads these from
 * [LocalAerixPalette], so switching the palette in Settings repaints the whole
 * launcher instantly without a restart.
 */
data class AerixPalette(
    val id: String,
    val label: String,
    val background: Color,
    val backgroundAlt: Color,
    val primary: Color,
    val primaryAlt: Color,
    val onPrimary: Color,
    val text: Color,
    val textMuted: Color
)

object AerixPalettes {
    val all: List<AerixPalette> = listOf(
        AerixPalette(
            id = "violet",
            label = "Violet",
            background = Color(0xFF180F2C),
            backgroundAlt = Color(0xFF261747),
            primary = Color(0xFF8B5CFF),
            primaryAlt = Color(0xFFB785FF),
            onPrimary = Color.White,
            text = Color(0xFFF4EFFF),
            textMuted = Color(0xFFBFB2DE)
        ),
        AerixPalette(
            id = "blue",
            label = "Ocean",
            background = Color(0xFF08131F),
            backgroundAlt = Color(0xFF102640),
            primary = Color(0xFF4C8DFF),
            primaryAlt = Color(0xFF7FB6FF),
            onPrimary = Color.White,
            text = Color(0xFFEAF3FF),
            textMuted = Color(0xFFA6BEDC)
        ),
        AerixPalette(
            id = "teal",
            label = "Lagoon",
            background = Color(0xFF04181A),
            backgroundAlt = Color(0xFF0B2E30),
            primary = Color(0xFF2FD3C0),
            primaryAlt = Color(0xFF6FE9D8),
            onPrimary = Color(0xFF02201D),
            text = Color(0xFFE8FFFB),
            textMuted = Color(0xFF9BC4BE)
        ),
        AerixPalette(
            id = "amber",
            label = "Ember",
            background = Color(0xFF170F05),
            backgroundAlt = Color(0xFF2A1B08),
            primary = Color(0xFFFFB020),
            primaryAlt = Color(0xFFFFCF68),
            onPrimary = Color(0xFF201400),
            text = Color(0xFFFFF4E2),
            textMuted = Color(0xFFCBB395)
        ),
        AerixPalette(
            id = "magenta",
            label = "Bloom",
            background = Color(0xFF190817),
            backgroundAlt = Color(0xFF2E0E24),
            primary = Color(0xFFFF4FA3),
            primaryAlt = Color(0xFFFF8DC2),
            onPrimary = Color.White,
            text = Color(0xFFFFEEF6),
            textMuted = Color(0xFFD3A8C1)
        ),
        AerixPalette(
            id = "smoke",
            label = "Smoke",
            background = Color(0xFF0C0D10),
            backgroundAlt = Color(0xFF1A1C21),
            primary = Color(0xFFE9EBF2),
            primaryAlt = Color(0xFFFFFFFF),
            onPrimary = Color(0xFF14151A),
            text = Color(0xFFF3F4F8),
            textMuted = Color(0xFFA2A6B2)
        )
    )

    fun byId(id: String): AerixPalette = all.firstOrNull { it.id == id } ?: all.first()
}

/** Everything the shell remembers between launches. */
object AerixSession {
    private const val PREFS = "aerix_glass"
    private var prefs: android.content.SharedPreferences? = null

    var paletteId by mutableStateOf("violet")
        private set
    var soundEnabled by mutableStateOf(true)
        private set
    var animationsEnabled by mutableStateOf(true)
        private set
    var blurStrength by mutableFloatStateOf(0.7f)
        private set

    var splashShown = false

    val palette: AerixPalette get() = AerixPalettes.byId(paletteId)

    fun attach(context: Context) {
        if (prefs != null) return
        val store = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = store
        paletteId = AerixPalettes.byId(store.getString("palette", "violet") ?: "violet").id
        soundEnabled = store.getBoolean("sound", true)
        animationsEnabled = store.getBoolean("animations", true)
        blurStrength = store.getFloat("blur", 0.7f)
    }

    fun setPalette(id: String) {
        paletteId = AerixPalettes.byId(id).id
        prefs?.edit()?.putString("palette", paletteId)?.apply()
    }

    fun setSound(enabled: Boolean) {
        soundEnabled = enabled
        prefs?.edit()?.putBoolean("sound", enabled)?.apply()
    }

    fun setAnimations(enabled: Boolean) {
        animationsEnabled = enabled
        prefs?.edit()?.putBoolean("animations", enabled)?.apply()
    }

    fun setBlur(value: Float) {
        blurStrength = value.coerceIn(0f, 1f)
        prefs?.edit()?.putFloat("blur", blurStrength)?.apply()
    }
}

/** Spring specs tuned to feel like Zalith's own Material motion: quick, a little bouncy. */
object AerixMotion {
    val press: androidx.compose.animation.core.SpringSpec<Float> =
        spring(dampingRatio = 0.42f, stiffness = 780f)

    val enter: androidx.compose.animation.core.SpringSpec<Float> = spring(
        dampingRatio = 0.78f,
        stiffness = 420f
    )

    val settle: androidx.compose.animation.core.SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessLow
    )
}

enum class AerixRoute {
    HOME, DISCOVER, LIBRARY, ACCOUNTS, SETTINGS,
    INSTANCE, MODS, PACKS, WORLDS, SCREENSHOTS, SERVERS, STORAGE, LOGS
}

/** The four destinations that live in the bottom-left rail. */
enum class AerixTab(val route: AerixRoute, val label: String, val icon: Int) {
    DISCOVER(AerixRoute.DISCOVER, "Discover", R.drawable.aerix_ic_spark),
    LIBRARY(AerixRoute.LIBRARY, "Library", R.drawable.aerix_ic_grid),
    ACCOUNTS(AerixRoute.ACCOUNTS, "Accounts", R.drawable.aerix_ic_shirt),
    SETTINGS(AerixRoute.SETTINGS, "Settings", R.drawable.aerix_ic_tune)
}

val LocalAerixPalette = staticCompositionLocalOf { AerixPalettes.all.first() }

/**
 * Neutral surface tokens kept for the download panel and any upstream widget
 * that still asks for named colours.
 */
object AerixColors {
    val Surface: Color = Color(0xE61A1C21)
    val TextPrimary: Color = Color(0xFFF3F4F8)
    val TextSecondary: Color = Color(0xFFA2A6B2)
    val Border: Color = Color(0x33FFFFFF)
    val Emerald: Color = Color(0xFF8B5CFF)
    val InputBg: Color = Color(0x1FFFFFFF)
}
