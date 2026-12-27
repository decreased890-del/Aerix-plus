/*
 * Zalith Launcher 2 — Aerix Launcher plus (liquid glass shell)
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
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

private const val BROWSER_UA =
    "Mozilla/5.0 (Linux; Android 14; Pixel 8 Build/AP2A.240905.003) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

private fun isVideoUrl(url: String): Boolean {
    val path = url.substringBefore('?').lowercase()
    return path.endsWith(".mp4") || path.endsWith(".webm")
}

private fun isMediaUrl(url: String): Boolean {
    val path = url.substringBefore('?').lowercase()
    return path.endsWith(".jpg") || path.endsWith(".jpeg") || path.endsWith(".png") ||
        path.endsWith(".webp") || isVideoUrl(path)
}

private fun normalizeUrl(raw: String, host: String): String? {
    var url = raw.trim()
    if (url.startsWith("//")) url = "https:$url"
    if (!url.startsWith("http://", true) && !url.startsWith("https://", true)) return null
    if (!url.contains(host, ignoreCase = true)) return null
    return url
}

object AerixWallpapers {

    /** Fetches a tag page and pulls the media links out of it, retrying on failure. */
    suspend fun fetch(source: AerixWallpaperSource): List<AerixWallpaperItem> =
        withContext(Dispatchers.IO) {
            var last: List<AerixWallpaperItem> = emptyList()
            repeat(3) { attempt ->
                val result = runCatching { fetchOnce(source) }.getOrNull()
                if (!result.isNullOrEmpty()) return@withContext result
                if (result != null) last = result
                if (attempt < 2) delay(700L * (attempt + 1))
            }
            last
        }

    private fun fetchOnce(source: AerixWallpaperSource): List<AerixWallpaperItem> {
        val html = httpGet(source.page)
        val items = ArrayList<AerixWallpaperItem>()
        val seen = HashSet<String>()

        fun add(preview: String?, full: String?) {
            val fullUrl = full?.let { normalizeUrl(it, source.host) } ?: return
            val previewUrl = preview?.let { normalizeUrl(it, source.host) } ?: fullUrl
            // Dedup by filename so the same wallpaper/video listed with different
            // query strings, or as both thumbnail and full-size, appears only once.
            val key = fullUrl.substringAfterLast('/').substringBefore('?').lowercase()
            if (key.isBlank() || !seen.add(key)) return
            items.add(
                AerixWallpaperItem(
                    title = key,
                    preview = previewUrl,
                    full = fullUrl,
                    video = isVideoUrl(fullUrl)
                )
            )
        }

        // <a href="full-size"> <img src="thumbnail"> </a> — pair the full image
        // with its thumbnail so downloads keep full resolution.
        val anchorImg = Regex(
            """<a[^>]*\bhref\s*=\s*["']([^"']+)["'][^>]*>\s*<img[^>]*\bsrc\s*=\s*["']([^"']+)["']""",
            RegexOption.IGNORE_CASE
        )
        anchorImg.findAll(html).forEach { match ->
            val href = match.groupValues[1]
            val src = match.groupValues[2]
            if (isMediaUrl(href)) add(preview = src, full = href)
            else add(preview = src, full = src)
        }

        // <video src="..."> / <source src="..."> with an optional poster image.
        val videoTag = Regex(
            """<(?:video|source)[^>]*\bsrc\s*=\s*["']([^"']+)["']""",
            RegexOption.IGNORE_CASE
        )
        val posterTag = Regex(
            """<video[^>]*\bposter\s*=\s*["']([^"']+)["']""",
            RegexOption.IGNORE_CASE
        )
        val posters = posterTag.findAll(html).map { it.groupValues[1] }.toList()
        videoTag.findAll(html).forEach { match ->
            val src = match.groupValues[1]
            if (isVideoUrl(src)) {
                val poster = posters.firstOrNull { normalizeUrl(it, source.host) != null }
                add(preview = poster, full = src)
            }
        }

        // Fallback: any remaining media URL anywhere in the page (CSS, JS, srcset).
        val raw = Regex(
            """(?:https?:)?//[^\s"'<>\)]+?\.(?:jpg|jpeg|png|webp|mp4|webm)""",
            RegexOption.IGNORE_CASE
        )
        raw.findAll(html).forEach { match ->
            val url = match.value
            if (url.contains(source.host)) add(preview = url, full = url)
        }

        return items.take(48)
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
            val connection = URL(item.full).openConnection() as HttpURLConnection
            connection.connectTimeout = 20000
            connection.readTimeout = 60000
            connection.instanceFollowRedirects = true
            connection.setRequestProperty("User-Agent", BROWSER_UA)
            connection.setRequestProperty("Accept-Encoding", "identity")
            if (connection.responseCode !in 200..299) {
                val code = connection.responseCode
                connection.disconnect()
                throw IOException("HTTP $code for ${item.full}")
            }
            connection.inputStream.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
            connection.disconnect()
            target.takeIf { it.isFile && it.length() > 0 }
        }.getOrNull()
    }

    private fun httpGet(url: String): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 15000
        connection.readTimeout = 20000
        connection.instanceFollowRedirects = true
        connection.setRequestProperty("User-Agent", BROWSER_UA)
        connection.setRequestProperty(
            "Accept",
            "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,*/*;q=0.8"
        )
        connection.setRequestProperty("Accept-Language", "en-US,en;q=0.9")
        connection.setRequestProperty("Accept-Encoding", "identity")
        connection.setRequestProperty("Upgrade-Insecure-Requests", "1")
        if (connection.responseCode !in 200..299) {
            val code = connection.responseCode
            connection.disconnect()
            throw IOException("HTTP $code for $url")
        }
        return connection.inputStream.bufferedReader().use { it.readText() }
    }
}

