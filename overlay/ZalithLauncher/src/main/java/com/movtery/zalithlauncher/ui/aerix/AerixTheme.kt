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
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.movtery.zalithlauncher.R

/** A colour set for the glass shell. */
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
        // Aerix Plus direction (copied Nemesis layout): white boxes, #e8141b red,
        // near-black ink. Keep first: byId() falls back to it and
        // LocalAerixPalette defaults to it.
        AerixPalette(
            id = "aerixplus",
            label = "Aerix Plus",
            background = Color(0xFFFFFBFB),
            backgroundAlt = Color(0xFFFFECEC),
            primary = Color(0xFFE8141B),
            primaryAlt = Color(0xFFFF4141),
            onPrimary = Color.White,
            text = Color(0xFF1A1A1A),
            textMuted = Color(0xFF777777)
        ),
        // Previous approved direction (v9-final-sunset mockups): warm cream sunset,
        // burnt-orange primary. Still selectable in Settings.
        AerixPalette(
            id = "sunset",
            label = "Sunset",
            background = Color(0xFFFFF4E6),
            backgroundAlt = Color(0xFFFFE7CF),
            primary = Color(0xFFE85D1F),
            primaryAlt = Color(0xFFFF9E3D),
            onPrimary = Color.White,
            text = Color(0xFF3B2416),
            textMuted = Color(0xFF9A7B66)
        ),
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

    /**
     * Builds a palette around a wallpaper colour, so the theme follows the background.
     * Light-first (cream surfaces, brown ink) so wallpaper-following can never reintroduce
     * the old dark glass look over the sunset-white cards.
     */
    fun fromTint(tint: Color): AerixPalette {
        fun mix(a: Color, b: Color, t: Float) = Color(
            red = a.red + (b.red - a.red) * t,
            green = a.green + (b.green - a.green) * t,
            blue = a.blue + (b.blue - a.blue) * t
        )
        val cream = Color(0xFFFFFBFB)
        val background = mix(cream, tint, 0.22f)
        val alt = mix(cream, tint, 0.38f)
        // Vivid-enough version of the tint for buttons; fall back to Aerix Plus red when the
        // tint is nearly black/white so primary actions always read as Aerix red family.
        val vivid = mix(tint, Color(0xFFE8141B), 0.35f)
        val primary = if (tint.luminance() in 0.12f..0.85f) vivid else Color(0xFFE8141B)
        return AerixPalette(
            id = "wallpaper",
            label = "Wallpaper",
            background = background,
            backgroundAlt = alt,
            primary = primary,
            primaryAlt = mix(primary, Color(0xFFFF4141), 0.45f),
            onPrimary = Color.White,
            text = Color(0xFF1A1A1A),
            textMuted = mix(Color(0xFF777777), tint, 0.25f)
        )
    }

    private fun Color.luminance(): Float = 0.299f * red + 0.587f * green + 0.114f * blue
}

/** Everything the shell remembers between launches. */
object AerixSession {
    private const val PREFS = "aerix_glass"
    private var prefs: android.content.SharedPreferences? = null

    var paletteId by mutableStateOf("aerixplus")
        private set
    var soundEnabled by mutableStateOf(true)
        private set
    var animationsEnabled by mutableStateOf(true)
        private set
    var blurStrength by mutableFloatStateOf(0.7f)
        private set

    /** Applied wallpaper. */
    var wallpaperPath by mutableStateOf<String?>(null)
        private set
    var wallpaperIsVideo by mutableStateOf(false)
        private set
    var wallpaperTint by mutableStateOf<Int?>(null)
        private set
    /** Identifier of the gallery entry the wallpaper came from, so the gallery can show "Applied". */
    var wallpaperOrigin by mutableStateOf<String?>(null)
        private set
    var followWallpaperTint by mutableStateOf(true)
        private set

    /** Dashboard tuning. */
    var backgroundDim by mutableFloatStateOf(0.30f)
        private set
    var railIconSize by mutableFloatStateOf(46f)
        private set
    var showWordmark by mutableStateOf(true)
        private set
    var showRail by mutableStateOf(true)
        private set
    var showVersionChip by mutableStateOf(true)
        private set
    var showPlay by mutableStateOf(true)
        private set

    /** Dashboard widgets and editing state. */
    var widgets by mutableStateOf<List<AerixWidget>>(emptyList())
    var editing by mutableStateOf(false)
    var selectedWidgetId by mutableStateOf<String?>(null)

    fun toggleEditing() {
        editing = !editing
        if (!editing) selectedWidgetId = null
    }

    var splashShown = false

    val palette: AerixPalette
        get() {
            val tint = wallpaperTint
            return if (followWallpaperTint && tint != null) {
                AerixPalettes.fromTint(Color(tint))
            } else {
                AerixPalettes.byId(paletteId)
            }
        }

