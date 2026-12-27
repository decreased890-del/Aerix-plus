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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.zIndex
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.version.installed.Version
import java.io.File
import kotlin.math.abs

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
        AerixSession.widgets = parsed
    }
}

/** Writes the current widget list to disk. Call after a drag/slider settles, not on every frame. */
fun AerixSession.persistWidgets(context: Context?) {
    val ctx = context ?: return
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
        ctx.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("items", array.toString())
            .apply()
    }
}

fun AerixSession.setWidgets(list: List<AerixWidget>, context: Context?) {
    widgets = list
    persistWidgets(context)
}

fun AerixSession.addWidget(widget: AerixWidget, context: Context?) {
    widgets = widgets + widget
    selectedWidgetId = widget.id
    persistWidgets(context)
}

fun AerixSession.removeWidget(id: String, context: Context?) {
    widgets = widgets.filterNot { it.id == id }
    if (selectedWidgetId == id) selectedWidgetId = null
    persistWidgets(context)
}

fun AerixSession.updateWidget(updated: AerixWidget, context: Context?) {
    widgets = widgets.map { if (it.id == updated.id) updated else it }
    persistWidgets(context)
}

/**
 * Edits one widget by id using the freshest value, so sliders and drags never write back a stale
 * copy of the other fields.
 */
fun AerixSession.mutateWidget(
    id: String,
    context: Context? = null,
    transform: (AerixWidget) -> AerixWidget
): AerixWidget? {
    var result: AerixWidget? = null
    widgets = widgets.map { widget ->
        if (widget.id == id) {
            transform(widget).also { result = it }
        } else {
            widget
        }
    }
    persistWidgets(context)
    return result
}

fun newWidgetId(): String = "w" + System.currentTimeMillis().toString(36)

/**
 * Free slot for a new widget: cascades instead of stacking every new item on the exact same spot
 * (which made freshly added widgets look "stuck" on top of each other).
 */
fun AerixSession.freeWidgetSlot(): Pair<Float, Float> {
    val steps = listOf(
        0.32f to 0.30f,
        0.55f to 0.34f,
        0.30f to 0.52f,
        0.58f to 0.56f,
        0.42f to 0.72f,
        0.66f to 0.24f,
        0.24f to 0.72f,
        0.70f to 0.70f,
        0.46f to 0.44f
    )
    steps.forEach { (x, y) ->
        val taken = widgets.any { abs(it.x - x) < 0.09f && abs(it.y - y) < 0.09f }
        if (!taken) return x to y
    }
    return 0.5f to 0.45f
}

/* ------------------------------- rendering ------------------------------- */

