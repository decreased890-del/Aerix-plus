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
import android.util.LruCache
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Brush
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
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.util.zip.GZIPInputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** A wallpaper that can be previewed, downloaded and applied. */
data class AerixWallpaperItem(
    val id: String,
    val title: String,
    val media: String,
    val preview: String?,
    val page: String?,
    val video: Boolean,
    val source: String,
    val quality: Int
)

/** Result of one gallery refresh: items plus a human readable reason when nothing came back. */
data class AerixWallpaperResult(
    val items: List<AerixWallpaperItem> = emptyList(),
    val error: String? = null
)

enum class AerixWallpaperSource(
    val label: String,
    val page: String,
    val host: String,
    val videos: Boolean,
    val caption: String
) {
    WALLSFLOW(
        "Wallsflow",
        "https://wallsflow.com/tags/minecraft/",
        "wallsflow.com",
        false,
        "Static Minecraft art"
    ),
    DESKTOPHUT(
        "Desktophut",
        "https://www.desktophut.com/tag/minecraft",
        "desktophut.com",
        true,
        "Animated wallpapers"
    ),
    MOEWALLS(
        "MoeWalls",
        "https://moewalls.com/tag/minecraft/",
        "moewalls.com",
        true,
        "Live wallpaper loops"
    ),
    MOTIONBGS(
        "MotionBGs",
        "https://motionbgs.com/tag:minecraft/",
        "motionbgs.com",
        true,
        "High resolution motion backgrounds"
    )
}

/**
 * Scrapes Minecraft wallpaper sites and hands back preview + full quality media links.
 *
 * Sites only list thumbnails on their tag pages, so video sources are followed into their post
 * pages: that is where the real `.mp4` lives. Everything is deduplicated by normalised URL (the
 * same asset used to show up several times), thumbnail sized images are upgraded to their original
 * name and results are cached per source in memory.
 */
object AerixWallpapers {

    private const val MAX_ITEMS = 48
    private const val MAX_POSTS = 8
    private const val POST_CONCURRENCY = 4

    private val cache = LinkedHashMap<AerixWallpaperSource, List<AerixWallpaperItem>>()

    fun cached(source: AerixWallpaperSource): List<AerixWallpaperItem> =
        cache[source].orEmpty()

    fun cachedAll(): List<AerixWallpaperItem> =
        AerixWallpaperSource.entries.flatMap { cache[it].orEmpty() }

    /** Loads one site (or returns the cached list). */
    suspend fun load(source: AerixWallpaperSource, force: Boolean = false): AerixWallpaperResult {
        if (!force) {
            val hit = cache[source]
            if (!hit.isNullOrEmpty()) return AerixWallpaperResult(hit)
        }
        return withContext(Dispatchers.IO) {
            val html = AerixWallpaperHttp.getText(source.page)
                ?: return@withContext AerixWallpaperResult(
                    error = "Could not reach ${source.label}. Check your connection and retry."
                )
            if (html.isBlank()) {
                return@withContext AerixWallpaperResult(
                    error = "${source.label} sent an empty page. Retry in a moment."
                )
            }

            val collected = ArrayList<AerixWallpaperItem>()
            collected += parseMedia(html, source, pageUrl = null)

            if (source.videos) {
                val posts = parsePostLinks(html, source).take(MAX_POSTS)
                for (chunk in posts.chunked(POST_CONCURRENCY)) {
                    if (collected.count { it.video } >= 18) break
                    val parsed = coroutineScope {
                        chunk.map { postUrl ->
                            async {
                                val postHtml = AerixWallpaperHttp.getText(postUrl)
                                if (postHtml.isNullOrBlank()) {
                                    emptyList()
                                } else {
                                    parseMedia(postHtml, source, pageUrl = postUrl)
                                }
                            }
                        }.awaitAll()
                    }
                    parsed.forEach { collected += it }
                }
            }

            val ranked = rank(collected)
            if (ranked.isNotEmpty()) {
                cache[source] = ranked
                AerixWallpaperResult(ranked)
            } else {
                AerixWallpaperResult(
                    error = "${source.label} changed its layout. Try another source or open the site."
                )
            }
        }
    }

