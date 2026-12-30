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
import java.net.URL
import java.util.zip.GZIPInputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * One wallpaper card.
 *
 * Every site lists *thumbnails* on its tag pages; the real media lives one hop further. We keep the
 * three URL flavours apart so the grid can show something instantly, the download can grab the
 * biggest still and, when a site exposes one, the direct `.mp4` can be applied as a video wallpaper.
 */
data class AerixWallpaperItem(
    val id: String,
    val title: String,
    val preview: String? = null,
    val still: String? = null,
    val videoUrl: String? = null,
    /** Lower-resolution preview loop kept in case the full video link refuses to download. */
    val videoFallback: String? = null,
    val page: String? = null,
    val source: String = "",
    val quality: Int = 0,
    /** True once the listing (or the post-page pass) gave us the final playable video link. */
    val videoResolved: Boolean = false
) {
    val isVideo: Boolean get() = !videoUrl.isNullOrBlank()

    /** What we actually download and apply: the video when there is one, else the full still. */
    val downloadUrl: String get() = videoUrl ?: still ?: preview ?: ""
}

/** A downloaded wallpaper plus what it really is, so a video that fell back to a still applies as a still. */
data class AerixWallpaperDownload(val file: File, val isVideo: Boolean)

data class AerixWallpaperResult(
    val items: List<AerixWallpaperItem> = emptyList(),
    val error: String? = null
)

enum class AerixWallpaperSource(
    val label: String,
    val page: String,
    val host: String,
    val caption: String,
    val base: String
) {
    WALLSFLOW(
        "Wallsflow",
        "https://wallsflow.com/tags/minecraft/",
        "wallsflow.com",
        "Minecraft video loops · direct mp4",
        "https://wallsflow.com"
    ),
    DESKTOPHUT(
        "Desktophut",
        "https://www.desktophut.com/tag/minecraft",
        "desktophut.com",
        "Animated wallpapers · 1080p/4K",
        "https://www.desktophut.com"
    ),
    MOEWALLS(
        "MoeWalls",
        "https://moewalls.com/tag/minecraft/",
        "moewalls.com",
        "Live wallpaper loops · HD/4K videos",
        "https://moewalls.com"
    ),
    MOTIONBGS(
        "MotionBGs",
        "https://motionbgs.com/tag:minecraft/",
        "motionbgs.com",
        "4K video loops · direct mp4",
        "https://motionbgs.com"
    )
}

/**
 * Minecraft wallpaper feed.
 *
 * Listing pages are parsed with a per-site recipe that upgrades each thumbnail to the site's own
 * full size file, so one single request per site fills the gallery. Video links are then looked up
 * best effort on the post pages (MotionBGs exposes them in the listing already, which is why it is
 * the only source that can be guaranteed to return playable videos).
 */
object AerixWallpapers {

    private const val MAX_ITEMS = 48
    private const val VIDEO_LOOKUP_LIMIT = 256
    private const val VIDEO_LOOKUP_PARALLELISM = 6

    private val cache = java.util.concurrent.ConcurrentHashMap<AerixWallpaperSource, List<AerixWallpaperItem>>()

    fun cached(source: AerixWallpaperSource): List<AerixWallpaperItem> = cache[source].orEmpty()

    fun cachedAll(): List<AerixWallpaperItem> =
        mergeDedupe(AerixWallpaperSource.entries.flatMap { cache[it].orEmpty() })

    /** Videos beat stills for the same title; then the higher-quality source wins. */
    private fun mergeDedupe(raw: List<AerixWallpaperItem>): List<AerixWallpaperItem> {
        val seenTitles = HashSet<String>()
        return raw
            .sortedWith(
                compareByDescending<AerixWallpaperItem> { it.isVideo }
                    .thenByDescending { it.quality }
            )
            .filter { item ->
                val key = item.title.lowercase().replace(Regex("[^a-z0-9]+"), " ").trim()
                key.isEmpty() || seenTitles.add(key)
            }
    }

    /** Loads one site (or returns the cached list). Fast: a single page request per site. */
    suspend fun load(source: AerixWallpaperSource, force: Boolean = false): AerixWallpaperResult {
        if (!force) {
            val hit = cache[source]
            if (!hit.isNullOrEmpty()) return AerixWallpaperResult(hit)
        }
        return withContext(Dispatchers.IO) {
            val response = AerixWallpaperHttp.get(source.page)
            val html = response.body
            if (html.isNullOrBlank()) {
                return@withContext AerixWallpaperResult(
                    error = response.describeFailure(source.label)
                )
            }
            val items = parseListing(html, source)
            if (items.isEmpty()) {
                return@withContext AerixWallpaperResult(
                    error = "${source.label} answered (${response.code}) but no wallpapers were " +
                        "recognisable. Try another source."
                )
            }
            cache[source] = items
            AerixWallpaperResult(items)
        }
    }

    /** Loads every site and merges the results, so one dead host does not empty the gallery. */
    suspend fun loadAll(force: Boolean = false): AerixWallpaperResult = coroutineScope {
        val results = AerixWallpaperSource.entries.map { source ->
            async { load(source, force) }
        }.awaitAll()
        // The same wallpaper is often listed by several sites; videos win over stills, then quality.
        val items = mergeDedupe(results.flatMap { it.items })
        if (items.isNotEmpty()) {
            AerixWallpaperResult(items)
        } else {
            AerixWallpaperResult(
                error = results.mapNotNull { it.error }.firstOrNull()
                    ?: "No wallpapers found right now. Retry in a moment."
            )
        }
    }

