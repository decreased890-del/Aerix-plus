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
import android.media.MediaMetadataRetriever
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.version.installed.Version
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

/** A wallpaper entry: grid thumbnail plus the hi-res poster / video behind it. */
data class AerixWallpaperItem(
    val title: String,
    val preview: String,
    val fullImage: String,
    val videoUrl: String? = null,
    val detailUrl: String? = null,
    val video: Boolean = false
) {
    /** Stable identity for lists/grids and caches. */
    val key: String get() = detailUrl ?: fullImage
}

data class DownloadedWallpaper(
    val file: File,
    val isVideo: Boolean,
    val sourceUrl: String
)

enum class AerixWallpaperSource(
    val label: String,
    val page: String,
    val host: String,
    val videos: Boolean
) {
    WALLSFLOW("Wallsflow", "https://wallsflow.com/tags/minecraft/", "wallsflow.com", true),
    DESKTOPHUT("Desktophut", "https://www.desktophut.com/tag/minecraft", "desktophut.com", true),
    MOEWALLS("MoeWalls", "https://moewalls.com/tag/minecraft/", "moewalls.com", true),
    MOTIONBGS("MotionBGs", "https://motionbgs.com/tag:minecraft/", "motionbgs.com", true)
}

/** Deletes a replaced wallpaper file kept inside app storage. */
internal fun deleteOldWallpaperFile(context: Context, oldPath: String?, newPath: String?) {
    if (oldPath.isNullOrBlank() || oldPath == newPath) return
    runCatching {
        val old = File(oldPath)
        if (old.isFile && old.absolutePath.startsWith(context.filesDir.absolutePath)) {
            old.delete()
        }
    }
}

object AerixWallpapers {

    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/122.0.0.0 Mobile Safari/537.36"

    private val listCache = ConcurrentHashMap<AerixWallpaperSource, List<AerixWallpaperItem>>()
    private val resolvedCache = ConcurrentHashMap<String, AerixWallpaperItem>()

    fun cached(source: AerixWallpaperSource): List<AerixWallpaperItem> =
        listCache[source] ?: emptyList()

    fun hasCached(source: AerixWallpaperSource): Boolean =
        listCache[source]?.isNotEmpty() == true

    /* ------------------------------- fetching ------------------------------- */

    /** Tag-page listing. Cached per source; failures keep the last good list. */
    suspend fun fetch(
        source: AerixWallpaperSource,
        forceRefresh: Boolean = false
    ): List<AerixWallpaperItem> {
        if (!forceRefresh) {
            listCache[source]?.let { if (it.isNotEmpty()) return it }
        }
        val html = try {
            fetchHtml(source.page)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return listCache[source] ?: emptyList()
        }
        val parsed = parseEntries(html, source)
        if (parsed.isNotEmpty()) {
            listCache[source] = parsed
            return parsed
        }
        return listCache[source] ?: parsed
    }

    /**
     * Opens the detail page once and fills in the real video file (highest
     * resolution offered) plus the full-resolution poster. Cached, so a
     * second visit or tap never re-fetches.
     */
    suspend fun resolve(item: AerixWallpaperItem): AerixWallpaperItem {
        val detail = item.detailUrl ?: return item
        resolvedCache[detail]?.let { return it }
        val done = try {
            val html = fetchHtml(detail)
            val video = pickVideoUrl(html, detail)
            val poster = ogImage(html)?.let { upgradeImageUrl(it) } ?: item.fullImage
            item.copy(fullImage = poster, videoUrl = video, video = video != null)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            item
        }
        if (done.videoUrl != null || done.fullImage != item.fullImage) {
            resolvedCache[detail] = done
            listCache.entries.forEach { (src, list) ->
                if (list.any { it.key == done.key }) {
                    listCache[src] = list.map { if (it.key == done.key) done else it }
                }
            }
        }
        return done
    }

    /* ------------------------------ downloading ----------------------------- */