    fun attach(context: Context) {
        if (prefs != null) return
        val store = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = store
        // One-time migration to the Aerix Plus default: installs still carrying an older
        // default land on Aerix Plus (white/red, matching the home layout) once; any
        // choice made afterwards is respected and every palette stays selectable.
        if (!store.getBoolean("aerixPlusDefaultApplied", false)) {
            paletteId = "aerixplus"
            store.edit()
                .putString("palette", "aerixplus")
                .putBoolean("followTint", false)
                .putBoolean("sunsetDefaultApplied", true)
                .putBoolean("aerixPlusDefaultApplied", true)
                .apply()
        } else {
            paletteId = AerixPalettes.byId(store.getString("palette", "aerixplus") ?: "aerixplus").id
        }
        soundEnabled = store.getBoolean("sound", true)
        animationsEnabled = store.getBoolean("animations", true)
        blurStrength = store.getFloat("blur", 0.7f)
        wallpaperPath = store.getString("wallpaper", null)
        wallpaperIsVideo = store.getBoolean("wallpaperVideo", false)
        wallpaperTint = store.getInt("wallpaperTint", 0).takeIf { it != 0 }
        wallpaperOrigin = store.getString("wallpaperOrigin", null)
        followWallpaperTint = store.getBoolean("followTint", true)
        backgroundDim = store.getFloat("dim", 0.30f)
    }

    fun setPalette(id: String) {
        paletteId = AerixPalettes.byId(id).id
        followWallpaperTint = false
        prefs?.edit()?.putString("palette", paletteId)?.putBoolean("followTint", false)?.apply()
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

    fun setDim(value: Float) {
        backgroundDim = value.coerceIn(0f, 0.85f)
        prefs?.edit()?.putFloat("dim", backgroundDim)?.apply()
    }

    fun updateRailIconSize(value: Float) {
        railIconSize = value.coerceIn(36f, 64f)
    }

    fun setWallpaper(path: String?, isVideo: Boolean, tint: Int?, origin: String? = null) {
        wallpaperPath = path
        wallpaperIsVideo = isVideo
        wallpaperTint = tint
        wallpaperOrigin = origin
        prefs?.edit()
            ?.putString("wallpaper", path)
            ?.putBoolean("wallpaperVideo", isVideo)
            ?.putInt("wallpaperTint", tint ?: 0)
            ?.putString("wallpaperOrigin", origin)
            ?.apply()
    }

    fun setFollowTint(enabled: Boolean) {
        followWallpaperTint = enabled
        prefs?.edit()?.putBoolean("followTint", enabled)?.apply()
    }

    fun toggleWordmark() { showWordmark = !showWordmark }
    fun toggleRail() { showRail = !showRail }
    fun toggleVersionChip() { showVersionChip = !showVersionChip }
    fun togglePlay() { showPlay = !showPlay }
}

/** Spring specs tuned to feel like Zalith's own Material motion. */
object AerixMotion {
    /** Bouncy press squash (0.955x) — the signature Zalith 2 feel, kept on every tap target. */
    val press: SpringSpec<Float> = spring(dampingRatio = 0.42f, stiffness = 780f)
    val enter: SpringSpec<Float> = spring(dampingRatio = 0.78f, stiffness = 420f)

    /** Carousel page settles: slightly under-damped so the centre card lands with a soft bounce. */
    val page: SpringSpec<Float> = spring(dampingRatio = 0.72f, stiffness = 380f)
    val settle: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessLow
    )
}

enum class AerixRoute {
    HOME, DISCOVER, AI, AI_SETTINGS, AI_HISTORY,
    LIBRARY, ACCOUNTS, SETTINGS, BACKGROUNDS, WALLPAPERS, EDIT,
    INSTANCE, MODS, PACKS, WORLDS, SCREENSHOTS, SERVERS, STORAGE, LOGS
}

/** The destinations that live in the bottom-left rail. */
enum class AerixTab(val route: AerixRoute, val label: String, val icon: Int) {
    HOME(AerixRoute.HOME, "Home", R.drawable.aerix_ic_home),
    DISCOVER(AerixRoute.DISCOVER, "Discover", R.drawable.aerix_ic_spark),
    AI(AerixRoute.AI, "AI", R.drawable.aerix_ic_ai),
    LIBRARY(AerixRoute.LIBRARY, "Library", R.drawable.aerix_ic_grid),
    ACCOUNTS(AerixRoute.ACCOUNTS, "Accounts", R.drawable.aerix_ic_shirt),
    SETTINGS(AerixRoute.SETTINGS, "Settings", R.drawable.aerix_ic_tune)
}

val LocalAerixPalette = staticCompositionLocalOf { AerixPalettes.all.first() }

/** Neutral surface tokens kept for the download panel. Aerix Plus values (light-first). */
object AerixColors {
    val Surface: Color = Color(0xF2FFFFFF)
    val TextPrimary: Color = Color(0xFF1A1A1A)
    val TextSecondary: Color = Color(0xFF777777)
    val Border: Color = Color(0x33E8141B)
    val Emerald: Color = Color(0xFFE8141B)
    val InputBg: Color = Color(0x14E8141B)
}
