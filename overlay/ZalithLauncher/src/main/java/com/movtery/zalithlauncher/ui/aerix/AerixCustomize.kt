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
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.version.installed.Version
import java.io.File

private val WALLPAPER_SITES = listOf(
    Triple("Wallsflow", "Static Minecraft wallpapers", "https://wallsflow.com/tags/minecraft/"),
    Triple("Desktophut", "Live and animated wallpapers", "https://www.desktophut.com/tag/minecraft"),
    Triple("MoeWalls", "Animated Minecraft loops", "https://moewalls.com/tag/minecraft/"),
    Triple("MotionBGs", "High resolution motion backgrounds", "https://motionbgs.com/tag:minecraft/")
)

@Composable
fun BackgroundsPage(
    version: Version?,
    actions: AerixActions,
    onNavigate: (AerixRoute) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalAerixPalette.current
    val context = LocalContext.current
    var status by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            status = if (applyWallpaper(context, uri, isVideo = false)) "Wallpaper applied" else "Could not read that image"
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            status = if (applyWallpaper(context, uri, isVideo = true)) "Video wallpaper applied" else "Could not read that video"
        }
    }

    AerixFrame(
        version = version,
        title = "Backgrounds",
        onBack = onBack,
        selected = AerixRoute.BACKGROUNDS,
        onSelectTab = onNavigate,
        playLabel = "Play",
        playEnabled = true,
        onPlay = {
            if (version != null) actions.launch(version) else actions.notify("Choose an instance first")
        },
        topTrailing = {
            GlassCapsule(
                text = "Import",
                iconRes = R.drawable.aerix_ic_layers,
                onClick = { imagePicker.launch("image/*") }
            )
        }
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { SectionLabelText("From your device") }
            item {
                GlassRow(
                    title = "Import image",
                    caption = "PNG or JPG at full resolution",
                    leading = { SmallIcon(R.drawable.aerix_ic_layers) },
                    trailing = { Chevron(color = palette.textMuted) },
                    onClick = { imagePicker.launch("image/*") }
                )
            }
            item {
                GlassRow(
                    title = "Import video",
                    caption = "MP4 loop, muted, no quality loss",
                    leading = { SmallIcon(R.drawable.aerix_ic_monitor) },
                    trailing = { Chevron(color = palette.textMuted) },
                    onClick = { videoPicker.launch("video/*") }
                )
            }
            item {
                GlassRow(
                    title = "Online gallery",
                    caption = "Thumbnails from all four sites inside the app",
                    leading = { SmallIcon(R.drawable.aerix_ic_store) },
                    trailing = { Chevron(color = palette.textMuted) },
                    onClick = { onNavigate(AerixRoute.WALLPAPERS) }
                )
            }
            item { SectionLabelText("Wallpaper sites") }
            items(WALLPAPER_SITES) { site ->
                GlassRow(
                    title = site.first,
                    caption = site.second,
                    leading = { SmallIcon(R.drawable.aerix_ic_store) },
                    trailing = { Chevron(color = palette.textMuted) },
                    onClick = { actions.openWeb(site.third) }
                )
            }
            item { SectionLabelText("Theme") }
            item {
                GlassRow(
                    title = "Follow wallpaper colour",
                    caption = if (AerixSession.followWallpaperTint) "Launcher tints to the wallpaper" else "Using the palette picked in Settings",
                    trailing = {
                        Switch(
                            checked = AerixSession.followWallpaperTint,
                            onCheckedChange = { AerixSession.setFollowTint(it) }
                        )
                    }
                )
            }
            item {
                GlassRow(
                    title = "Use instance art",
                    caption = "Clears the wallpaper and blurs the selected instance icon",
                    onClick = {
                        AerixSession.setWallpaper(null, false, null)
                        status = "Back to instance art"
                    }
                )
            }
            status?.let { message ->
                item {
                    Text(
                        text = message,
                        color = palette.textMuted,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EditDashboardPage(
    version: Version?,
    actions: AerixActions,
    onNavigate: (AerixRoute) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalAerixPalette.current
    var dim by remember { mutableFloatStateOf(AerixSession.backgroundDim) }
    var blur by remember { mutableFloatStateOf(AerixSession.blurStrength) }
    var iconSize by remember { mutableFloatStateOf(AerixSession.railIconSize) }

    AerixFrame(
        version = version,
        title = "Edit dashboard",
        onBack = onBack,
        selected = AerixRoute.EDIT,
        onSelectTab = onNavigate,
        playLabel = "Play",
        playEnabled = true,
        onPlay = {
            if (version != null) actions.launch(version) else actions.notify("Choose an instance first")
        }
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlassPanel(modifier = Modifier.weight(1f).fillMaxHeight(), strong = true) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Show on dashboard",
                        color = palette.text,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    ToggleRow("Wordmark", AerixSession.showWordmark) { AerixSession.toggleWordmark() }
                    ToggleRow("Bottom rail", AerixSession.showRail) { AerixSession.toggleRail() }
                    ToggleRow("Instance chip", AerixSession.showVersionChip) { AerixSession.toggleVersionChip() }
                    ToggleRow("Play button", AerixSession.showPlay) { AerixSession.togglePlay() }
                    Spacer(Modifier.weight(1f))
                    GlassCapsule(
                        text = "Backgrounds",
                        modifier = Modifier.fillMaxWidth(),
                        primary = true,
                        onClick = { onNavigate(AerixRoute.BACKGROUNDS) }
                    )
                }
            }

            GlassPanel(modifier = Modifier.weight(1f).fillMaxHeight()) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Appearance",
                        color = palette.text,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    SectionLabelText("Background dim")
                    Slider(
                        value = dim,
                        onValueChange = {
                            dim = it
                            AerixSession.setDim(it)
                        },
                        valueRange = 0f..0.85f
                    )
                    SectionLabelText("Glass blur")
                    Slider(
                        value = blur,
                        onValueChange = {
                            blur = it
                            AerixSession.setBlur(it)
                        },
                        valueRange = 0f..1f
                    )
                    SectionLabelText("Rail icon size")
                    Slider(
                        value = iconSize,
                        onValueChange = {
                            iconSize = it
                            AerixSession.updateRailIconSize(it)
                        },
                        valueRange = 36f..64f
                    )
                    Spacer(Modifier.weight(1f))
                    GlassCapsule(
                        text = "Reset to defaults",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            AerixSession.setDim(0.30f)
                            AerixSession.setBlur(0.7f)
                            AerixSession.updateRailIconSize(46f)
                            dim = 0.30f
                            blur = 0.7f
                            iconSize = 46f
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: () -> Unit) {
    val palette = LocalAerixPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = palette.text,
            fontSize = 13.sp,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = { onChange() })
    }
}

@Composable
private fun SectionLabelText(text: String) {
    Text(
        text = text.uppercase(),
        color = LocalAerixPalette.current.textMuted,
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.sp
    )
}

@Composable
private fun SmallIcon(iconRes: Int) {
    androidx.compose.material3.Icon(
        painter = androidx.compose.ui.res.painterResource(iconRes),
        contentDescription = null,
        tint = LocalAerixPalette.current.primary,
        modifier = Modifier.size(20.dp)
    )
}

/**
 * Copies a picked media uri into app storage without touching the bytes (so imports keep their
 * original resolution). Writes through a temporary file first: a half-written wallpaper would
 * otherwise leave the launcher with a broken background.
 */
fun copyPickedMedia(context: Context, uri: Uri, isVideo: Boolean): File? = runCatching {
    val stamp = System.currentTimeMillis().toString(36)
    val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull().orEmpty()
    val extension = when {
        !isVideo -> "img"
        mime.contains("webm", true) || mime.contains("matroska", true) -> "webm"
        else -> "mp4"
    }
    val target = File(context.filesDir, "aerix_wallpaper_$stamp.$extension")
    val temp = File(context.filesDir, "aerix_wallpaper_$stamp.part")
    context.contentResolver.openInputStream(uri)?.use { input ->
        temp.outputStream().use { output -> input.copyTo(output) }
    } ?: return null
    if (!temp.isFile || temp.length() < 512L) {
        temp.delete()
        return null
    }
    if (!temp.renameTo(target)) {
        temp.copyTo(target, overwrite = true)
        temp.delete()
    }
    // A new file name per import keeps the player and the bitmap cache from serving the old media.
    context.filesDir.listFiles()?.forEach { file ->
        if (file != target && file.name.startsWith("aerix_wallpaper")) {
            runCatching { file.delete() }
        }
    }
    target
}.getOrNull()

/** Copies the picked media into app storage and applies it, extracting a theme colour for images. */
private fun applyWallpaper(context: Context, uri: Uri, isVideo: Boolean): Boolean {
    val file = copyPickedMedia(context, uri, isVideo) ?: return false
    val tint = if (isVideo) null else averageTint(file)
    AerixSession.setWallpaper(file.absolutePath, isVideo, tint, origin = null)
    return true
}

/** Dominant colour of a bitmap, sampled coarsely so this stays instant on big images. */
fun averageTint(file: File): Int? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    var sample = 1
    while (bounds.outWidth / sample > 96) sample *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    val bitmap: Bitmap = BitmapFactory.decodeFile(file.absolutePath, options) ?: return null
    var r = 0L
    var g = 0L
    var b = 0L
    var count = 0L
    val stepX = (bitmap.width / 48).coerceAtLeast(1)
    val stepY = (bitmap.height / 48).coerceAtLeast(1)
    var y = 0
    while (y < bitmap.height) {
        var x = 0
        while (x < bitmap.width) {
            val pixel = bitmap.getPixel(x, y)
            val pr = (pixel shr 16) and 0xFF
            val pg = (pixel shr 8) and 0xFF
            val pb = pixel and 0xFF
            if (pr + pg + pb > 90) {
                r += pr
                g += pg
                b += pb
                count++
            }
            x += stepX
        }
        y += stepY
    }
    bitmap.recycle()
    if (count == 0L) return null
    val ar = (r / count).toInt()
    val ag = (g / count).toInt()
    val ab = (b / count).toInt()
    (0xFF shl 24) or (ar shl 16) or (ag shl 8) or ab
}.getOrNull()