    /**
     * Downloads the best available media for [item] (hi-res video first, then
     * the full poster, then the thumbnail as a last resort) into a per-URL
     * cache file. The file is verified before it is handed back, so a broken
     * download can never become a black-screen wallpaper.
     */
    suspend fun download(
        item: AerixWallpaperItem,
        context: Context,
        onProgress: (Float) -> Unit = {}
    ): DownloadedWallpaper? = withContext(Dispatchers.IO) {
        val resolved = resolve(item)
        val dir = File(context.filesDir, "wallpapers").apply { mkdirs() }
        val attempts = ArrayList<Pair<String, Boolean>>(3)
        resolved.videoUrl?.let { attempts.add(it to true) }
        attempts.add(resolved.fullImage to false)
        if (resolved.preview != resolved.fullImage) {
            attempts.add(resolved.preview to false)
        }
        for ((url, isVideo) in attempts) {
            val target = targetFile(dir, url, isVideo)
            if (target.isFile && target.length() > 0L && verifyMedia(target, isVideo)) {
                return@withContext DownloadedWallpaper(target, isVideo, url)
            }
            val part = File(dir, target.name + ".part")
            val ok = try {
                downloadToFile(url, part, onProgress)
            } catch (e: CancellationException) {
                part.delete()
                throw e
            } catch (e: Exception) {
                false
            }
            if (ok && verifyMedia(part, isVideo)) {
                if (target.exists()) target.delete()
                if (part.renameTo(target)) {
                    return@withContext DownloadedWallpaper(target, isVideo, url)
                }
            }
            part.delete()
        }
        null
    }

