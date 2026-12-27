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
import android.net.Uri
import androidx.compose.foundation.background
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.ui.components.VideoPlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

enum class AerixWidgetKind(val label: String) {
    OPTION("Launcher option"),
    IMAGE("Image"),
    VIDEO("Video"),
    INSTANCE("Instance")
}

/** One item placed on the dashboard by the user. All geometry is 0..1 relative. */
data class AerixWidget(
    val id: String,
    val kind: AerixWidgetKind,
    val label: String,
    val route: String? = null,
    val filePath: String? = null,
    val versionName: String? = null,
    val x: Float = 0.5f,
    val y: Float = 0.45f,
    val scale: Float = 1f,
    val opacity: Float = 1f,
    val radius: Float = 22f,
    val loop: Boolean = true
)

/* ------------------------------- storage --------------------------------- */

private const val WIDGET_PREFS = "aerix_dashboard"

fun AerixSession.loadWidgets(context: Context) {
    val store = context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
    val raw = store.getString("items", null) ?: return
    runCatching {
        val array = org.json.JSONArray(raw)
        val parsed = ArrayList<AerixWidget>(array.length())
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            parsed.add(
                AerixWidget(
                    id = item.optString("id"),
                    kind = runCatching {
                        AerixWidgetKind.valueOf(item.optString("kind"))
                    }.getOrDefault(AerixWidgetKind.OPTION),
                    label = item.optString("label"),
                    route = item.optString("route").takeIf { it.isNotBlank() },
                    filePath = item.optString("file").takeIf { it.isNotBlank() },
                    versionName = item.optString("version").takeIf { it.isNotBlank() },
                    x = item.optDouble("x", 0.5).toFloat(),
                    y = item.optDouble("y", 0.45).toFloat(),
                    scale = item.optDouble("scale", 1.0).toFloat(),
                    opacity = item.optDouble("opacity", 1.0).toFloat(),
                    radius = item.optDouble("radius", 22.0).toFloat(),
                    loop = item.optBoolean("loop", true)
                )
            )
        }
        AerixSession.setWidgets(parsed, context)
    }
}

private fun persistWidgets(context: Context, widgets: List<AerixWidget>) {
    runCatching {
        val array = org.json.JSONArray()
        widgets.forEach { widget ->
            array.put(
                org.json.JSONObject().apply {
                    put("id", widget.id)
                    put("kind", widget.kind.name)
                    put("label", widget.label)
                    put("route", widget.route ?: "")
                    put("file", widget.filePath ?: "")
                    put("version", widget.versionName ?: "")
                    put("x", widget.x.toDouble())
                    put("y", widget.y.toDouble())
                    put("scale", widget.scale.toDouble())
                    put("opacity", widget.opacity.toDouble())
                    put("radius", widget.radius.toDouble())
                    put("loop", widget.loop)
                }
            )
        }
        context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("items", array.toString())
            .apply()
    }
}

fun AerixSession.setWidgets(list: List<AerixWidget>, context: Context?) {
    widgets = list
    if (context != null) persistWidgets(context, list)
}

fun AerixSession.addWidget(widget: AerixWidget, context: Context?) {
    // New widgets used to spawn at the exact same centre point and stack.
    // Cascade them so every added item starts visible and grabbable.
    val placed = if (widget.x == 0.5f && widget.y == 0.45f && widgets.isNotEmpty()) {
        val n = widgets.size
        widget.copy(
            x = (0.5f + ((n % 3) - 1) * 0.13f).coerceIn(0.05f, 0.95f),
            y = (0.45f + (((n / 3) % 3) - 1) * 0.13f).coerceIn(0.05f, 0.95f)
        )
    } else {
        widget
    }
    setWidgets(widgets + placed, context)
}

/** Persists the current in-memory copy of one widget (used when a drag ends). */
fun AerixSession.persistWidget(id: String, context: Context?) {
    val current = widgets.firstOrNull { it.id == id } ?: return
    updateWidget(current, context)
}

fun AerixSession.removeWidget(id: String, context: Context?) {
    setWidgets(widgets.filterNot { it.id == id }, context)
    if (selectedWidgetId == id) selectedWidgetId = null
}

fun AerixSession.updateWidget(updated: AerixWidget, context: Context?) {
    setWidgets(widgets.map { if (it.id == updated.id) updated else it }, context)
}