    /**
     * Second pass: opens each card's post page for the real full-size video link.
     *
     * Bars from Wallsflow and MotionBGs already carry a final stream in the listing; Desktophut and
     * MoeWalls only expose a preview on the tag page, so their post pages are resolved in small
     * parallel batches and every resolved card (including "no video here") is written back to the
     * cache so it is not fetched again. Returns only the cards whose playable video URL improved.
     */
    suspend fun findVideos(
        items: List<AerixWallpaperItem>,
        limit: Int = VIDEO_LOOKUP_LIMIT
    ): List<AerixWallpaperItem> = withContext(Dispatchers.IO) {
        val candidates = items
            .filter { !it.videoResolved && !it.page.isNullOrBlank() }
            .take(limit)
        if (candidates.isEmpty()) return@withContext emptyList<AerixWallpaperItem>()

        val beforeById = candidates.associateBy { it.id }
        val resolved = ArrayList<AerixWallpaperItem>(candidates.size)
        for (chunk in candidates.chunked(VIDEO_LOOKUP_PARALLELISM)) {
            val batch = coroutineScope {
                chunk.map { item -> async { resolveVideo(item) } }.awaitAll()
            }
            resolved += batch
        }

        val byId = resolved.associateBy { it.id }
        if (byId.isNotEmpty()) {
            for (source in cache.keys.toList()) {
                val list = cache[source] ?: continue
                if (list.none { byId.containsKey(it.id) }) continue
                cache[source] = list.map { item -> byId[item.id] ?: item }
            }
        }

        resolved.filter { item ->
            val old = beforeById[item.id]
            old != null && !item.videoUrl.isNullOrBlank() && item.videoUrl != old.videoUrl
        }
    }

    /** Resolves one post page and upgrades the card to the best direct video URL it exposes. */
    private data class VideoChoice(val primary: String, val fallback: String? = null)

    private suspend fun resolveVideo(item: AerixWallpaperItem): AerixWallpaperItem {
        val pageUrl = item.page?.takeIf { it.isNotBlank() }
            ?: return item.copy(videoResolved = true)
        val source = AerixWallpaperSource.entries.firstOrNull { it.label == item.source }
            ?: return item.copy(videoResolved = true)
        val html = AerixWallpaperHttp.get(pageUrl, referer = source.page).body
            ?: return item

        val found = when (source) {
            AerixWallpaperSource.DESKTOPHUT -> desktophutVideos(html, pageUrl, item)
            AerixWallpaperSource.MOEWALLS -> moewallsVideos(html, pageUrl, item)
            AerixWallpaperSource.MOTIONBGS -> motionBgsVideos(html, pageUrl)
            AerixWallpaperSource.WALLSFLOW -> wallsflowVideos(html, pageUrl)
        } ?: return item.copy(videoResolved = true)

        val primary = found.primary.trim()
        if (primary.isEmpty() || primary == item.videoUrl) {
            return item.copy(
                videoFallback = item.videoFallback ?: found.fallback,
                videoResolved = true
            )
        }
        val fallback = found.fallback?.takeIf { it.isNotBlank() && it != primary }
            ?: item.videoFallback?.takeIf { it.isNotBlank() && it != primary }
            ?: item.videoUrl?.takeIf { it.isNotBlank() && it != primary }
        return item.copy(
            videoUrl = primary,
            videoFallback = fallback,
            videoResolved = true,
            quality = maxOf(item.quality, qualityScore(primary) + 500)
        )
    }

    /* ------------------------------ download ------------------------------ */

    /**
     * Downloads to app storage; the file keeps its original bytes so nothing is re-compressed.
     *
     * Every download gets a unique name: reusing one fixed path left the running player (and the
     * decoded bitmap cache) pointing at the previous file, which made new wallpapers look broken.
     * Full video files can be large, so bytes stream straight to a temp file instead of RAM.
     */
    suspend fun download(item: AerixWallpaperItem, context: Context): AerixWallpaperDownload? =
        withContext(Dispatchers.IO) {
            runCatching {
                val candidates = LinkedHashSet<String>()
                item.videoUrl?.takeIf { it.isNotBlank() }?.let { candidates += it }
                item.videoFallback?.takeIf { it.isNotBlank() }?.let { candidates += it }
                item.still?.takeIf { it.isNotBlank() }?.let { candidates += it }
                item.preview?.takeIf { it.isNotBlank() }?.let { candidates += it }
                if (candidates.isEmpty()) throw IOException("Nothing to download")

                var written: AerixWallpaperDownload? = null
                var lastFailure: Throwable? = null
                var attemptIndex = 0
                for (url in candidates) {
                    val attempt = runCatching {
                        val stamp = System.currentTimeMillis().toString(36) +
                            (attemptIndex++).toString(36)
                        val temp = File(context.filesDir, "aerix_wallpaper_$stamp.part")
                        try {
                            if (!AerixWallpaperHttp.downloadToFile(url, temp, referer = item.page)) {
                                throw IOException("Download failed")
                            }
                            if (!temp.isFile || temp.length() < 512L) {
                                throw IOException("Downloaded file was empty")
                            }
                            val header = readHeader(temp)
                            val container = videoExtension(header)
                            if (container == null && !looksLikeImage(header)) {
                                throw IOException("Not a wallpaper file")
                            }
                            val target = if (container != null) {
                                File(context.filesDir, "aerix_wallpaper_$stamp.$container")
                            } else {
                                File(context.filesDir, "aerix_wallpaper_$stamp.img")
                            }
                            if (!temp.renameTo(target)) {
                                temp.copyTo(target, overwrite = true)
                                temp.delete()
                            }
                            if (target.length() < 512L) {
                                target.delete()
                                throw IOException("Could not write wallpaper")
                            }
                            AerixWallpaperDownload(target, isVideo = container != null)
                        } finally {
                            if (temp.exists()) runCatching { temp.delete() }
                        }
                    }
                    attempt.onSuccess { written = it }
                    if (written != null) break
                    lastFailure = attempt.exceptionOrNull()
                }

                val result = written ?: throw (lastFailure ?: IOException("Download failed"))
                removeOldWallpapers(context, result.file)
                result
            }.getOrNull()
        }