    /** Loads every site and merges the results, so one dead host does not empty the gallery. */
    suspend fun loadAll(force: Boolean = false): AerixWallpaperResult = coroutineScope {
        val results = AerixWallpaperSource.entries
            .map { source -> async(Dispatchers.IO) { load(source, force) } }
            .awaitAll()
        val items = results.flatMap { it.items }
        if (items.isNotEmpty()) {
            AerixWallpaperResult(items.take(MAX_ITEMS * 2))
        } else {
            AerixWallpaperResult(
                error = results.mapNotNull { it.error }
                    .firstOrNull()
                    ?: "No wallpapers found right now. Retry in a moment."
            )
        }
    }

    /**
     * Downloads to app storage; the file keeps its original bytes so nothing is re-compressed.
     *
     * Every download gets a unique name: reusing one fixed path left the running player (and the
     * decoded bitmap cache) pointing at the previous file, which made new wallpapers look broken.
     */
    suspend fun download(item: AerixWallpaperItem, context: Context): File? =
        withContext(Dispatchers.IO) {
            runCatching {
                val bytes = AerixWallpaperHttp.getBytes(item.media, referer = item.page)
                    ?: throw IOException("Download failed")
                if (bytes.size < 512) throw IOException("Downloaded file was empty")

                val stamp = System.currentTimeMillis().toString(36)
                val target = if (item.video) {
                    val extension = videoExtension(bytes) ?: throw IOException("Not a video file")
                    File(context.filesDir, "aerix_wallpaper_$stamp.$extension")
                } else {
                    if (!looksLikeImage(bytes)) throw IOException("Not an image file")
                    File(context.filesDir, "aerix_wallpaper_$stamp.img")
                }

                target.outputStream().use { it.write(bytes) }
                if (target.length() < 512L) {
                    target.delete()
                    throw IOException("Could not write wallpaper")
                }
                removeOldWallpapers(context, target)
                target
            }.getOrNull()
        }

    /** Drops wallpapers left behind by previous downloads so app storage does not grow forever. */
    private fun removeOldWallpapers(context: Context, keep: File) {
        runCatching {
            context.filesDir.listFiles()?.forEach { file ->
                if (file != keep && file.name.startsWith("aerix_wallpaper")) {
                    runCatching { file.delete() }
                }
            }
        }
    }

    private fun videoExtension(bytes: ByteArray): String? {
        if (bytes.size > 12 &&
            bytes[4] == 'f'.code.toByte() && bytes[5] == 't'.code.toByte() &&
            bytes[6] == 'y'.code.toByte() && bytes[7] == 'p'.code.toByte()
        ) {
            return "mp4"
        }
        if (bytes.size > 4 &&
            bytes[0] == 0x1A.toByte() && bytes[1] == 0x45.toByte() &&
            bytes[2] == 0xDF.toByte() && bytes[3] == 0xA3.toByte()
        ) {
            return "webm"
        }
        return null
    }

    private fun looksLikeImage(bytes: ByteArray): Boolean {
        if (bytes.size < 12) return false
        val jpeg = bytes[0] == 0xFF.toByte() && bytes[1] == 0xD8.toByte()
        val png = bytes[0] == 0x89.toByte() && bytes[1] == 'P'.code.toByte() &&
            bytes[2] == 'N'.code.toByte() && bytes[3] == 'G'.code.toByte()
        val webp = bytes[0] == 'R'.code.toByte() && bytes[1] == 'I'.code.toByte() &&
            bytes[2] == 'F'.code.toByte() && bytes[3] == 'F'.code.toByte()
        return jpeg || png || webp
    }

    /* ------------------------------ parsing ------------------------------ */

    private fun parseMedia(
        html: String,
        source: AerixWallpaperSource,
        pageUrl: String?
    ): List<AerixWallpaperItem> {
        val poster = ogImage(html) ?: posterImage(html)
        val output = ArrayList<AerixWallpaperItem>()

        MEDIA_REGEX.findAll(html).forEach { match ->
            val rawUrl = normalise(match.value) ?: return@forEach
            if (!belongsTo(rawUrl, source.host)) return@forEach
            if (isJunk(rawUrl)) return@forEach

            val video = rawUrl.endsWith(".mp4", true) || rawUrl.contains(".mp4?", true)
            // Image-only sites never serve the videos, and video sites only list thumbnails as
            // images: mixing both made the gallery look like it had duplicated entries.
            if (video != source.videos) return@forEach

            output += AerixWallpaperItem(
                id = identity(rawUrl),
                title = titleFor(rawUrl),
                media = rawUrl,
                preview = if (video) poster else rawUrl,
                page = pageUrl,
                video = video,
                source = source.label,
                quality = qualityScore(rawUrl)
            )
        }
        return output
    }