fun newWidgetId(): String = "w-" + UUID.randomUUID().toString()

/* ------------------------------- rendering ------------------------------- */

@Composable
fun DashboardWidgets(
    versions: List<Version>,
    onOpenRoute: (AerixRoute) -> Unit,
    onSelectVersion: (Version) -> Unit,
    containerWidth: androidx.compose.ui.unit.Dp,
    containerHeight: androidx.compose.ui.unit.Dp,
    onMissingWidget: () -> Unit = {}
) {
    val palette = LocalAerixPalette.current
    val context = LocalContext.current
    val editing = AerixSession.editing

    AerixSession.widgets.forEach { widget ->
        val selected = AerixSession.selectedWidgetId == widget.id
        val width = (baseWidth(widget.kind) * widget.scale).dp
        val height = (baseHeight(widget.kind) * widget.scale).dp
        Box(
            modifier = Modifier
                .offset(
                    x = (containerWidth - width).coerceAtLeast(0.dp) * widget.x,
                    y = (containerHeight - height).coerceAtLeast(0.dp) * widget.y
                )
                .alpha(widget.opacity)
                .then(
                    if (editing) {
                        Modifier
                            .pointerInput(widget.id, containerWidth, containerHeight) {
                                val widthPx = containerWidth.toPx().coerceAtLeast(1f)
                                val heightPx = containerHeight.toPx().coerceAtLeast(1f)
                                coroutineScope {
                                // Tap (without dragging) selects the widget.
                                launch {
                                    detectTapGestures {
                                        AerixSession.selectedWidgetId = widget.id
                                    }
                                }
                                detectDragGestures(
                                    onDragStart = {
                                        AerixSession.selectedWidgetId = widget.id
                                    },
                                    onDragEnd = {
                                        AerixSession.persistWidget(widget.id, context)
                                    },
                                    onDragCancel = {
                                        AerixSession.persistWidget(widget.id, context)
                                    }
                                ) { _, drag ->
                                    // Always read the LATEST widget from the session:
                                    // the captured copy goes stale on the first
                                    // frame, which made widgets jump back to their
                                    // start point and appear stuck.
                                    val current = AerixSession.widgets
                                        .firstOrNull { it.id == widget.id } ?: widget
                                    val nextX = (current.x + drag.x / widthPx).coerceIn(0f, 1f)
                                    val nextY = (current.y + drag.y / heightPx).coerceIn(0f, 1f)
                                    if (nextX != current.x || nextY != current.y) {
                                        AerixSession.updateWidget(
                                            current.copy(x = nextX, y = nextY),
                                            null
                                        )
                                    }
                                }
                                }
                            }
                    } else {
                        Modifier.aerixClickable {
                            when (widget.kind) {
                                AerixWidgetKind.OPTION -> widget.route
                                    ?.let { route -> runCatching { AerixRoute.valueOf(route) }.getOrNull() }
                                    ?.let(onOpenRoute)

                                AerixWidgetKind.INSTANCE -> {
                                    val version = versions.firstOrNull {
                                        it.getVersionName() == widget.versionName
                                    }
                                    if (version != null) {
                                        onSelectVersion(version)
                                    } else {
                                        onMissingWidget()
                                    }
                                }

                                // Tapping media opens the editor for it
                                // instead of doing nothing.
                                AerixWidgetKind.IMAGE,
                                AerixWidgetKind.VIDEO -> {
                                    AerixSession.toggleEditing()
                                    AerixSession.selectedWidgetId = widget.id
                                }
                            }
                        }
                    }
                )
                .clip(RoundedCornerShape(widget.radius.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.20f), Color.White.copy(alpha = 0.08f))
                    )
                )
                .then(
                    if (selected && editing) {
                        Modifier.background(palette.primary.copy(alpha = 0.22f))
                    } else {
                        Modifier
                    }
                )
                .size(width = width, height = height),
            contentAlignment = Alignment.Center
        ) {
            when (widget.kind) {
                AerixWidgetKind.IMAGE -> {
                    val art = rememberWallpaperImage(widget.filePath, false)
                    if (art != null) {
                        androidx.compose.foundation.Image(
                            bitmap = art,
                            contentDescription = widget.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        WidgetLabel(widget.label)
                    }
                }

                AerixWidgetKind.VIDEO -> {
                    val videoPath = widget.filePath
                    if (videoPath != null && File(videoPath).isFile) {
                        val uri = remember(videoPath) { Uri.fromFile(File(videoPath)) }
                        VideoPlayer(
                            videoUri = uri,
                            modifier = Modifier.fillMaxSize(),
                            autoPlay = true,
                            loop = widget.loop,
                            muted = true,
                            refreshTrigger = "$videoPath-${widget.loop}"
                        )
                    } else {
                        WidgetLabel(widget.label)
                    }
                }

                AerixWidgetKind.INSTANCE -> {
                    val version = versions.firstOrNull { it.getVersionName() == widget.versionName }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        VersionLogo(version = version, size = (44 * widget.scale).dp)
                        Text(
                            text = widget.label,
                            color = palette.text,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 4.dp, start = 4.dp, end = 4.dp)
                        )
                    }
                }

                AerixWidgetKind.OPTION -> {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            painter = painterResource(iconForRoute(widget.route)),
                            contentDescription = null,
                            tint = palette.text,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = widget.label,
                            color = palette.text,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private fun baseWidth(kind: AerixWidgetKind): Float = when (kind) {
    AerixWidgetKind.OPTION -> 150f
    AerixWidgetKind.INSTANCE -> 110f
    else -> 170f
}

private fun baseHeight(kind: AerixWidgetKind): Float = when (kind) {
    AerixWidgetKind.OPTION -> 52f
    AerixWidgetKind.INSTANCE -> 96f
    else -> 110f
}

@Composable
private fun WidgetLabel(text: String) {
    Text(
        text = text,
        color = LocalAerixPalette.current.textMuted,
        fontSize = 10.sp,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(6.dp)
    )
}

fun iconForRoute(route: String?): Int = when (route) {
    AerixRoute.DISCOVER.name -> R.drawable.aerix_ic_spark
    AerixRoute.LIBRARY.name -> R.drawable.aerix_ic_grid
    AerixRoute.ACCOUNTS.name -> R.drawable.aerix_ic_shirt
    AerixRoute.SETTINGS.name -> R.drawable.aerix_ic_tune
    AerixRoute.MODS.name -> R.drawable.aerix_ic_block
    AerixRoute.WORLDS.name -> R.drawable.aerix_ic_home
    AerixRoute.PACKS.name -> R.drawable.aerix_ic_layers
    AerixRoute.LOGS.name -> R.drawable.aerix_ic_store
    AerixRoute.STORAGE.name -> R.drawable.aerix_ic_memory
    AerixRoute.SERVERS.name -> R.drawable.aerix_ic_grid
    AerixRoute.SCREENSHOTS.name -> R.drawable.aerix_ic_monitor
    AerixRoute.BACKGROUNDS.name -> R.drawable.aerix_ic_layers
    AerixRoute.WALLPAPERS.name -> R.drawable.aerix_ic_store
    else -> R.drawable.aerix_ic_spark
}

/* ------------------------------ edit chrome ------------------------------ */

/** The horizontal editing rail that appears across the top while editing. */
@Composable
fun DashboardEditRail(
    modifier: Modifier = Modifier,
    onAddClick: () -> Unit
) {
    val palette = LocalAerixPalette.current
    val context = androidx.compose.ui.platform.LocalContext.current
    GlassPanel(modifier = modifier.height(58.dp), shape = RoundedCornerShape(50)) {
        LazyRow(
            modifier = Modifier.fillMaxHeight().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(AerixSession.widgets, key = { it.id }) { widget ->
                val selected = AerixSession.selectedWidgetId == widget.id
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (selected) palette.primary.copy(alpha = 0.45f)
                            else Color.White.copy(alpha = 0.12f)
                        )
                        .aerixClickable { AerixSession.selectedWidgetId = widget.id }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        painter = painterResource(iconForRoute(widget.route)),
                        contentDescription = null,
                        tint = palette.text,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = widget.label,
                        color = palette.text,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .aerixClickable { AerixSession.removeWidget(widget.id, context) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "×", color = palette.textMuted, fontSize = 13.sp)
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(palette.primary.copy(alpha = 0.30f))
                        .aerixClickable(onClick = onAddClick)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = "+", color = palette.text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Add", color = palette.text, fontSize = 11.sp)
                }
            }
        }
    }
}

