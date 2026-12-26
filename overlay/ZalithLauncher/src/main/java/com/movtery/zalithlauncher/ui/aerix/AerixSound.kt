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

import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import com.movtery.zalithlauncher.R

/**
 * Tiny low-latency UI sound engine: a soft tap on every capsule, an airy whoosh
 * when a page changes and a two note chime when a game launch is handed over.
 */
class AerixSound(private val pool: SoundPool) {
    internal var tapId: Int = 0
    internal var whooshId: Int = 0
    internal var launchId: Int = 0

    var enabled: Boolean = true

    private fun play(id: Int, volume: Float) {
        if (!enabled || id == 0) return
        runCatching { pool.play(id, volume, volume, 1, 0, 1f) }
    }

    fun tap() = play(tapId, 0.5f)

    fun whoosh() = play(whooshId, 0.42f)

    fun launch() = play(launchId, 0.68f)

    internal fun release() = runCatching { pool.release() }
}

val LocalAerixSound = staticCompositionLocalOf<AerixSound?> { null }

@Composable
fun rememberAerixSound(): AerixSound {
    val context = LocalContext.current
    val sound = remember(context) {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val pool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(attributes)
            .build()
        AerixSound(pool).also { engine ->
            engine.tapId = pool.load(context, R.raw.aerix_tap, 1)
            engine.whooshId = pool.load(context, R.raw.aerix_whoosh, 1)
            engine.launchId = pool.load(context, R.raw.aerix_launch, 1)
        }
    }
    DisposableEffect(sound) {
        onDispose { sound.release() }
    }
    return sound
}