    private fun targetFile(dir: File, url: String, isVideo: Boolean): File {
        val ext = url.substringBefore('?').substringAfterLast('.', "").lowercase()
        val safeExt = when {
            isVideo -> if (ext == "webm") "webm" else "mp4"
            ext in setOf("jpg", "jpeg", "png", "webp", "gif") -> ext
            else -> "img"
        }
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(url.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
            .take(20)
        return File(dir, "aerix_$digest.$safeExt")
    }

    private fun verifyMedia(file: File, isVideo: Boolean): Boolean = runCatching {
        if (!file.isFile || file.length() <= 1024L) return false
        if (isVideo) {
            if (file.length() <= 8192L) return false
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(file.absolutePath)
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION) != null
            } catch (e: Exception) {
                false
            } finally {
                runCatching { retriever.release() }
            }
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            bounds.outWidth > 0 && bounds.outHeight > 0
        }
    }.getOrDefault(false)

    private suspend fun downloadToFile(
        url: String,
        target: File,
        onProgress: (Float) -> Unit
    ): Boolean {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 15000
        connection.readTimeout = 30000
        connection.instanceFollowRedirects = true
        connection.setRequestProperty("User-Agent", USER_AGENT)
        connection.setRequestProperty("Accept", "*/*")
        connection.setRequestProperty("Accept-Language", "en-US,en;q=0.9")
        try {
            val code = connection.responseCode
            if (code !in 200..299) return false
            val total = connection.contentLengthLong
            val buffer = ByteArray(32 * 1024)
            var done = 0L
            connection.inputStream.use { input ->
                target.outputStream().use { output ->
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        done += read
                        if (total > 0L) {
                            onProgress((done.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                        }
                    }
                }
            }
            return target.length() > 0L
        } finally {
            connection.disconnect()
        }
    }

    /* --------------------------------- parsing ------------------------------ */

    private val anchorImgRegex = Regex(
        """(?s)<a\s[^>]*?href\s*=\s*"(https?://[^"\s]+|//[^"\s]+|/[^"\s]*)"[^>]*>(?:(?!</a>).){0,900}?<img\s[^>]*?(?:data-src|data-lazy-src|src)\s*=\s*"(https?://[^"\s]+|//[^"\s]+|/[^"\s]*)""""
    )
    private val bareImageRegex = Regex(
        """(?:https?:)?//[^\s"'<>\\]+?\.(?:jpg|jpeg|png|webp|gif)(?:\?[^\s"'<>]*)?""",
        RegexOption.IGNORE_CASE
    )
    private val directVideoRegex = Regex(
        """(?:https?:)?//[^\s"'<>\\]+?\.(?:mp4|webm|mov)(?:\?[^\s"'<>]*)?""",
        RegexOption.IGNORE_CASE
    )
    private val altRegex = Regex("""alt\s*=\s*"([^"]*)""", RegexOption.IGNORE_CASE)
    private val headingLinkRegex = Regex(
        """(?s)<h[23][^>]*>\s*<a\s[^>]*?href\s*=\s*"(https?://[^"\s]+|//[^"\s]+|/[^"\s]*)"[^>]*>(.*?)</a>""",
        RegexOption.IGNORE_CASE
    )
    private val ogImageRegexA = Regex(
        """<meta[^>]+property\s*=\s*"og:image"[^>]*content\s*=\s*"([^"]+)"""",
        RegexOption.IGNORE_CASE
    )
    private val ogImageRegexB = Regex(
        """<meta[^>]+content\s*=\s*"([^"]+)"[^>]*property\s*=\s*"og:image"""",
        RegexOption.IGNORE_CASE
    )

    private fun parseEntries(
        html: String,
        source: AerixWallpaperSource
    ): List<AerixWallpaperItem> {
        val byKey = LinkedHashMap<String, AerixWallpaperItem>()

        anchorImgRegex.findAll(html).forEach { match ->
            val href = normalizeUrl(match.groupValues[1], source.page) ?: return@forEach
            val img = normalizeUrl(match.groupValues[2], source.page) ?: return@forEach
            if (!isDetailHref(href, source) || !isUsableImage(img)) return@forEach
            val alt = altRegex.find(match.value)?.groupValues?.getOrNull(1)
            val title = cleanTitle(alt)
                ?: prettifySlug(slugOf(href) ?: filenameSlug(img))
            val item = AerixWallpaperItem(
                title = title,
                preview = img,
                fullImage = upgradeImageUrl(img),
                videoUrl = null,
                detailUrl = href,
                video = false
            )
            byKey.putIfAbsent(item.key.lowercase(), item)
        }

        if (byKey.size < 3) {
            bareImageRegex.findAll(html).forEach { match ->
                val img = normalizeUrl(match.value, source.page) ?: return@forEach
                if (!isUsableImage(img) || isJunkImage(img)) return@forEach
                // Some sites (Wallsflow) put the thumbnail OUTSIDE its detail
                // link: pair the image with the next heading link, unless
                // another image intervenes first.
                var detailUrl: String? = null
                var headingTitle: String? = null
                val windowEnd = minOf(html.length, match.range.last + 1 + 2500)
                val window = html.substring(match.range.last + 1, windowEnd)
                val heading = headingLinkRegex.find(window)
                if (heading != null) {
                    val nextImg = bareImageRegex.find(window)?.range?.first ?: -1
                    if (nextImg == -1 || heading.range.first < nextImg) {
                        val candidate = normalizeUrl(heading.groupValues[1], source.page)
                        if (candidate != null && isDetailHref(candidate, source)) {
                            detailUrl = candidate
                            headingTitle = cleanTitle(
                                heading.groupValues[2].replace(Regex("<[^>]+>"), "").trim()
                            )
                        }
                    }
                }
                val item = AerixWallpaperItem(
                    title = headingTitle ?: prettifySlug(filenameSlug(img)),
                    preview = img,
                    fullImage = upgradeImageUrl(img),
                    videoUrl = null,
                    detailUrl = detailUrl,
                    video = false
                )
                val duplicate = byKey.values.any {
                    canonicalKey(it.preview) == canonicalKey(img) ||
                        (detailUrl != null && it.key.equals(detailUrl, ignoreCase = true))
                }
                if (!duplicate) {
                    byKey.putIfAbsent(canonicalKey(img), item)
                }
            }
        }

        return byKey.values.take(60)
    }

    private fun pickVideoUrl(html: String, detailUrl: String): String? {
        val base = runCatching { URI(detailUrl) }.getOrNull()
        val origin = if (base != null && base.host != null) {
            "${base.scheme ?: "https"}://${base.host}"
        } else {
            "https://"
        }
        val candidates = LinkedHashSet<String>()

        Regex("""href\s*=\s*"(/dl/(?:4k|hd|sd)/\d+[^"]*)"""").findAll(html).forEach {
            candidates.add((origin + it.groupValues[1]).replace("&amp;", "&"))
        }
        Regex("""(?:https?:)?//[^\s"'<>\\]+?/dl/(?:4k|hd|sd)/\d+[^\s"'<>\\]*""")
            .findAll(html).forEach { match ->
                normalizeUrl(match.value, detailUrl)?.let { candidates.add(it) }
            }
        directVideoRegex.findAll(html).forEach { match ->
            normalizeUrl(match.value, detailUrl)?.let { candidates.add(it) }
        }

        return candidates
            .filter { url ->
                val lower = url.lowercase().substringBefore('?')
                lower.endsWith(".mp4") || lower.endsWith(".webm") ||
                    lower.endsWith(".mov") || url.contains("/dl/")
            }
            .maxByOrNull { videoScore(it) }
    }

    private fun videoScore(url: String): Int {
        val lower = url.lowercase()
        var score = 0
        when {
            lower.contains(".mp4") -> score += 30
            lower.contains(".webm") -> score += 20
            lower.contains(".mov") -> score += 10
        }
        if (lower.contains("/dl/4k")) score += 60
        if (lower.contains("/dl/hd")) score += 30
        val dim = Regex("""(\d{3,4})x(\d{3,4})""").find(lower)
        if (dim != null) {
            val width = dim.groupValues[1].toIntOrNull() ?: 0
            score += when {
                width >= 3840 -> 50
                width >= 2560 -> 40
                width >= 1920 -> 30
                width >= 1280 -> 20
                width >= 854 -> 10
                else -> 0
            }
        }
        if (lower.contains("/media/") || lower.contains("wp-content/uploads")) score += 10
        if (lower.contains("thumb") || lower.contains("preview") || lower.contains("sample")) {
            score -= 80
        }
        return score
    }

    private fun ogImage(html: String): String? {
        val match = ogImageRegexA.find(html) ?: ogImageRegexB.find(html) ?: return null
        return match.groupValues.getOrNull(1)?.replace("&amp;", "&")?.takeIf { it.isNotBlank() }
    }

    /* ------------------------------- url helpers ---------------------------- */

    private fun normalizeUrl(raw: String, pageUrl: String): String? {
        var url = raw.trim().replace("&amp;", "&").substringBefore('#')
        if (url.isBlank() || url.startsWith("data:")) return null
        if (url.startsWith("//")) {
            url = "https:$url"
        } else if (url.startsWith("/")) {
            val base = runCatching { URI(pageUrl) }.getOrNull() ?: return null
            val host = base.host ?: return null
            url = "${base.scheme ?: "https"}://$host$url"
        }
        return url.takeIf { it.startsWith("http://") || it.startsWith("https://") }
    }

    private fun hostMatches(url: String, host: String): Boolean {
        val uriHost = runCatching { URI(url).host }.getOrNull()?.lowercase() ?: return false
        val wanted = host.lowercase()
        return uriHost == wanted || uriHost.endsWith(".$wanted")
    }

    private fun isDetailHref(url: String, source: AerixWallpaperSource): Boolean {
        if (!hostMatches(url, source.host)) return false
        val path = runCatching { URI(url).path }.getOrNull()?.lowercase() ?: return false
        if (path.length <= 1) return false
        val lower = url.lowercase()
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png") ||
            lower.endsWith(".webp") || lower.endsWith(".gif") || lower.endsWith(".mp4") ||
            lower.endsWith(".webm")
        ) {
            return false
        }
        val rejected = listOf(
            "/tag", "/tags/", "/category", "/categories/", "/resolution",
            "/user/", "/author/", "/search", "/page/", "/login", "/register",
            "wp-admin", "/feed", "javascript:", "mailto:", "/about", "/contact",
            "/privacy", "/terms", "/donate", "/random", "/sitemap"
        )
        return rejected.none { lower.contains(it) }
    }

    private fun isUsableImage(url: String): Boolean {
        val lower = url.lowercase().substringBefore('?')
        if (!lower.endsWith(".jpg") && !lower.endsWith(".jpeg") && !lower.endsWith(".png") &&
            !lower.endsWith(".webp") && !lower.endsWith(".gif")
        ) {
            return false
        }
        val dim = Regex("""/(\d{2,4})x(\d{2,4})/""").find(lower)
            ?: Regex("""-(\d{2,4})x(\d{2,4})(?:\.|$|\?)""").find(lower)
        if (dim != null) {
            val width = dim.groupValues[1].toIntOrNull() ?: Int.MAX_VALUE
            if (width < 220) return false
        }
        return true
    }

    private fun isJunkImage(url: String): Boolean {
        val lower = url.lowercase()
        return listOf("avatar", "gravatar", "logo", "sprite", "emoji", "placeholder", "/icons/")
            .any { lower.contains(it) }
    }

    /** Turns a sized thumbnail URL into its full-resolution original. */
    private fun upgradeImageUrl(url: String): String {
        var out = url.replace("&amp;", "&")
        out = out.replace("/thumbs/", "/")
        out = Regex("""/i/c/\d+x\d+/""").replace(out, "/")
        out = Regex("""-thumb-\d+x\d+(?=\.[a-zA-Z]{3,4}(?:\?|$))""").replace(out, "")
        out = Regex("""-thumb(?=\.[a-zA-Z]{3,4}(?:\?|$))""").replace(out, "")
        out = Regex("""-\d{3,4}x\d{3,4}(?=\.[a-zA-Z]{3,4}(?:\?|$))""").replace(out, "")
        return out
    }

    private fun canonicalKey(url: String): String =
        upgradeImageUrl(url.substringBefore('?')).lowercase()

    private fun slugOf(url: String): String? {
        val path = runCatching { URI(url).path }.getOrNull() ?: return null
        return path.split('/').lastOrNull { it.isNotBlank() }
    }

    private fun filenameSlug(url: String): String =
        url.substringBefore('?').substringAfterLast('/')

    private fun cleanTitle(alt: String?): String? {
        val raw = alt?.trim()?.takeIf { it.isNotBlank() } ?: return null
        val cut = raw.replace(Regex("(?i)\\s+(live wallpaper.*|animated wallpaper.*)$"), "").trim()
        val title = cut.trimEnd('-', '|').trim()
        return title.takeIf { it.isNotBlank() }
    }

    private fun prettifySlug(slug: String?): String {
        if (slug.isNullOrBlank()) return "Wallpaper"
        var text = slug.substringBefore('?').substringBefore('#')
        text = text.substringBeforeLast('.')
        text = text.replace(Regex("""\d{3,4}x\d{3,4}"""), " ")
        text = text.replace(Regex("""[._]+"""), " ")
        text = text.replace('-', ' ')
        val tokens = text.split(Regex("\\s+"))
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.equals("thumb", ignoreCase = true) }
        val kept = if (tokens.isNotEmpty() && tokens.first().all { it.isDigit() }) {
            tokens.drop(1)
        } else {
            tokens
        }
        val joined = kept.joinToString(" ").trim()
        if (joined.isBlank()) return "Wallpaper"
        return joined.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    }

    /* --------------------------------- http --------------------------------- */

    private suspend fun fetchHtml(url: String): String {
        var lastError: Exception? = null
        for (attempt in 0..1) {
            try {
                return withContext(Dispatchers.IO) { httpGetOnce(url) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                lastError = e
                if (attempt == 0) delay(700)
            }
        }
        throw lastError ?: IOException("Could not fetch $url")
    }

    private fun httpGetOnce(url: String): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 15000
        connection.readTimeout = 20000
        connection.instanceFollowRedirects = true
        connection.setRequestProperty("User-Agent", USER_AGENT)
        connection.setRequestProperty(
            "Accept",
            "text/html,application/xhtml+xml,image/webp,*/*;q=0.8"
        )
        connection.setRequestProperty("Accept-Language", "en-US,en;q=0.9")
        connection.setRequestProperty("Accept-Encoding", "identity")
        try {
            val code = connection.responseCode
            if (code !in 200..299) throw IOException("HTTP $code for $url")
            return connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }
}