@Composable
fun DashboardWidgets(
    versions: List<Version>,
    onOpenRoute: (AerixRoute) -> Unit,
    onSelectVersion: (Version) -> Unit,
    containerWidth: androidx.compose.ui.unit.Dp,
    containerHeight: androidx.compose.ui.unit.Dp
) {
    val palette = LocalAerixPalette.current
    val editing = AerixSession.editing
    val context = LocalContext.current

    AerixSession.widgets.forEach { widget ->
        // Keyed by id so removing one widget never shuffles the state (and the video player) of
        // the others around.
        key(widget.id) {
            val selected = AerixSession.selectedWidgetId == widget.id
            val width = (baseWidth(widget.kind) * widget.scale).dp
            val height = (baseHeight(widget.kind) * widget.scale).dp
            Box(
                modifier = Modifier
                    .zIndex(if (selected && editing) 3f else 1f)
                    .offset(
                        x = (containerWidth - width).coerceAtLeast(0.dp) * widget.x,
                        y = (containerHeight - height).coerceAtLeast(0.dp) * widget.y
                    )
                    .alpha(widget.opacity)
                    .size(width = width, height = height)
                    .clip(RoundedCornerShape(widget.radius.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.20f), Color.White.copy(alpha = 0.08f))
                        )
                    )
                    .then(
                        if (selected && editing) {
                            Modifier
                                .border(1.5.dp, palette.primary, RoundedCornerShape(widget.radius.dp))
                                .background(palette.primary.copy(alpha = 0.18f))
                        } else {
                            Modifier
                        }
                    )
                    .then(
                        if (editing) {
                            Modifier
                                .pointerInput(widget.id) {
                                    var baseX = widget.x
                                    var baseY = widget.y
                                    var areaWidth = 1f
                                    var areaHeight = 1f
                                    var draggedX = 0f
                                    var draggedY = 0f
                                    detectDragGestures(
                                        onDragStart = {
                                            // Always start from the value currently stored in the session:
                                            // a stale closure made every drag snap back to the original spot.
                                            val current = AerixSession.widgets.firstOrNull { it.id == widget.id }
                                            baseX = current?.x ?: widget.x
                                            baseY = current?.y ?: widget.y
                                            areaWidth = (containerWidth.toPx() - size.width).coerceAtLeast(1f)
                                            areaHeight = (containerHeight.toPx() - size.height).coerceAtLeast(1f)
                                            draggedX = 0f
                                            draggedY = 0f
                                            AerixSession.selectedWidgetId = widget.id
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            // Accumulate deltas; detectDragGestures reports per-event
                                            // movement, not the total distance from the grab point.
                                            draggedX += dragAmount.x
                                            draggedY += dragAmount.y
                                            val nextX = (baseX + draggedX / areaWidth).coerceIn(0f, 1f)
                                            val nextY = (baseY + draggedY / areaHeight).coerceIn(0f, 1f)
                                            AerixSession.mutateWidget(widget.id) {
                                                it.copy(x = nextX, y = nextY)
                                            }
                                        },
                                        onDragEnd = { AerixSession.persistWidgets(context) },
                                        onDragCancel = { AerixSession.persistWidgets(context) }
                                    )
                                }
                                .aerixClickable { AerixSession.selectedWidgetId = widget.id }
                        } else {
                            Modifier.aerixClickable {
                                when (widget.kind) {
                                    AerixWidgetKind.OPTION -> widget.route
                                        ?.let { route -> runCatching { AerixRoute.valueOf(route) }.getOrNull() }
                                        ?.let(onOpenRoute)

                                    AerixWidgetKind.INSTANCE -> versions.firstOrNull {
                                        it.getVersionName() == widget.versionName
                                    }?.let { version ->
                                        onSelectVersion(version)
                                    }

                                    else -> Unit
                                }
                            }
                        }
                    ),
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
                        val path = widget.filePath
                        if (path != null && File(path).isFile) {
                            AerixVideoSurface(
                                path = path,
                                modifier = Modifier.fillMaxSize(),
                                loop = widget.loop,
                                muted = true
                            )
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(text = "▶", color = palette.textMuted, fontSize = 16.sp)
                                WidgetLabel(widget.label)
                                if (editing) {
                                    Text(
                                        text = "Pick a video below",
                                        color = palette.textMuted,
                                        fontSize = 9.sp
                                    )
                                }
                            }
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
    AerixRoute.AI.name -> R.drawable.aerix_ic_ai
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
    val context = LocalContext.current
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

/** Per widget options: size, transparency, corners, video loop and media picker. */
@Composable
fun DashboardWidgetOptions(modifier: Modifier = Modifier) {
    val palette = LocalAerixPalette.current
    val context = LocalContext.current
    val widget = AerixSession.widgets.firstOrNull { it.id == AerixSession.selectedWidgetId }
        ?: return
    var scale by remember(widget.id) { mutableFloatStateOf(widget.scale) }
    var opacity by remember(widget.id) { mutableFloatStateOf(widget.opacity) }
    var radius by remember(widget.id) { mutableFloatStateOf(widget.radius) }

    val imagePicker = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val file = copyPickedMedia(context, uri, isVideo = false)
            if (file != null) {
                AerixSession.mutateWidget(widget.id, context) {
                    it.copy(filePath = file.absolutePath, label = it.label.ifBlank { file.name })
                }
            }
        }
    }

    val videoPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val file = copyPickedMedia(context, uri, isVideo = true)
            if (file != null) {
                AerixSession.mutateWidget(widget.id, context) {
                    it.copy(filePath = file.absolutePath, label = it.label.ifBlank { file.name })
                }
            }
        }
    }

    GlassPanel(modifier = modifier.height(96.dp), shape = RoundedCornerShape(24.dp), strong = true) {
        // Horizontally scrollable: on a phone the full option row is wider than the screen, which
        // used to push "Remove" and the media pickers completely off screen.
        Row(
            modifier = Modifier
                .fillMaxSize()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.width(128.dp)) {
                Text(
                    text = widget.label,
                    color = palette.text,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = widget.kind.label,
                    color = palette.textMuted,
                    fontSize = 10.sp
                )
            }
            SliderColumn("Size") {
                Slider(
                    value = scale,
                    onValueChange = {
                        scale = it
                        AerixSession.mutateWidget(widget.id) { current ->
                            current.copy(scale = it)
                        }
                    },
                    onValueChangeFinished = { AerixSession.persistWidgets(context) },
                    valueRange = 0.5f..2f
                )
            }
            SliderColumn("Opacity") {
                Slider(
                    value = opacity,
                    onValueChange = {
                        opacity = it
                        AerixSession.mutateWidget(widget.id) { current ->
                            current.copy(opacity = it)
                        }
                    },
                    onValueChangeFinished = { AerixSession.persistWidgets(context) },
                    valueRange = 0.2f..1f
                )
            }
            SliderColumn("Corners") {
                Slider(
                    value = radius,
                    onValueChange = {
                        radius = it
                        AerixSession.mutateWidget(widget.id) { current ->
                            current.copy(radius = it)
                        }
                    },
                    onValueChangeFinished = { AerixSession.persistWidgets(context) },
                    valueRange = 0f..48f
                )
            }
            if (widget.kind == AerixWidgetKind.VIDEO) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Loop", color = palette.text, fontSize = 11.sp)
                    Switch(
                        checked = widget.loop,
                        onCheckedChange = { loop ->
                            AerixSession.mutateWidget(widget.id, context) {
                                it.copy(loop = loop)
                            }
                        }
                    )
                }
                GlassCapsule(
                    text = "Video",
                    iconRes = R.drawable.aerix_ic_monitor,
                    onClick = { videoPicker.launch("video/*") }
                )
            }
            if (widget.kind == AerixWidgetKind.IMAGE) {
                GlassCapsule(
                    text = "Image",
                    iconRes = R.drawable.aerix_ic_layers,
                    onClick = { imagePicker.launch("image/*") }
                )
            }
            GlassCapsule(
                text = "Remove",
                onClick = { AerixSession.removeWidget(widget.id, context) }
            )
        }
    }
}