    /**
     * Collapses the same asset served at several sizes into one entry and keeps the biggest copy:
     * the un-suffixed original when the site provides it (`image.jpg` beats `image-1024x576.jpg`),
     * otherwise the widest derivative.
     */
    private fun rank(items: List<AerixWallpaperItem>): List<AerixWallpaperItem> {
        val groups = LinkedHashMap<String, MutableList<AerixWallpaperItem>>()
        items.forEach { item ->
            groups.getOrPut(item.id) { mutableListOf() }.add(item)
        }
        val chosen = groups.values.map { group ->
            val best = group.sortedWith(
                compareByDescending<AerixWallpaperItem> { !SIZE_SUFFIX.containsMatchIn(it.media) }
                    .thenByDescending { it.quality }
            ).first()
            best.copy(
                quality = group.maxOf { it.quality },
                preview = best.preview ?: group.firstNotNullOfOrNull { it.preview }
            )
        }
        return chosen
            .sortedWith(compareByDescending<AerixWallpaperItem> { it.quality })
            .take(MAX_ITEMS)
    }

    private fun parsePostLinks(html: String, source: AerixWallpaperSource): List<String> {
        val links = LinkedHashSet<String>()
        HREF_REGEX.findAll(html).forEach { match ->
            val url = normalise(match.groupValues[1]) ?: return@forEach
            if (!belongsTo(url, source.host)) return@forEach
            if (url == source.page) return@forEach
            val path = runCatching { URI(url).path.orEmpty() }.getOrDefault("")
            if (path.isBlank() || path == "/") return@forEach
            val lower = path.lowercase()
            if (lower.endsWith(".jpg") || lower.endsWith(".png") || lower.endsWith(".webp")) return@forEach
            if (lower.endsWith(".mp4")) return@forEach
            if (SKIP_PATH.any { lower.contains(it) }) return@forEach
            val slug = lower.trim('/').substringAfterLast('/')
            if (slug.length < 5) return@forEach
            links += url
        }
        return links.toList()
    }

    private fun ogImage(html: String): String? {
        val raw = OG_IMAGE_REGEX.find(html)?.groupValues?.get(1)
            ?: OG_IMAGE_ALT_REGEX.find(html)?.groupValues?.get(1)
            ?: return null
        val url = normalise(raw) ?: return null
        return if (isJunk(url)) null else url
    }

    private fun posterImage(html: String): String? {
        val raw = POSTER_REGEX.find(html)?.groupValues?.get(1) ?: return null
        val url = normalise(raw) ?: return null
        return if (isJunk(url)) null else url
    }

    /* ------------------------------ helpers ------------------------------ */