    private fun readHeader(file: File): ByteArray = runCatching {
        file.inputStream().use { input ->
            val buffer = ByteArray(64)
            val read = input.read(buffer)
            if (read > 0) buffer.copyOf(read) else ByteArray(0)
        }
    }.getOrDefault(ByteArray(0))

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
            // AVIF/HEIC stills share the ISO-BMFF `ftyp` box, but they are not playable video.
            val brand = String(bytes, 8, 4, Charsets.US_ASCII).lowercase()
            if (brand == "avif" || brand == "avis" || brand == "heic" || brand == "heix" ||
                brand == "mif1" || brand == "msf1"
            ) {
                return null
            }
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

    /* ------------------------------ listing ------------------------------ */

    private data class ListingCard(
        val preview: String,
        val still: String,
        val video: String? = null,
        val videoFallback: String? = null,
        val videoResolved: Boolean = false
    )

    /**
     * Card-scoped parsing.
     *
     * Tag pages are full of site chrome: logos, hero screenshots and the "Free Live Wallpapers for
     * Windows" banner. Scraping every matching `<img>` pulled those in, which is exactly why the grid
     * showed the same desktophut banner over and over. Every card is now read from its own markup:
     * Wallsflow's `<article data-video-src>` block, or the post anchor that wraps the thumbnail.
     * Relative URLs and unquoted attributes (MotionBGs) are normalised before matching.
     */
    private fun parseListing(html: String, source: AerixWallpaperSource): List<AerixWallpaperItem> {
        val cards = LinkedHashMap<String, AerixWallpaperItem>()
        val base = source.base

        // Wallsflow puts the image and playable mp4 beside an empty overlay link inside <article>.
        if (source == AerixWallpaperSource.WALLSFLOW) {
            for (article in ARTICLE.findAll(html)) {
                val attrs = article.groupValues[1]
                val inner = article.groupValues[2]
                val imgTag = IMG_TAG.find(inner)?.value ?: continue
                val rawSrc = imageSrc(imgTag, base) ?: continue
                val media = mediaFor(rawSrc, source, inner) ?: continue
                val video = attrValue(attrs, DATA_VIDEO_SRC_ATTR)
                    ?.let { resolveUrl(it, base) }
                    ?: media.video
                    ?: listingVideo(inner, source, base)
                val href = postLinks(inner, source).firstOrNull()
                val alt = attrValue(imgTag, ALT_ATTR)?.let { decodeEntities(it) }
                val title = cleanAlt(alt) ?: titleOf(media.preview.substringAfterLast('/'))
                val id = identity(media.still)
                if (cards.containsKey(id)) continue
                cards[id] = AerixWallpaperItem(
                    id = id,
                    title = title,
                    preview = media.preview,
                    still = media.still,
                    videoUrl = video,
                    videoFallback = media.videoFallback,
                    page = href,
                    source = source.label,
                    quality = qualityScore(media.still) + (if (video != null) 500 else 0),
                    videoResolved = video != null
                )
            }
        }

        // Everything else links each card to its detail page and nests the image in the anchor.
        for (anchor in ANCHOR.findAll(html)) {
            val attrs = anchor.groupValues[1]
            val inner = anchor.groupValues[2]
            val href = resolveUrl(attrValue(attrs, HREF_ATTR), base) ?: continue
            if (!isPostLink(href, source)) continue
            val imgTag = IMG_TAG.find(inner)?.value ?: continue
            val rawSrc = imageSrc(imgTag, base) ?: continue
            val media = mediaFor(rawSrc, source, inner) ?: continue
            val video = media.video ?: listingVideo(inner, source, base)
            val alt = attrValue(imgTag, ALT_ATTR)?.let { decodeEntities(it) }
            val title = cleanAlt(alt) ?: titleOf(media.preview.substringAfterLast('/'))
            val id = identity(media.still)
            if (cards.containsKey(id)) continue
            cards[id] = AerixWallpaperItem(
                id = id,
                title = title,
                preview = media.preview,
                still = media.still,
                videoUrl = video,
                videoFallback = media.videoFallback,
                page = href,
                source = source.label,
                quality = qualityScore(media.still) + (if (video != null) 500 else 0),
                videoResolved = media.videoResolved && video != null
            )
        }

        // Safety net for a layout change or a JS-only page. The chrome filter still applies.
        if (cards.isEmpty()) {
            fallbackCards(html, source).forEach { item -> cards.putIfAbsent(item.id, item) }
        }

        return cards.values
            .sortedWith(
                compareByDescending<AerixWallpaperItem> { it.isVideo }
                    .thenByDescending { it.quality }
            )
            .take(MAX_ITEMS)
    }

    /** True when the href is a wallpaper detail page on that site (never a tag, image or asset). */
    private fun isPostLink(href: String, source: AerixWallpaperSource): Boolean {
        val url = href.substringBefore('#').substringBefore('?')
        return when (source) {
            AerixWallpaperSource.WALLSFLOW ->
                url.startsWith("https://wallsflow.com/live-wallpapers/")

            AerixWallpaperSource.DESKTOPHUT -> {
                val prefix = when {
                    url.startsWith("https://www.desktophut.com/") ->
                        "https://www.desktophut.com/"
                    url.startsWith("https://desktophut.com/") -> "https://desktophut.com/"
                    else -> ""
                }
                if (prefix.isEmpty()) return false
                val tail = url.removePrefix(prefix).trimEnd('/')
                tail.isNotBlank() &&
                    !tail.contains('/') &&
                    !tail.startsWith("tag") &&
                    !tail.startsWith("page") &&
                    CHROME_WORDS.none { tail.contains(it, true) }
            }

            AerixWallpaperSource.MOEWALLS ->
                MOEWALLS_POST.matches(url)

            AerixWallpaperSource.MOTIONBGS ->
                MOTIONBGS_POST.matches(url) && CHROME_WORDS.none { url.contains(it, true) }
        }
    }