/** Grid thumbnail via Coil (cached, sampled, with loading/error states). */
@Composable
fun NetworkThumb(url: String, modifier: Modifier = Modifier) {
    val palette = LocalAerixPalette.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val lower = url.lowercase().substringBefore('?')
    val looksLikeVideo = lower.endsWith(".mp4") || lower.endsWith(".webm") || lower.endsWith(".mov")

    Box(
        modifier = modifier.background(Color.White.copy(alpha = 0.08f)),
        contentAlignment = Alignment.Center
    ) {
        if (looksLikeVideo) {
            Icon(
                painter = painterResource(R.drawable.aerix_ic_monitor),
                contentDescription = "Video wallpaper",
                tint = palette.primary,
                modifier = Modifier.size(22.dp)
            )
            return@Box
        }
        val pxSize = with(density) { 512.dp.roundToPx() }
        val request = remember(url, pxSize) {
            ImageRequest.Builder(context)
                .data(url)
                .size(pxSize)
                .memoryCacheKey(url)
                .crossfade(true)
                .build()
        }
        val painter = rememberAsyncImagePainter(
            model = request,
            placeholder = null,
            error = painterResource(R.drawable.ic_unknown_icon)
        )
        val state by painter.state.collectAsStateWithLifecycle()
        when (state) {
            AsyncImagePainter.State.Empty -> Unit
            is AsyncImagePainter.State.Loading -> CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = palette.primary
            )

            else -> Image(
                painter = painter,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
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
    var items by remember(source) { mutableStateOf(AerixWallpapers.cached(source)) }
    var loading by remember(source) { mutableStateOf(!AerixWallpapers.hasCached(source)) }
    var loadFailed by remember(source) { mutableStateOf(false) }
    var refreshTick by remember { mutableIntStateOf(0) }
    var applyingKey by remember { mutableStateOf<String?>(null) }
    var applyProgress by remember { mutableFloatStateOf(-1f) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(source, refreshTick) {
        if (items.isEmpty()) loading = true
        loadFailed = false
        val fetched = AerixWallpapers.fetch(source, forceRefresh = refreshTick > 0)
        loading = false
        if (fetched.isEmpty()) {
            items = emptyList()
            loadFailed = true
            return@LaunchedEffect
        }
        items = fetched
        // Resolve detail pages progressively in the background so video
        // badges and full-resolution posters appear without blocking taps.
        fetched.forEachIndexed { index, item ->
            if (item.detailUrl != null && item.videoUrl == null) {
                launch {
                    delay((index * 90).toLong())
                    val resolved = AerixWallpapers.resolve(item)
                    if (resolved != item) {
                        items = items.map { if (it.key == resolved.key) resolved else it }
                    }
                }
            }
        }
    }

    fun applyItem(tapped: AerixWallpaperItem) {
        if (applyingKey != null) return
        applyingKey = tapped.key
        applyProgress = -1f
        message = null
        scope.launch {
            try {
                val resolved = AerixWallpapers.resolve(tapped)
                val downloaded = AerixWallpapers.download(resolved, context) { progress ->
                    applyProgress = progress
                }
                if (downloaded == null) {
                    message = "Download failed — check your connection and try again."
                } else {
                    val tint = if (downloaded.isVideo) {
                        null
                    } else {
                        withContext(Dispatchers.IO) { averageTint(downloaded.file) }
                    }
                    val oldPath = AerixSession.wallpaperPath
                    AerixSession.setWallpaper(
                        downloaded.file.absolutePath,
                        downloaded.isVideo,
                        tint,
                        downloaded.sourceUrl
                    )
                    deleteOldWallpaperFile(context, oldPath, downloaded.file.absolutePath)
                    items = items.map { if (it.key == tapped.key) resolved else it }
                    message = "Applied “${resolved.title}”"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                message = "Could not apply this wallpaper."
            } finally {
                applyingKey = null
                applyProgress = -1f
            }
        }
    }

    AerixFrame(
        version = version,
        title = "Wallpapers",
        onBack = onBack,
        selected = AerixRoute.WALLPAPERS,
        onSelectTab = onNavigate,
        playLabel = "Play",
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
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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
                                message = null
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
                loading && items.isEmpty() -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = palette.primary, strokeWidth = 2.dp)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Loading ${source.label}…",
                            color = palette.textMuted,
                            fontSize = 12.sp
                        )
                    }
                }

                items.isEmpty() -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (loadFailed) {
                                "Could not load ${source.label}. Check your connection."
                            } else {
                                "Nothing found at ${source.label} yet."
                            },
                            color = palette.textMuted,
                            fontSize = 12.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassCapsule(text = "Retry", onClick = { refreshTick++ })
                            GlassCapsule(
                                text = "Open site",
                                onClick = { actions.openWeb(source.page) }
                            )
                        }
                    }
                }

                else -> {
                    if (message != null || loadFailed) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = message ?: "Couldn’t refresh — showing the last loaded list.",
                                color = palette.textMuted,
                                fontSize = 11.sp,
                                modifier = Modifier.weight(1f)
                            )
                            if (loadFailed) {
                                GlassCapsule(text = "Retry", onClick = { refreshTick++ })
                            }
                        }
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(170.dp),
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(items, key = { it.key }) { item ->
                            val applied = AerixSession.wallpaperPath != null &&
                                AerixSession.wallpaperSourceUrl != null &&
                                (AerixSession.wallpaperSourceUrl == item.videoUrl ||
                                    AerixSession.wallpaperSourceUrl == item.fullImage)
                            val applying = applyingKey == item.key
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color.White.copy(alpha = 0.10f))
                                    .aerixClickable { applyItem(item) }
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
                                    if (applied && !applying) {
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
                                    if (applying) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color.Black.copy(alpha = 0.55f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                if (applyProgress >= 0f) {
                                                    CircularProgressIndicator(
                                                        progress = { applyProgress },
                                                        modifier = Modifier.size(26.dp),
                                                        strokeWidth = 2.dp,
                                                        color = Color.White
                                                    )
                                                    Spacer(Modifier.height(4.dp))
                                                    Text(
                                                        text = "${(applyProgress * 100).toInt()}%",
                                                        color = Color.White,
                                                        fontSize = 10.sp
                                                    )
                                                } else {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(22.dp),
                                                        strokeWidth = 2.dp,
                                                        color = Color.White
                                                    )
                                                    Spacer(Modifier.height(4.dp))
                                                    Text(
                                                        text = "Downloading…",
                                                        color = Color.White,
                                                        fontSize = 10.sp
                                                    )
                                                }
                                            }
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