    private val MEDIA_REGEX = Regex(
        """(?:https?:)?//[^\s"'<>()\\|,]+?\.(?:jpe?g|png|webp|mp4)""",
        RegexOption.IGNORE_CASE
    )
    private val HREF_REGEX = Regex("""href\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE)
    private val OG_IMAGE_REGEX = Regex(
        """property\s*=\s*["']og:image["'][^>]*?content\s*=\s*["']([^"']+)["']""",
        RegexOption.IGNORE_CASE
    )
    private val OG_IMAGE_ALT_REGEX = Regex(
        """content\s*=\s*["']([^"']+)["'][^>]*?property\s*=\s*["']og:image["']""",
        RegexOption.IGNORE_CASE
    )
    private val POSTER_REGEX = Regex("""poster\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE)
    private val SIZE_SUFFIX = Regex("""-(\d{2,4})x(\d{2,4})(?=\.[a-z]{3,4})""", RegexOption.IGNORE_CASE)
    private val SIZE_QUALITY = Regex("""-(\d{2,4})x(\d{2,4})""", RegexOption.IGNORE_CASE)

    private val SKIP_PATH = listOf(
        "/tag/", "/tags/", "/category/", "/author/", "/page/", "/feed", "/wp-",
        "privacy", "contact", "dmca", "terms", "login", "signup", "cookie",
        "disclaimer", "/about", "/faq", "/dmca", "/tos"
    )

    private val JUNK_TOKENS = listOf(
        "logo", "favicon", "avatar", "sprite", "spinner", "loading", "placeholder",
        "pixel", "1x1", "watermark", "/ads/", "/static/", "/emoji", "/flags/",
        "/icons/", "gravatar", "emoji"
    )

    /** `\/` and `&amp;` decoded, protocol relative links upgraded, trailing punctuation trimmed. */
    private fun normalise(raw: String): String? {
        var value = raw
            .replace("\\/", "/")
            .replace("&amp;", "&")
            .replace("&#038;", "&")
            .replace("&#38;", "&")
            .replace("&#x2F;", "/")
            .replace("&quot;", "")
            .trim()
            .trim(',', '"', '\'', ')', ']')
        if (value.startsWith("//")) value = "https:$value"
        if (!value.startsWith("http://") && !value.startsWith("https://")) return null
        if (value.length < 12) return null
        return value
    }

    private fun belongsTo(url: String, host: String): Boolean {
        val parsedHost = runCatching { URI(url).host }.getOrNull()
        return if (parsedHost != null) {
            parsedHost.equals(host, true) || parsedHost.endsWith(".$host", true)
        } else {
            url.contains(host, true)
        }
    }

    private fun isJunk(url: String): Boolean {
        val lower = url.lowercase()
        if (JUNK_TOKENS.any { lower.contains(it) }) return true
        SIZE_QUALITY.find(lower)?.let { match ->
            val width = match.groupValues[1].toIntOrNull() ?: 0
            val height = match.groupValues[2].toIntOrNull() ?: 0
            // Drop 150x150 style WordPress thumbnails; they look blurry when applied.
            if (width in 1..199 && height in 1..199) return true
        }
        return false
    }

    /** Stable identity for dedupe: no query, no fragment, no thumb size suffix, lowercase host. */
    private fun identity(url: String): String {
        var value = url.substringBefore('?').substringBefore('#').lowercase()
        if (!value.endsWith(".mp4")) value = SIZE_SUFFIX.replace(value, "")
        value = value.replace("http://", "https://")
        return value
    }

    private fun titleFor(url: String): String {
        val file = url.substringAfterLast('/').substringBefore('?')
        val name = runCatching { java.net.URLDecoder.decode(file, "UTF-8") }.getOrDefault(file)
        return name
            .replace(SIZE_SUFFIX, "")
            .substringBeforeLast('.')
            .replace('-', ' ')
            .replace('_', ' ')
            .trim()
            .split(' ')
            .filter { it.isNotBlank() }
            .joinToString(" ") { word ->
                word.replaceFirstChar { char -> char.uppercase() }
            }
            .ifBlank { "Wallpaper" }
    }

    private fun qualityScore(url: String): Int {
        val lower = url.lowercase()
        var score = 0
        if (lower.contains("4k") || lower.contains("2160")) score += 2160
        if (lower.contains("1440")) score += 1440
        if (lower.contains("1080") || lower.contains("full")) score += 1080
        if (lower.contains("720")) score += 720
        SIZE_QUALITY.find(lower)?.let { match ->
            score += match.groupValues[1].toIntOrNull() ?: 0
        }
        if (lower.contains("thumb") || lower.contains("small") || lower.contains("preview")) score -= 600
        return score
    }
}

/** Tiny HTTP layer: browser headers (several of these hosts 403 anything else), gzip, retries. */
internal object AerixWallpaperHttp {

    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) " +
            "Chrome/122.0.0.0 Mobile Safari/537.36"

    fun getText(url: String, referer: String? = null, attempts: Int = 2): String? {
        repeat(attempts) { attempt ->
            val text = runCatching {
                val connection = open(url, referer)
                try {
                    val code = connection.responseCode
                    if (code !in 200..299) throw IOException("HTTP $code")
                    val bytes = readFully(connection)
                    val charsetName = connection.contentType
                        ?.substringAfter("charset=", "")
                        ?.substringBefore(';')
                        ?.trim()
                        ?.takeIf { it.isNotBlank() }
                        ?: "UTF-8"
                    String(bytes, resolveCharset(charsetName))
                } finally {
                    connection.disconnect()
                }
            }.getOrNull()
            if (!text.isNullOrBlank()) return text
            if (attempt < attempts - 1) runCatching { Thread.sleep(350L * (attempt + 1)) }
        }
        return null
    }

    fun getBytes(url: String, referer: String? = null, attempts: Int = 2): ByteArray? {
        repeat(attempts) { attempt ->
            val bytes = runCatching {
                val connection = open(url, referer)
                try {
                    val code = connection.responseCode
                    if (code !in 200..299) throw IOException("HTTP $code")
                    readFully(connection)
                } finally {
                    connection.disconnect()
                }
            }.getOrNull()
            if (bytes != null && bytes.isNotEmpty()) return bytes
            if (attempt < attempts - 1) runCatching { Thread.sleep(350L * (attempt + 1)) }
        }
        return null
    }

    private fun open(url: String, referer: String?): HttpURLConnection {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 15000
        connection.readTimeout = 20000
        connection.instanceFollowRedirects = true
        connection.setRequestProperty("User-Agent", USER_AGENT)
        connection.setRequestProperty(
            "Accept",
            "text/html,application/xhtml+xml,application/xml;q=0.9," +
                "image/avif,image/webp,image/*,*/*;q=0.8"
        )
        connection.setRequestProperty("Accept-Language", "en-US,en;q=0.9")
        connection.setRequestProperty("Cache-Control", "no-cache")
        connection.setRequestProperty("Referer", referer ?: "https://www.google.com/")
        return connection
    }

    private fun readFully(connection: HttpURLConnection): ByteArray {
        val encoding = runCatching { connection.contentEncoding }.getOrNull()
        val raw = connection.inputStream
        val stream = if (encoding?.contains("gzip", true) == true) GZIPInputStream(raw) else raw
        return stream.use { input ->
            val buffer = java.io.ByteArrayOutputStream()
            val chunk = ByteArray(16 * 1024)
            var total = 0
            while (true) {
                val read = input.read(chunk)
                if (read <= 0) break
                total += read
                if (total > 32 * 1024 * 1024) break
                buffer.write(chunk, 0, read)
            }
            buffer.toByteArray()
        }
    }

    private fun resolveCharset(name: String): java.nio.charset.Charset =
        runCatching { java.nio.charset.Charset.forName(name) }
            .getOrDefault(java.nio.charset.StandardCharsets.UTF_8)
}

/** Decoded thumbnail cache so scrolling a grid does not re-download the same picture. */
private object AerixThumbCache {
    val bitmaps = LruCache<String, ImageBitmap>(48)

    val bytes: LruCache<String, ByteArray> = object : LruCache<String, ByteArray>(12 * 1024 * 1024) {
        override fun sizeOf(key: String, value: ByteArray): Int = value.size
    }
}

/**
 * Remote image with an in-memory cache, higher resolution decoding and a real placeholder instead
 * of a spinner that never ends.
 */
@Composable
fun NetworkThumb(
    url: String?,
    modifier: Modifier = Modifier,
    maxSide: Int = 900,
    placeholderLabel: String? = null
) {
    val palette = LocalAerixPalette.current
    val bitmap by produceState<ImageBitmap?>(
        initialValue = url?.let { AerixThumbCache.bitmaps.get(it) },
        url,
        maxSide
    ) {
        if (url == null) {
            value = null
            return@produceState
        }
        AerixThumbCache.bitmaps.get(url)?.let {
            value = it
            return@produceState
        }
        val loaded = withContext(Dispatchers.IO) { loadThumb(url, maxSide) }
        if (loaded != null) AerixThumbCache.bitmaps.put(url, loaded)
        value = loaded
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
            modifier = modifier.background(
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.12f), Color.White.copy(alpha = 0.04f))
                )
            ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = placeholderLabel ?: "…",
                color = palette.textMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun loadThumb(url: String, maxSide: Int): ImageBitmap? = runCatching {
    val bytes = AerixThumbCache.bytes.get(url)
        ?: (AerixWallpaperHttp.getBytes(url) ?: return null).also { AerixThumbCache.bytes.put(url, it) }
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (bounds.outWidth / (sample * 2) >= maxSide || bounds.outHeight / (sample * 2) >= maxSide) {
        sample *= 2
    }
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)?.asImageBitmap()
}.getOrNull()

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

    var source by remember { mutableStateOf<AerixWallpaperSource?>(null) }
    var reloadKey by remember { mutableStateOf(0) }
    var wallpapers by remember { mutableStateOf<List<AerixWallpaperItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf<String?>(null) }
    var applyingId by remember { mutableStateOf<String?>(null) }
    var appliedId by remember { mutableStateOf(AerixSession.wallpaperOrigin) }
    var note by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(source, reloadKey) {
        val selected = source
        val cached = if (selected == null) {
            AerixWallpapers.cachedAll()
        } else {
            AerixWallpapers.cached(selected)
        }
        if (cached.isNotEmpty() && reloadKey == 0) {
            wallpapers = cached
            loading = false
            message = null
            return@LaunchedEffect
        }
        loading = true
        wallpapers = emptyList()
        message = null
        val result = if (selected == null) {
            AerixWallpapers.loadAll(force = reloadKey > 0)
        } else {
            AerixWallpapers.load(selected, force = reloadKey > 0)
        }
        wallpapers = result.items
        message = result.error
            ?: if (result.items.isEmpty()) "Nothing found on ${selected?.label ?: "these sites"}." else null
        loading = false
    }

    AerixFrame(
        version = version,
        title = "Wallpapers",
        onBack = onBack,
        selected = AerixRoute.WALLPAPERS,
        onSelectTab = onNavigate,
        playLabel = "Play",
        playEnabled = true,
        onPlay = {
            if (version != null) actions.launch(version) else actions.notify("Choose an instance first")
        },
        topTrailing = {
            GlassCapsule(
                text = "Open site",
                onClick = { actions.openWeb(source?.page ?: AerixWallpaperSource.WALLSFLOW.page) }
            )
        }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    SourceChip(
                        label = "All sites",
                        active = source == null,
                        onClick = {
                            source = null
                            reloadKey = 0
                        }
                    )
                }
                items(AerixWallpaperSource.entries) { entry ->
                    SourceChip(
                        label = entry.label,
                        active = source == entry,
                        onClick = {
                            source = entry
                            reloadKey = 0
                        }
                    )
                }
                item {
                    SourceChip(
                        label = "Retry",
                        active = false,
                        onClick = { reloadKey += 1 }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = note
                    ?: source?.caption
                    ?: "Mixed feed from all four sites · tap a wallpaper to apply it",
                color = if (note != null) palette.primary else palette.textMuted,
                fontSize = 10.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(8.dp))

            when {
                loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = palette.primary, strokeWidth = 2.dp)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Reading wallpaper sites…",
                            color = palette.textMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                wallpapers.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = message ?: "Nothing found",
                            color = palette.textMuted,
                            fontSize = 12.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassCapsule(
                                text = "Retry",
                                primary = true,
                                onClick = { reloadKey += 1 }
                            )
                            GlassCapsule(
                                text = "Open site",
                                onClick = {
                                    actions.openWeb(
                                        source?.page ?: AerixWallpaperSource.WALLSFLOW.page
                                    )
                                }
                            )
                        }
                    }
                }

                else -> LazyVerticalGrid(
                    columns = GridCells.Adaptive(170.dp),
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(wallpapers, key = { it.id }) { item ->
                        WallpaperCard(
                            item = item,
                            applied = appliedId == item.id,
                            applying = applyingId == item.id,
                            onApply = {
                                if (applyingId == null) {
                                    applyingId = item.id
                                    note = "Downloading ${item.title}…"
                                    scope.launch {
                                        val file = AerixWallpapers.download(item, context)
                                        if (file == null) {
                                            note = "Could not download ${item.title}. Try another one."
                                        } else {
                                            val tint = if (item.video) {
                                                null
                                            } else {
                                                withContext(Dispatchers.IO) { averageTint(file) }
                                            }
                                            AerixSession.setWallpaper(
                                                file.absolutePath,
                                                item.video,
                                                tint,
                                                origin = item.id
                                            )
                                            appliedId = item.id
                                            note = "Applied ${item.title}"
                                        }
                                        applyingId = null
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SourceChip(label: String, active: Boolean, onClick: () -> Unit) {
    val palette = LocalAerixPalette.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (active) palette.primary.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.12f)
            )
            .aerixClickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            color = palette.text,
            fontSize = 11.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun WallpaperCard(
    item: AerixWallpaperItem,
    applied: Boolean,
    applying: Boolean,
    onApply: () -> Unit
) {
    val palette = LocalAerixPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.10f))
            .aerixClickable(onClick = onApply)
            .padding(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .clip(RoundedCornerShape(14.dp))
        ) {
            NetworkThumb(
                url = item.preview,
                modifier = Modifier.fillMaxSize(),
                placeholderLabel = if (item.video) "▶ VIDEO" else null
            )
            if (item.video) {
                Badge(
                    text = "MP4",
                    modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
                    color = Color.Black.copy(alpha = 0.55f),
                    textColor = Color.White
                )
            }
            if (applied) {
                Badge(
                    text = "Applied",
                    modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp),
                    color = palette.primary,
                    textColor = palette.onPrimary
                )
            }
            if (applying) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 4.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.title,
                color = palette.text,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = item.source,
                color = palette.textMuted,
                fontSize = 8.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun Badge(
    text: String,
    modifier: Modifier = Modifier,
    color: Color,
    textColor: Color
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(color)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(text = text, color = textColor, fontSize = 9.sp)
    }
}