    /** Maps a card image to its preview/still/video flavours, or null when it is site chrome. */
    private fun mediaFor(
        src: String,
        source: AerixWallpaperSource,
        cardHtml: String
    ): ListingCard? = when (source) {
        AerixWallpaperSource.WALLSFLOW -> {
            if (!WALLSFLOW_THUMB.matches(src)) {
                null
            } else {
                ListingCard(preview = src, still = src.replace("/thumbs/", "/"))
            }
        }

        AerixWallpaperSource.MOEWALLS -> {
            val match = MOEWALLS_THUMB.find(src)
            if (match == null) {
                null
            } else {
                ListingCard(
                    preview = src,
                    still = SIZE_SUFFIX.replace(src, ""),
                    video = moeWallsPreviewFromThumb(src)
                )
            }
        }

        AerixWallpaperSource.MOTIONBGS -> {
            val match = MOTIONBGS_THUMB.find(src)
            if (match == null) {
                null
            } else {
                val id = match.groupValues[1]
                val file = match.groupValues[2]
                ListingCard(
                    preview = src,
                    still = "https://motionbgs.com/media/$id/$file",
                    video = "https://motionbgs.com/dl/4k/$id",
                    videoFallback = "https://motionbgs.com/dl/hd/$id",
                    videoResolved = true
                )
            }
        }

        AerixWallpaperSource.DESKTOPHUT -> {
            val name = src.substringAfterLast('/').lowercase()
            val allowed = DESKTOPHUT_IMAGE.matches(src) &&
                CHROME_WORDS.none { name.contains(it) } &&
                (DESKTOPHUT_FILE.matches(name) || name.startsWith("thumb_"))
            if (!allowed) {
                null
            } else {
                ListingCard(
                    preview = src,
                    still = src,
                    video = listingVideo(cardHtml, source, source.base),
                    videoResolved = false
                )
            }
        }
    }

    /**
     * Direct-image scan used when a page yields no usable anchors.
     *
     * Post links are paired by document order to keep the video lookup working on a layout change.
     */
    private fun fallbackCards(html: String, source: AerixWallpaperSource): List<AerixWallpaperItem> {
        val alts = altIndex(html, source.base)
        val pages = postLinks(html, source)
        val cards = ArrayList<AerixWallpaperItem>()
        IMG_TAG.findAll(html).forEach { tag ->
            val src = imageSrc(tag.value, source.base) ?: return@forEach
            val media = mediaFor(src, source, tag.value) ?: return@forEach
            val video = media.video
            cards += AerixWallpaperItem(
                id = identity(media.still),
                title = cleanAlt(alts[src]) ?: titleOf(media.preview.substringAfterLast('/')),
                preview = media.preview,
                still = media.still,
                videoUrl = video,
                videoFallback = media.videoFallback,
                source = source.label,
                quality = qualityScore(media.still) + (if (video != null) 500 else 0),
                videoResolved = media.videoResolved && video != null
            )
        }
        val seen = LinkedHashMap<String, AerixWallpaperItem>()
        cards.distinctBy { it.id }.forEachIndexed { index, item ->
            seen.putIfAbsent(
                item.id,
                if (item.page.isNullOrBlank()) item.copy(page = pages.getOrNull(index)) else item
            )
        }
        return seen.values.toList()
    }

    /** Detail-page links in document order, used for the video second pass. */
    private fun postLinks(html: String, source: AerixWallpaperSource): List<String> {
        val found = LinkedHashSet<String>()
        for (anchor in ANCHOR.findAll(html)) {
            val rawHref = attrValue(anchor.groupValues[1], HREF_ATTR) ?: continue
            val url = resolveUrl(rawHref, source.base) ?: continue
            if (isPostLink(url, source)) found += url
        }
        return found.toList()
    }

    /** Direct video URLs exposed by markup, in document order and resolved against [base]. */
    private fun listingVideo(markup: String, source: AerixWallpaperSource, base: String): String? {
        val found = videoUrlsFromMarkup(markup, base)
        if (found.isEmpty()) return null
        if (source == AerixWallpaperSource.MOTIONBGS) {
            return found.firstOrNull { it.contains("/dl/") } ?: found.firstOrNull()
        }
        return found.firstOrNull()
    }

    /** Pulls all direct video URLs out of a page or card fragment (attributes, tags and inline data). */
    private fun videoUrlsFromMarkup(markup: String, base: String): List<String> {
        val found = LinkedHashSet<String>()
        fun addUrl(raw: String?) {
            val url = resolveUrl(raw, base) ?: return
            if (isVideoUrl(url)) found += url
        }
        val direct = attrValue(markup, DATA_VIDEO_SRC_ATTR)
        if (!direct.isNullOrBlank()) addUrl(direct)
        for (match in VIDEO_TAG.findAll(markup)) {
            val tag = match.value
            val raw = attrValue(tag, DATA_SRC_ATTR)?.takeIf { it.isNotBlank() }
                ?: attrValue(tag, SRC_ATTR)
            addUrl(raw)
        }
        for (match in SOURCE_TAG.findAll(markup)) {
            val tag = match.value
            val raw = attrValue(tag, DATA_SRC_ATTR)?.takeIf { it.isNotBlank() }
                ?: attrValue(tag, SRC_ATTR)
            val resolved = resolveUrl(raw, base) ?: continue
            val type = attrValue(tag, TYPE_ATTR)?.lowercase().orEmpty()
            if (isVideoUrl(resolved) || type.startsWith("video/")) found += resolved
        }
        val cleaned = markup.replace("\\/", "/")
        for (match in ABSOLUTE_VIDEO_URL.findAll(cleaned)) addUrl(match.value)
        for (match in QUOTED_RELATIVE_VIDEO_URL.findAll(cleaned)) addUrl(match.groupValues[1])
        return found.toList()
    }