@Composable
private fun SliderColumn(label: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.width(96.dp)) {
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
    val context = LocalContext.current
    var tab by remember { mutableStateOf(0) }
    val slot = remember { AerixSession.freeWidgetSlot() }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        // Without this the platform gives the dialog a ~300dp window on a phone, which squeezed the
        // header row until "Launcher" and "Widgets" wrapped one letter per line.
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        GlassPanel(
            modifier = Modifier.fillMaxWidth(0.94f).height(336.dp),
            shape = RoundedCornerShape(28.dp),
            strong = true
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Add to dashboard",
                        color = palette.text,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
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
                                            route = option.first.name,
                                            x = slot.first,
                                            y = slot.second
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
                                            versions.firstOrNull()?.let { version ->
                                                AerixSession.addWidget(
                                                    AerixWidget(
                                                        id = newWidgetId(),
                                                        kind = AerixWidgetKind.INSTANCE,
                                                        label = version.getVersionName(),
                                                        versionName = version.getVersionName(),
                                                        x = slot.first,
                                                        y = slot.second
                                                    ),
                                                    context
                                                )
                                            }
                                        }
                                        else -> {
                                            AerixSession.addWidget(
                                                AerixWidget(
                                                    id = newWidgetId(),
                                                    kind = kind,
                                                    label = kind.label,
                                                    x = slot.first,
                                                    y = slot.second
                                                ),
                                                context
                                            )
                                        }
                                    }
                                    onDismiss()
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = when (tab) {
                        0 -> "Any launcher screen can live on your dashboard."
                        else -> "Image and video widgets pick their media below, then drag them anywhere."
                    },
                    color = palette.textMuted,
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
        Text(
            text = label,
            color = palette.text,
            fontSize = 11.sp,
            maxLines = 1,
            softWrap = false
        )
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
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

fun launcherOptions(): List<Pair<AerixRoute, String>> = listOf(
    AerixRoute.AI to "Aerix AI",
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
