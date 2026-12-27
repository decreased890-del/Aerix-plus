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
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.game.version.installed.Version
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** A wallpaper that can be previewed, downloaded and applied. */
data class AerixWallpaperItem(
    val title: String,
    val preview: String,
    val full: String,
    val video: Boolean
)

enum class AerixWallpaperSource(
    val label: String,
    val page: String,
    val host: String,
    val videos: Boolean
) {
    WALLSFLOW("Wallsflow", "https://wallsflow.com/tags/minecraft/", "wallsflow.com", false),
    DESKTOPHUT("Desktophut", "https://www.desktophut.com/tag/minecraft", "desktophut.com", true),
    MOEWALLS("MoeWalls", "https://moewalls.com/tag/minecraft/", "moewalls.com", true),
    MOTIONBGS("MotionBGs", "https://motionbgs.com/tag:minecraft/", "motionbgs.com", true)
}

object AerixWallpapers {

    /** Fetches a tag page and pulls the media links out of it. */
    suspend fun fetch(source: AerixWallpaperSource): List<AerixWallpaperItem> =
        withContext(Dispatchers.IO) {
            runCatching {
                val html = httpGet(source.page)
                val regex = Regex(
                    "(?:https?:)?//[^\"'\\s\\\\)]+?\\.(?:jpg|jpeg|png|webp|mp4)",
                    RegexOption.IGNORE_CASE
                )
                val seen = LinkedHashSet<String>()
                regex.findAll(html).forEach { match ->
                    var url = match.value
                    if (url.startsWith("//")) url = "https:$url"
                    if (url.contains(source.host)) seen.add(url)
                }
                seen.map { url ->
                    AerixWallpaperItem(
                        title = url.substringAfterLast('/').substringBefore('?'),
                        preview = url,
                        full = url,
                        video = url.endsWith(".mp4", true)
                    )
                }.take(48)
            }.getOrDefault(emptyList())
        }

    /** Downloads to app storage; images keep their original resolution. */
    suspend fun download(
        item: AerixWallpaperItem,
        context: Context
    ): File? = withContext(Dispatchers.IO) {
        runCatching {
            val target = File(
                context.filesDir,
                if (item.video) "aerix_wallpaper.mp4" else "aerix_wallpaper.img"
            )
            URL(item.full).openStream().use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
            target
        }.getOrNull()
    }

    private fun httpGet(url: String): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 12000
        connection.readTimeout = 15000
        connection.instanceFollowRedirects = true
        connection.setRequestProperty(
            "User-Agent",
            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122 Mobile Safari/537.36"
        )
        connection.setRequestProperty("Accept", "text/html,image/webp,*/*")
        connection.setRequestProperty("Accept-Encoding", "identity")
        return connection.inputStream.bufferedReader().use { it.readText() }
    }
}

@Composable
fun NetworkThumb(url: String, modifier: Modifier = Modifier) {
    val bitmap by produceState<ImageBitmap?>(initialValue = null, url) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val connection = URL(url).openConnection() as HttpURLConnection
                connection.connectTimeout = 10000
                connection.readTimeout = 12000
                connection.setRequestProperty("Accept-Encoding", "identity")
                val bytes = connection.inputStream.use { it.readBytes() }
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                var sample = 1
                while (bounds.outWidth / sample > 420) sample *= 2
                val options = BitmapFactory.Options().apply { inSampleSize = sample }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)?.asImageBitmap()
            }.getOrNull()
        }
    }
    val image = bitmap
    if (image != null) {
        Image(
            bitmap = image,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(Color.White.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = LocalAerixPalette.current.primary
            )
        }
    }
}

@Composable
fun WallpaperGalleryPage(
    version: Version?,
    actions: AerixActions,
    onNavigate: (AerixRoute) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalAerixPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var source by remember { mutableStateOf(AerixWallpaperSource.WALLSFLOW) }
    var items by remember { mutableStateOf<List<AerixWallpaperItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf<String?>(null) }
    var applying by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(source) {
        loading = true
        message = null
        items = AerixWallpapers.fetch(source)
        loading = false
        if (items.isEmpty()) {
            message = "Could not read ${source.label}. Use Open site to browse it in the browser."
        }
    }

    AerixFrame(
        version = version,
        title = "Wallpapers",
        onBack = onBack,
        selected = AerixRoute.WALLPAPERS,
        onSelectTab = onNavigate,
        playLabel = "Play",
        playEnabled = version != null,
        onPlay = {
            if (version != null) actions.launch(version) else actions.notify("Choose an instance first")
        },
        topTrailing = {
            GlassCapsule(
                text = "Open site",
                onClick = { actions.openWeb(source.page) }
            )
        }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AerixWallpaperSource.entries.forEach { entry ->
                    val active = entry == source
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (active) palette.primary.copy(alpha = 0.55f)
                                else Color.White.copy(alpha = 0.12f)
                            )
                            .aerixClickable {
                                source = entry
                            }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = entry.label,
                            color = palette.text,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))

            when {
                loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = palette.primary, strokeWidth = 2.dp)
                }

                items.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = message ?: "Nothing found",
                        color = palette.textMuted,
                        fontSize = 12.sp
                    )
                }

                else -> LazyVerticalGrid(
                    columns = GridCells.Adaptive(170.dp),
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items) { item ->
                        val applied = AerixSession.wallpaperPath != null &&
                            message == item.title
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White.copy(alpha = 0.10f))
                                .aerixClickable {
                                    if (applying == null) {
                                        applying = item.title
                                        scope.launch {
                                            val file = AerixWallpapers.download(item, context)
                                            if (file != null) {
                                                val tint = if (item.video) null else averageTint(file)
                                                AerixSession.setWallpaper(
                                                    file.absolutePath,
                                                    item.video,
                                                    tint
                                                )
                                                message = item.title
                                            } else {
                                                message = "Download failed"
                                            }
                                            applying = null
                                        }
                                    }
                                }
                                .padding(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(96.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            ) {
                                NetworkThumb(url = item.preview, modifier = Modifier.fillMaxSize())
                                if (item.video) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(Color.Black.copy(alpha = 0.5f))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(text = "MP4", color = Color.White, fontSize = 9.sp)
                                    }
                                }
                                if (applying == item.title) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.45f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 2.dp,
                                            color = Color.White
                                        )
                                    }
                                }
                                if (applied) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(6.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(palette.primary)
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(text = "Applied", color = palette.onPrimary, fontSize = 9.sp)
                                    }
                                }
                            }
                            Text(
                                text = item.title,
                                color = palette.text,
                                fontSize = 9.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