    private fun wallsflowVideos(html: String, pageUrl: String): VideoChoice? {
        val clean = html.replace("\\/", "/")
        val jsonUrl = JSON_LD_CONTENT_URL.findAll(clean).mapNotNull { match ->
            resolveUrl(decodeEntities(match.groupValues[1]), pageUrl)
                ?.takeIf { isVideoUrl(it) }
        }.firstOrNull()
        val videos = videoUrlsFromMarkup(html, pageUrl)
        val primary = jsonUrl ?: videos.firstOrNull() ?: return null
        return VideoChoice(primary)
    }

    private fun desktophutVideos(
        html: String,
        pageUrl: String,
        item: AerixWallpaperItem
    ): VideoChoice? {
        val clean = html.replace("\\/", "/")
        val jsonUrl = JSON_LD_CONTENT_URL.findAll(clean).mapNotNull { match ->
            resolveUrl(decodeEntities(match.groupValues[1]), pageUrl)
                ?.takeIf { isVideoUrl(it) }
        }.firstOrNull()
        val stillKey = item.still?.substringAfterLast('/')?.substringBeforeLast('.')
            ?.takeIf { it.length >= 6 }?.lowercase()
        val pageSlug = pageUrl.trimEnd('/').substringAfterLast('/')
            .takeIf { it.length >= 4 }?.lowercase()
        // Keep related-wallpaper recommendations out of this card's candidates.
        val discovered = videoUrlsFromMarkup(html, pageUrl).filter { candidate ->
            val lower = candidate.lowercase()
            (stillKey != null && lower.contains(stillKey)) ||
                (pageSlug != null && lower.contains(pageSlug))
        }
        val full = (listOfNotNull(jsonUrl) + discovered)
            .distinct()
            .filter { isVideoUrl(it) && !isPreviewUrl(it) }
            .maxByOrNull { qualityScore(it) }
        val preview = item.videoUrl?.takeIf { it.isNotBlank() && isVideoUrl(it) }
            ?: discovered.firstOrNull { isPreviewUrl(it) }
            ?: discovered.firstOrNull { isVideoUrl(it) }
        val primary = full ?: preview ?: return null
        return VideoChoice(primary, preview?.takeIf { it != primary })
    }

    private fun moewallsVideos(
        html: String,
        pageUrl: String,
        item: AerixWallpaperItem
    ): VideoChoice? {
        val videos = videoUrlsFromMarkup(html, pageUrl)
        val preview = videos.firstOrNull { it.contains("/preview/") || it.endsWith(".webm", true) }
            ?: videos.firstOrNull()
            ?: item.videoUrl?.takeIf { it.isNotBlank() }
            ?: item.preview?.let { moeWallsPreviewFromThumb(it) }
        val token = MOE_DOWNLOAD.find(html)?.value
            ?.let { attrValue(it, DATA_URL_ATTR) }
            ?.let { decodeEntities(it).trim() }
            ?.takeIf { it.isNotBlank() }
        val full = token?.let { value ->
            if (value.startsWith("http://") || value.startsWith("https://") ||
                value.startsWith("//")
            ) {
                resolveUrl(value, pageUrl)
            } else {
                "https://go.moewalls.com/download.php?video=$value"
            }
        }
        val primary = full ?: preview ?: return null
        val fallback = preview?.takeIf { it != primary }
            ?: item.videoFallback?.takeIf { it != primary }
        return VideoChoice(primary, fallback)
    }

    private fun motionBgsVideos(html: String, pageUrl: String): VideoChoice? {
        val downloads = MOTIONBGS_DL.findAll(html).map { match ->
            val quality = match.groupValues[1].lowercase()
            val id = match.groupValues[2]
            Triple(if (quality == "4k") 2 else 1, quality, "https://motionbgs.com/dl/$quality/$id")
        }.sortedByDescending { it.first }.toList()
        val previewVideos = videoUrlsFromMarkup(html, pageUrl)
        val primary = downloads.firstOrNull()?.third
            ?: previewVideos.maxByOrNull { qualityScore(it) }
            ?: return null
        val fallback = downloads.firstOrNull { it.third != primary }?.third
            ?: previewVideos.filter { it != primary }.maxByOrNull { qualityScore(it) }
        return VideoChoice(primary, fallback)
    }

    /* ------------------------------ helpers ------------------------------ */

    /** Reads an attribute whether it is double-quoted, single-quoted or unquoted (MotionBGs). */
    private fun attrValue(tag: String, regex: Regex): String? {
        val match = regex.find(tag) ?: return null
        val doubleQuoted = match.groupValues[1]
        val singleQuoted = match.groupValues[2]
        val unquoted = match.groupValues[3]
        return when {
            doubleQuoted.isNotEmpty() -> doubleQuoted
            singleQuoted.isNotEmpty() -> singleQuoted
            unquoted.isNotEmpty() -> unquoted
            else -> ""
        }
    }