/** Small in-memory cache so thumbnails are not re-downloaded while scrolling. */
private val thumbCache: MutableMap<String, ImageBitmap> =
    object : LinkedHashMap<String, ImageBitmap>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ImageBitmap>?): Boolean =
            size > 32
    }

@Composable
fun NetworkThumb(url: String, modifier: Modifier = Modifier) {
    val palette = LocalAerixPalette.current
    if (isVideoUrl(url)) {
        // Videos have no decodable thumbnail — show a placeholder instead of
        // spinning forever trying to decode an mp4 as a bitmap.
        Box(
            modifier = modifier.background(Color.White.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PlayGlyph(size = 22.dp, color = palette.text)
                Text(
                    text = "Video",
                    color = palette.textMuted,
                    fontSize = 9.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
        return
    }

    var attempt by remember(url) { mutableStateOf(0) }
    val cached = synchronized(thumbCache) { thumbCache[url] }
    val bitmap by produceState<ImageBitmap?>(initialValue = cached, url, attempt) {
        if (value == null) {
            value = withContext(Dispatchers.IO) {
                runCatching {
                    val connection = URL(url).openConnection() as HttpURLConnection
                    connection.connectTimeout = 12000
                    connection.readTimeout = 15000
                    connection.instanceFollowRedirects = true
                    connection.setRequestProperty("User-Agent", BROWSER_UA)
                    connection.setRequestProperty("Accept-Encoding", "identity")
                    if (connection.responseCode !in 200..299) {
                        connection.disconnect()
                        return@runCatching null
                    }
                    val bytes = connection.inputStream.use { it.readBytes() }
                    connection.disconnect()
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                    var sample = 1
                    while (bounds.outWidth / sample > 640 || bounds.outHeight / sample > 640) sample *= 2
                    val options = BitmapFactory.Options().apply { inSampleSize = sample }
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)?.asImageBitmap()
                }.getOrNull()
            }
            value?.let { decoded -> synchronized(thumbCache) { thumbCache[url] = decoded } }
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
            modifier = modifier
                .background(Color.White.copy(alpha = 0.08f))
                .aerixClickable { attempt++ },
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = palette.primary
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
    var appliedTitle by remember { mutableStateOf<String?>(null) }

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

                else -> {
                    if (message != null) {
                        Text(
                            text = message!!,
                            color = palette.textMuted,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(170.dp),
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(items, key = { it.full }) { item ->
                            val applied = appliedTitle == item.title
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
                                                    appliedTitle = item.title
                                                    message = null
                                                } else {
                                                    message = "Download failed — tap the item to retry"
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
}