/** Per widget options: size, transparency, corners, media and video loop. */
@Composable
fun DashboardWidgetOptions(modifier: Modifier = Modifier) {
    val palette = LocalAerixPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val widget = AerixSession.widgets.firstOrNull { it.id == AerixSession.selectedWidgetId }
        ?: return
    var mediaError by remember(widget.id) { mutableStateOf<String?>(null) }
    val mediaPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val isVideo = widget.kind == AerixWidgetKind.VIDEO
            scope.launch {
                val file = withContext(Dispatchers.IO) { copyWidgetMedia(context, uri, isVideo) }
                val current = AerixSession.widgets.firstOrNull { it.id == widget.id }
                if (file != null && current != null) {
                    val label = if (current.label == current.kind.label) {
                        file.nameWithoutExtension
                    } else {
                        current.label
                    }
                    AerixSession.updateWidget(
                        current.copy(filePath = file.absolutePath, label = label),
                        context
                    )
                    mediaError = null
                } else {
                    mediaError = "Could not read that file"
                }
            }
        }
    }

    GlassPanel(modifier = modifier.height(96.dp), shape = RoundedCornerShape(24.dp), strong = true) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.width(140.dp)) {
                Text(
                    text = widget.label,
                    color = palette.text,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = mediaError ?: widget.kind.label,
                    color = if (mediaError != null) palette.primary else palette.textMuted,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            SliderColumn("Size") {
                Slider(
                    value = widget.scale,
                    onValueChange = {
                        AerixSession.updateWidget(widget.copy(scale = it), null)
                    },
                    onValueChangeFinished = {
                        AerixSession.persistWidget(widget.id, context)
                    },
                    valueRange = 0.5f..2f
                )
            }
            SliderColumn("Opacity") {
                Slider(
                    value = widget.opacity,
                    onValueChange = {
                        AerixSession.updateWidget(widget.copy(opacity = it), null)
                    },
                    onValueChangeFinished = {
                        AerixSession.persistWidget(widget.id, context)
                    },
                    valueRange = 0.2f..1f
                )
            }
            SliderColumn("Corners") {
                Slider(
                    value = widget.radius,
                    onValueChange = {
                        AerixSession.updateWidget(widget.copy(radius = it), null)
                    },
                    onValueChangeFinished = {
                        AerixSession.persistWidget(widget.id, context)
                    },
                    valueRange = 0f..48f
                )
            }
            if (widget.kind == AerixWidgetKind.VIDEO) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Loop", color = palette.text, fontSize = 11.sp)
                    Switch(
                        checked = widget.loop,
                        onCheckedChange = { loop ->
                            AerixSession.updateWidget(widget.copy(loop = loop), context)
                        }
                    )
                }
            }
            if (widget.kind == AerixWidgetKind.IMAGE || widget.kind == AerixWidgetKind.VIDEO) {
                GlassCapsule(
                    text = "Media",
                    onClick = {
                        mediaPicker.launch(
                            if (widget.kind == AerixWidgetKind.VIDEO) "video/*" else "image/*"
                        )
                    }
                )
            }
            GlassCapsule(
                text = "Remove",
                onClick = { AerixSession.removeWidget(widget.id, context) }
            )
        }
    }
}