    /** Best image URL of an `<img>` tag: lazy `data-src`, then `srcset`, then `src`. */
    private fun imageSrc(tag: String, base: String): String? {
        val raw = attrValue(tag, DATA_SRC_ATTR)?.takeIf { it.isNotBlank() }
            ?: attrValue(tag, SRCSET_ATTR)?.trim()?.takeIf { it.isNotBlank() }
                ?.substringBefore(',')?.trim()?.substringBefore(' ')
            ?: attrValue(tag, SRC_ATTR)?.takeIf { it.isNotBlank() }
            ?: return null
        return resolveUrl(raw, base)
    }

    /** `src -> alt` for every image on the page: the sites' own alt text makes the best titles. */
    private fun altIndex(html: String, base: String): Map<String, String> {
        val index = HashMap<String, String>()
        IMG_TAG.findAll(html).forEach { match ->
            val tag = match.value
            val src = imageSrc(tag, base) ?: return@forEach
            val alt = attrValue(tag, ALT_ATTR)?.let { decodeEntities(it) }
            if (!alt.isNullOrBlank()) index[src] = alt
        }
        return index
    }

    private fun decodeEntities(value: String): String = value
        .replace("&amp;", "&")
        .replace("&#038;", "&")
        .replace("&#39;", "'")
        .replace("&#039;", "'")
        .replace("&quot;", "")
        .replace("\\/", "/")

    /** Turns "Foggy Taiga live wallpaper for desktop" into "Foggy Taiga". */
    private fun cleanAlt(raw: String?): String? {
        var text = raw?.trim().orEmpty()
        if (text.length < 3) return null
        text = text.split(" - ").first().split(" | ").first().trim()
        val suffixes = listOf(
            " live wallpaper for desktop",
            " live wallpaper for pc",
            " live wallpaper for mobile",
            " live wallpapers",
            " live wallpaper",
            " animated wallpaper",
            " wallpaper for desktop",
            " wallpapers",
            " wallpaper",
            " 4k",
            " hd"
        )
        var changed = true
        while (changed) {
            changed = false
            suffixes.forEach { suffix ->
                if (text.endsWith(suffix, ignoreCase = true)) {
                    text = text.dropLast(suffix.length).trim()
                    changed = true
                }
            }
        }
        if (text.length < 3) return null
        return if (text.none { it.isUpperCase() }) {
            text.split(' ')
                .filter { it.isNotBlank() }
                .joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }
        } else {
            text
        }
    }

    private fun titleOf(rawName: String): String {
        var name = rawName.substringBefore('?')
        name = name.substringAfterLast('/')
        name = SIZE_SUFFIX.replace(name, "")
        name = DOT_SIZE_SUFFIX.replace(name, "")
        name = name.substringBeforeLast('.')
        name = name.substringAfter('_').ifBlank { name }
        name = name.removeSuffix("-wallsflow-com")
        name = name.removeSuffix("-thumb")
        name = name.replace(HASH_PREFIX, "")
        return name
            .replace('-', ' ')
            .replace('_', ' ')
            .replace(Regex("""\s+"""), " ")
            .trim()
            .split(' ')
            .filter { it.isNotBlank() }
            .joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }
            .ifBlank { "Minecraft wallpaper" }
    }

    /** Resolves absolute, protocol-relative, root-relative and path-relative URLs against [base]. */
    private fun resolveUrl(raw: String?, base: String): String? {
        var value = raw?.trim().orEmpty()
        if (value.isEmpty()) return null
        value = decodeEntities(value).replace(" ", "%20")
        if (value.startsWith("//")) return "https:$value"
        if (value.startsWith("http://") || value.startsWith("https://")) return value
        if (value.startsWith("data:") || value.startsWith("javascript:") || value.startsWith("#")) {
            return null
        }
        return runCatching { URL(URL(base), value).toString() }.getOrNull()
    }

    private fun isVideoUrl(url: String): Boolean {
        val path = url.lowercase().substringBefore('?').substringBefore('#')
        return path.endsWith(".mp4") || path.endsWith(".webm") || path.endsWith(".m4v") ||
            path.contains("/dl/4k/") || path.contains("/dl/hd/")
    }

    private fun isPreviewUrl(url: String): Boolean {
        val lower = url.lowercase()
        return lower.contains("/previews/") || lower.contains("/preview/") ||
            lower.contains("-preview.") || lower.contains("-player.")
    }

    private fun moeWallsPreviewFromThumb(thumb: String): String? {
        val match = MOEWALLS_THUMB.find(thumb) ?: return null
        val year = match.groupValues[1]
        val name = match.groupValues[2]
        return "https://moewalls.com/wp-content/uploads/preview/$year/$name-preview.webm"
    }

    /** Stable identity for dedupe: no query/fragment, no thumbnail size, https normalised. */
    private fun identity(url: String): String {
        var value = url.substringBefore('?').substringBefore('#').lowercase()
        value = value.replace("/thumbs/", "/")
        value = SIZE_SUFFIX.replace(value, "")
        value = DOT_SIZE_SUFFIX.replace(value, "")
        value = value.replace("http://", "https://")
        return value
    }

    private fun qualityScore(url: String): Int {
        val lower = url.lowercase()
        var score = 0
        if (lower.contains("4k") || lower.contains("2160")) score += 2160
        if (lower.contains("1440")) score += 1440
        if (lower.contains("1080") || lower.contains("full")) score += 1080
        if (lower.contains("720")) score += 720
        SIZE_QUALITY.find(lower)?.let { match -> score += match.groupValues[1].toIntOrNull() ?: 0 }
        if (lower.contains("thumb") || lower.contains("small") || lower.contains("preview")) score -= 400
        return score
    }

    private fun attrRegex(name: String): Regex = Regex(
        """(?:^|\s)${Regex.escape(name)}\s*=\s*(?:"([^"]*)"|'([^']*)'|([^\s"'=<>`]+))""",
        RegexOption.IGNORE_CASE
    )

    private val WALLSFLOW_THUMB = Regex(
        """https://cloud\.wallsflow\.com/posts/[0-9]{4}-[0-9]{2}/thumbs/[^"'\\\s]+\.(?:webp|jpe?g|png)""",
        RegexOption.IGNORE_CASE
    )
    private val DESKTOPHUT_IMAGE = Regex(
        """https://www\.desktophut\.com/images/[A-Za-z0-9_()\-.]+\.(?:webp|jpe?g|png)""",
        RegexOption.IGNORE_CASE
    )
    private val MOEWALLS_THUMB = Regex(
        """https://moewalls\.com/wp-content/uploads/(\d{4})/\d{2}/([^/"'\\\s]+?)-thumb(?:-\d+x\d+)?\.(?:jpe?g|png|webp)""",
        RegexOption.IGNORE_CASE
    )
    private val MOEWALLS_POST = Regex(
        """https://moewalls\.com/[a-z0-9\-]+/[a-z0-9\-]+-live-wallpaper/?""",
        RegexOption.IGNORE_CASE
    )
    private val MOTIONBGS_THUMB = Regex(
        """https://motionbgs\.com/i/c/\d+x\d+/media/(\d+)/([^"'\\\s]+?\.(?:jpe?g|png|webp))""",
        RegexOption.IGNORE_CASE
    )
    private val MOTIONBGS_POST = Regex(
        """https://motionbgs\.com/[a-z0-9][a-z0-9\-]{2,}/?""",
        RegexOption.IGNORE_CASE
    )
    private val MOTIONBGS_DL = Regex(
        """(?:https?://motionbgs\.com)?/dl/(4k|hd)/(\d+)""",
        RegexOption.IGNORE_CASE
    )
    private val ABSOLUTE_VIDEO_URL = Regex(
        """https?://[^"'\\\s<>]+?\.(?:mp4|webm|m4v)(?:\?[^"'\\\s<>]*)?""",
        RegexOption.IGNORE_CASE
    )
    private val QUOTED_RELATIVE_VIDEO_URL = Regex(
        """["'](/(?![/])[^"'\\\s<>]+?\.(?:mp4|webm|m4v)(?:\?[^"'\\\s<>]*)?)["']""",
        RegexOption.IGNORE_CASE
    )
    private val JSON_LD_CONTENT_URL = Regex(
        "\"contentUrl\"\\s*:\\s*\"([^\"]+)\"",
        RegexOption.IGNORE_CASE
    )
    private val SIZE_SUFFIX = Regex("""-\d{1,4}x\d{1,4}(?=\.[a-z]{3,4})""", RegexOption.IGNORE_CASE)
    private val DOT_SIZE_SUFFIX = Regex("""\.\d{2,4}x\d{2,4}(?=\.[a-z]{3,4})""", RegexOption.IGNORE_CASE)
    private val ARTICLE = Regex(
        """<article\b([^>]*)>(.*?)</article>""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val IMG_TAG = Regex("""<img\b[^>]*>""", RegexOption.IGNORE_CASE)
    /** One anchor block: the link attributes and everything inside it, so a card image stays with its page. */
    private val ANCHOR = Regex(
        """<a\b([^>]*)>(.*?)</a>""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val VIDEO_TAG = Regex("""<video\b[^>]*>""", RegexOption.IGNORE_CASE)
    private val SOURCE_TAG = Regex("""<source\b[^>]*>""", RegexOption.IGNORE_CASE)
    private val MOE_DOWNLOAD = Regex(
        """<a\b[^>]*\bid\s*=\s*["']?moe-download["']?[^>]*>""",
        RegexOption.IGNORE_CASE
    )
    /** Filenames that belong to the site layout, never to a wallpaper. */
    private val CHROME_WORDS = listOf(
        "logo", "icon", "favicon", "banner", "hero", "avatar", "sprite", "screenshot",
        "placeholder", "watermark", "free-live-wallpapers", "og-"
    )
    private val HREF_ATTR = attrRegex("href")
    private val SRC_ATTR = attrRegex("src")
    private val DATA_SRC_ATTR = attrRegex("data-src")
    private val SRCSET_ATTR = attrRegex("srcset")
    private val ALT_ATTR = attrRegex("alt")
    private val DATA_VIDEO_SRC_ATTR = attrRegex("data-video-src")
    private val DATA_URL_ATTR = attrRegex("data-url")
    private val TYPE_ATTR = attrRegex("type")
    private val SIZE_QUALITY = Regex("""-(\d{1,4})x(\d{1,4})""", RegexOption.IGNORE_CASE)
    /** A real desktophut wallpaper file: `<id>-<slug>.webp` or a numeric upload id. */
    private val DESKTOPHUT_FILE = Regex(
        """^(?:[a-z0-9]{6,14}-[a-z0-9][a-z0-9\-]{4,}|\d{9,})\.(?:webp|jpe?g|png)$""",
        RegexOption.IGNORE_CASE
    )
    /** Desktophut prefixes file names with a random id, e.g. `vB5FD5g1qh-minecraft-sunset.webp`. */
    private val HASH_PREFIX = Regex("""^[A-Za-z0-9]{8,14}-""")
}

/** Tiny HTTP layer: browser headers (several of these hosts reject anything else), gzip, retries. */
internal object AerixWallpaperHttp {