/** Copies picked widget media into app storage (runs on IO). */
private fun copyWidgetMedia(context: Context, uri: Uri, isVideo: Boolean): File? = runCatching {
    val ext = if (isVideo) "mp4" else "img"
    val target = File(context.filesDir, "aerix_widget_${System.currentTimeMillis()}.$ext")
    val copied = context.contentResolver.openInputStream(uri)?.use { input ->
        target.outputStream().use { output -> input.copyTo(output) }
        true
    } ?: false
    if (!copied || target.length() == 0L) {
        target.delete()
        null
    } else {
        target
    }
}.getOrNull()

@Composable
private fun SliderColumn(label: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.width(120.dp)) {
        Text(text = label, color = LocalAerixPalette.current.textMuted, fontSize = 9.sp)
        content()
    }
}

/** Sheet listing everything that can be dropped on the dashboard. */
@Composable
fun DashboardAddSheet(
    versions: List<Version>,
    onDismiss: () -> Unit
) {
    val palette = LocalAerixPalette.current
    val context = androidx.compose.ui.platform.LocalContext.current
    var tab by remember { mutableStateOf(0) }
    var hint by remember { mutableStateOf<String?>(null) }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        GlassPanel(
            modifier = Modifier.fillMaxWidth(0.9f).height(320.dp),
            shape = RoundedCornerShape(28.dp),
            strong = true
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Add to dashboard",
                        color = palette.text,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.width(12.dp))
                    ChipToggle("Launcher", tab == 0) { tab = 0 }
                    Spacer(Modifier.width(6.dp))
                    ChipToggle("Widgets", tab == 1) { tab = 1 }
                    Spacer(Modifier.weight(1f))
                    GlassCapsule(text = "Close", onClick = onDismiss)
                }
                Spacer(Modifier.height(10.dp))
                if (tab == 0) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(launcherOptions()) { option ->
                            AddTile(
                                label = option.second,
                                icon = iconForRoute(option.first.name),
                                onClick = {
                                    AerixSession.addWidget(
                                        AerixWidget(
                                            id = newWidgetId(),
                                            kind = AerixWidgetKind.OPTION,
                                            label = option.second,
                                            route = option.first.name
                                        ),
                                        context
                                    )
                                    onDismiss()
                                }
                            )
                        }
                    }
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AerixWidgetKind.entries.filter { it != AerixWidgetKind.OPTION }) { kind ->
                            AddTile(
                                label = kind.label,
                                icon = when (kind) {
                                    AerixWidgetKind.INSTANCE -> R.drawable.aerix_ic_grid
                                    AerixWidgetKind.VIDEO -> R.drawable.aerix_ic_monitor
                                    else -> R.drawable.aerix_ic_layers
                                },
                                onClick = {
                                    when (kind) {
                                        AerixWidgetKind.INSTANCE -> {
                                            val version = versions.firstOrNull()
                                            if (version == null) {
                                                hint = "No instances yet — create one from the Library first."
                                            } else {
                                                AerixSession.addWidget(
                                                    AerixWidget(
                                                        id = newWidgetId(),
                                                        kind = AerixWidgetKind.INSTANCE,
                                                        label = version.getVersionName(),
                                                        versionName = version.getVersionName()
                                                    ),
                                                    context
                                                )
                                                onDismiss()
                                            }
                                        }
                                        else -> {
                                            AerixSession.addWidget(
                                                AerixWidget(
                                                    id = newWidgetId(),
                                                    kind = kind,
                                                    label = kind.label
                                                ),
                                                context
                                            )
                                            onDismiss()
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = hint ?: when (tab) {
                        0 -> "Any launcher screen can live on your dashboard."
                        else -> "Image and video widgets pick their media with the Media button in the widget options."
                    },
                    color = if (hint != null) palette.primary else palette.textMuted,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun ChipToggle(label: String, active: Boolean, onClick: () -> Unit) {
    val palette = LocalAerixPalette.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (active) palette.primary.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.12f)
            )
            .aerixClickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(text = label, color = palette.text, fontSize = 11.sp)
    }
}

@Composable
private fun AddTile(label: String, icon: Int, onClick: () -> Unit) {
    val palette = LocalAerixPalette.current
    Column(
        modifier = Modifier
            .width(104.dp)
            .height(84.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .aerixClickable(onClick = onClick)
            .padding(10.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = palette.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            color = palette.text,
            fontSize = 10.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

fun launcherOptions(): List<Pair<AerixRoute, String>> = listOf(
    AerixRoute.DISCOVER to "Discover",
    AerixRoute.LIBRARY to "Library",
    AerixRoute.ACCOUNTS to "Accounts",
    AerixRoute.SETTINGS to "Settings",
    AerixRoute.MODS to "Mods",
    AerixRoute.WORLDS to "Worlds",
    AerixRoute.PACKS to "Packs",
    AerixRoute.SCREENSHOTS to "Screenshots",
    AerixRoute.SERVERS to "Servers",
    AerixRoute.STORAGE to "Storage",
    AerixRoute.LOGS to "Logs",
    AerixRoute.BACKGROUNDS to "Backgrounds"
)