    data class Response(val code: Int, val body: String?, val error: String? = null) {
        fun describeFailure(label: String): String = when {
            error != null -> "Could not reach $label: $error"
            code == 403 || code == 401 -> "$label refused the request (HTTP $code). Open the site instead."
            code == 404 -> "$label page moved (HTTP 404). Open the site instead."
            code in 500..599 -> "$label is having trouble (HTTP $code). Retry in a moment."
            else -> "Could not read $label (HTTP $code). Retry in a moment."
        }
    }

    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) " +
            "Chrome/122.0.0.0 Mobile Safari/537.36"

    /** Text fetch with retries; [code] is the last HTTP status seen. */
    fun get(url: String, referer: String? = null, attempts: Int = 2): Response {
        var lastCode = -1
        var lastError: String? = null
        repeat(attempts) { attempt ->
            val result = runCatching {
                val connection = open(url, referer)
                try {
                    val code = connection.responseCode
                    lastCode = code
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
            }
            val body = result.getOrNull()
            if (!body.isNullOrBlank()) return Response(lastCode, body)
            lastError = result.exceptionOrNull()?.message
            if (attempt < attempts - 1) runCatching { Thread.sleep(350L * (attempt + 1)) }
        }
        return Response(lastCode, null, lastError ?: "network unavailable")
    }

    /** Text fetch that returns the body or null (used for the best effort video lookup). */
    fun getText(url: String, referer: String? = null, attempts: Int = 1): String? =
        get(url, referer, attempts).body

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

    /** Streams a (potentially large) video or image straight to [target]; false on any failure. */
    fun downloadToFile(
        url: String,
        target: File,
        referer: String? = null,
        attempts: Int = 2
    ): Boolean {
        repeat(attempts) { attempt ->
            val ok = runCatching {
                val connection = open(url, referer)
                connection.readTimeout = 30000
                try {
                    val code = connection.responseCode
                    if (code !in 200..299) throw IOException("HTTP $code")
                    val encoding = runCatching { connection.contentEncoding }.getOrNull()
                    val raw = connection.inputStream
                    val stream = if (encoding?.contains("gzip", true) == true) {
                        GZIPInputStream(raw)
                    } else {
                        raw
                    }
                    stream.use { input ->
                        target.outputStream().use { output ->
                            val chunk = ByteArray(64 * 1024)
                            while (true) {
                                val read = input.read(chunk)
                                if (read <= 0) break
                                output.write(chunk, 0, read)
                            }
                        }
                    }
                    if (!target.isFile || target.length() < 512L) {
                        throw IOException("empty download")
                    }
                    true
                } finally {
                    connection.disconnect()
                }
            }.getOrElse { false }
            if (ok) return true
            runCatching { target.delete() }
            if (attempt < attempts - 1) runCatching { Thread.sleep(400L * (attempt + 1)) }
        }
        return false
    }

    private fun open(url: String, referer: String?): HttpURLConnection {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 12000
        connection.readTimeout = 15000
        connection.instanceFollowRedirects = true
        connection.setRequestProperty("User-Agent", USER_AGENT)
        connection.setRequestProperty(
            "Accept",
            "text/html,application/xhtml+xml,application/xml;q=0.9," +
                "image/webp,image/*,video/mp4,video/webm,video/*,*/*;q=0.8"
        )
        connection.setRequestProperty("Accept-Language", "en-US,en;q=0.9")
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
                if (total > 64 * 1024 * 1024) break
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
    val bitmaps = LruCache<String, ImageBitmap>(72)

    val bytes: LruCache<String, ByteArray> = object : LruCache<String, ByteArray>(16 * 1024 * 1024) {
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
    var scanning by remember { mutableStateOf(false) }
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
        } else {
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
                ?: if (result.items.isEmpty()) {
                    "Nothing found on ${selected?.label ?: "these sites"}."
                } else {
                    null
                }
            loading = false
        }

        // Second pass: post pages are opened for any card that still needs its final video link.
        // The grid is already on screen at this point, so a slow site can never hold the page hostage.
        if (wallpapers.isNotEmpty() &&
            wallpapers.any { !it.videoResolved && !it.page.isNullOrBlank() }
        ) {
            scanning = true
            val enriched = AerixWallpapers.findVideos(wallpapers)
            if (enriched.isNotEmpty()) {
                val byId = enriched.associateBy { it.id }
                wallpapers = wallpapers.map { byId[it.id] ?: it }
                note = "${enriched.size} video wallpaper${if (enriched.size == 1) "" else "s"} found"
            }
            scanning = false
        }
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
                    ?: when {
                        scanning -> "Looking for video versions…"
                        source != null -> source?.caption.orEmpty()
                        else -> "Mixed feed from all four sites · tap a wallpaper to apply it"
                    },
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
                                        val download = AerixWallpapers.download(item, context)
                                        if (download == null) {
                                            note = "Could not download ${item.title}. Try another one."
                                        } else {
                                            val tint = if (download.isVideo) {
                                                null
                                            } else {
                                                withContext(Dispatchers.IO) {
                                                    averageTint(download.file)
                                                }
                                            }
                                            AerixSession.setWallpaper(
                                                download.file.absolutePath,
                                                download.isVideo,
                                                tint,
                                                origin = item.id
                                            )
                                            appliedId = item.id
                                            note = when {
                                                download.isVideo ->
                                                    "Applied ${item.title} as a live wallpaper"
                                                item.isVideo ->
                                                    "Applied ${item.title} (video missing, still used)"
                                                else -> "Applied ${item.title}"
                                            }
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
                url = item.preview ?: item.still,
                modifier = Modifier.fillMaxSize(),
                placeholderLabel = null
            )
            if (item.isVideo) {
                Badge(
                    text = "VIDEO",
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
