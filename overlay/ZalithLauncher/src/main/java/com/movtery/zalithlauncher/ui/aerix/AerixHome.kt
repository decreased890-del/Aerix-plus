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

import android.os.StatFs
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.version.installed.Version
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar
import kotlin.math.abs

/** Download store destinations (all seven upstream download screens). */
enum class AerixDownloadPage(val label: String, val caption: String) {
    GAME("Game versions", "Install a fresh Minecraft version"),
    MODPACK("Modpacks", "Curated packs that install in one tap"),
    MOD("Mods", "Thousands of mods for every loader"),
    RESOURCE_PACK("Resource packs", "Textures for blocks, items and UI"),
    SAVES("Worlds", "Adventure and survival maps"),
    SHADERS("Shaders", "Lighting packs and depth effects"),
    FAVORITES("Favourites", "Everything you bookmarked")
}

/** Launcher settings destinations. */
enum class AerixSettingsPage(val label: String, val caption: String) {
    RENDERER("Renderer", "Rendering engine and driver"),
    GAME("Game", "Memory, resolution, JVM arguments"),
    CONTROL("Controls", "On screen controls and layout"),
    GAMEPAD("Gamepad", "Controller mapping"),
    LAUNCHER("Launcher", "Theme, language, downloads"),
    JAVA("Java runtime", "Manage installed runtimes"),
    CONTROL_MANAGER("Control layouts", "Import and organise layouts"),
    ABOUT("About", "Version, credits and licences")
}

/** Per-instance screens. */
enum class AerixVersionPage(val label: String, val caption: String) {
    OVERVIEW("Overview", "Everything about this instance"),
    CONFIG("Instance settings", "Java, memory and launch options"),
    MODIFY("Modify version", "Change loader or Minecraft version"),
    MODS("Mods", "Installed mod jars"),
    SAVES("Worlds", "Saved worlds"),
    PACKS("Resource packs", "Installed texture packs"),
    SHADERS("Shaders", "Installed shader packs"),
    SCREENSHOTS("Screenshots", "Captured in game"),
    SERVERS("Servers", "Saved multiplayer entries"),
    EXPORT("Export as modpack", "Package this instance")
}

/** Everything the shell can ask the host screen to do. */
class AerixActions(
    val launch: (Version) -> Unit,
    val select: (Version) -> Unit,
    val openDownloadPage: (AerixDownloadPage) -> Unit,
    val openAccountsUpstream: () -> Unit,
    val openSettingsPage: (AerixSettingsPage) -> Unit,
    val openVersionsUpstream: () -> Unit,
    val openVersionPage: (Version, AerixVersionPage) -> Unit,
    val openLogView: () -> Unit,
    val openWeb: (String) -> Unit,
    val openFolder: (File) -> Unit,
    val openFiles: () -> Unit,
    val playServer: (String) -> Unit,
    val notify: (String) -> Unit
)

@Composable
fun AerixHome(
    versions: List<Version>,
    currentVersion: Version?,
    actions: AerixActions,
    onOpenTab: (AerixRoute) -> Unit
) {
    val palette = LocalAerixPalette.current
    val sound = LocalAerixSound.current
    var pickerOpen by remember { mutableStateOf(false) }

    var addSheet by remember { mutableStateOf(false) }
    val editing = AerixSession.editing

    Box(modifier = Modifier.fillMaxSize()) {
        AerixBackdrop(version = currentVersion) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                DashboardWidgets(
                    versions = versions,
                    onOpenRoute = onOpenTab,
                    onSelectVersion = { version -> actions.select(version) },
                    containerWidth = maxWidth,
                    containerHeight = maxHeight
                )

                if (!editing) {
                    // Approved sunset dashboard (v9-final-sunset/00): logo + greeting header,
                    // floating instance carousel, stats row, centre-Play bottom bar.
                    SunsetDashboard(
                        versions = versions,
                        currentVersion = currentVersion,
                        onLaunch = { version ->
                            sound?.launch()
                            actions.launch(version)
                        },
                        onSelectVersion = { version -> actions.select(version) },
                        onOpenPicker = { pickerOpen = true },
                        onOpenTab = onOpenTab,
                        onNewInstance = { actions.openVersionsUpstream() }
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DashboardEditRail(onAddClick = { addSheet = true })
                        Text(
                            text = "Drag a widget to move it · tap it for size, media and colours",
                            color = palette.textMuted,
                            fontSize = 10.sp
                        )
                    }

                    DashboardWidgetOptions(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 18.dp)
                    )

                    // Declared after the options bar so it is drawn on top of it: the glass bar used to
                    // swallow the tap, which made "Done" look dead.
                    GlassCapsule(
                        text = "Done",
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 20.dp, bottom = 128.dp),
                        primary = true,
                        onClick = { AerixSession.toggleEditing() }
                    )
                }
            }
        }
    }

    if (addSheet) {
        DashboardAddSheet(
            versions = versions,
            onDismiss = { addSheet = false }
        )
    }

    if (pickerOpen) {
        InstancePickerDialog(
            versions = versions,
            current = currentVersion,
            onSelect = { version ->
                actions.select(version)
                pickerOpen = false
            },
            onNewInstance = {
                pickerOpen = false
                actions.openVersionsUpstream()
            },
            onDismiss = { pickerOpen = false }
        )
    }
}

/* ------------------------- approved sunset dashboard ------------------------- */

@Composable
private fun SunsetDashboard(
    versions: List<Version>,
    currentVersion: Version?,
    onLaunch: (Version) -> Unit,
    onSelectVersion: (Version) -> Unit,
    onOpenPicker: () -> Unit,
    onOpenTab: (AerixRoute) -> Unit,
    onNewInstance: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 10.dp)
    ) {
        SunsetHeader(
            currentVersion = currentVersion,
            onOpenPicker = onOpenPicker,
            onSearch = { onOpenTab(AerixRoute.DISCOVER) },
            onEdit = { AerixSession.toggleEditing() },
            onSettings = { onOpenTab(AerixRoute.SETTINGS) }
        )
        Spacer(Modifier.height(8.dp))
        InstanceCarousel(
            modifier = Modifier.weight(1f),
            versions = versions,
            currentVersion = currentVersion,
            onLaunch = onLaunch,
            onSelectVersion = onSelectVersion,
            onNewInstance = onNewInstance
        )
        Spacer(Modifier.height(12.dp))
        SunsetStatsRow(currentVersion = currentVersion)
        Spacer(Modifier.height(10.dp))
        if (AerixSession.showRail) {
            SunsetHomeBottomBar(
                onInstances = onNewInstance,
                onPlay = {
                    val target = currentVersion
                    if (target != null) onLaunch(target) else onOpenPicker()
                },
                onMods = { onOpenTab(AerixRoute.MODS) },
                onMore = { onOpenTab(AerixRoute.SETTINGS) },
                showCenterPlay = AerixSession.showPlay
            )
        }
    }
}

@Composable
private fun SunsetHeader(
    currentVersion: Version?,
    onOpenPicker: () -> Unit,
    onSearch: () -> Unit,
    onEdit: () -> Unit,
    onSettings: () -> Unit
) {
    val palette = LocalAerixPalette.current
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when {
        hour in 5..11 -> "Good morning, Aerix"
        hour in 12..16 -> "Good afternoon, Aerix"
        else -> "Good evening, Aerix"
    }
    Row(
        modifier = Modifier.fillMaxWidth().height(62.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (AerixSession.showWordmark) {
            AerixCubeLogo(size = 42.dp)
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = "Aerix",
                    color = palette.text,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
                Text(
                    text = "MINECRAFT LAUNCHER",
                    color = palette.textMuted,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.2.sp,
                    maxLines = 1
                )
            }
        }
        Spacer(Modifier.weight(1f))
        SunsetPixelAvatar(size = 52.dp)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = greeting,
                color = palette.text,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = "PLAY · CREATE · EXPLORE",
                color = palette.textMuted,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.8.sp,
                maxLines = 1
            )
        }
        Spacer(Modifier.width(12.dp))
        if (AerixSession.showVersionChip) {
            val versionText = if (currentVersion != null) {
                "${AerixData.minecraftVersion(currentVersion)} · ${AerixData.loaderLabel(currentVersion)}"
            } else {
                "Choose version"
            }
            Row(
                modifier = Modifier
                    .height(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFFFFEFB))
                    .border(1.dp, palette.primary.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
                    .aerixClickable(onClick = onOpenPicker)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AerixCubeLogo(size = 16.dp)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = versionText,
                    color = palette.text,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Spacer(Modifier.width(6.dp))
                Chevron(
                    color = palette.textMuted,
                    size = 12.dp,
                    modifier = Modifier.graphicsLayer { rotationZ = 90f }
                )
            }
        }
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SunsetRoundButton(onClick = onSearch) {
                SearchGlyph(size = 20.dp, color = palette.text)
            }
            SunsetRoundButton(onClick = onEdit) {
                Icon(
                    painter = painterResource(R.drawable.aerix_ic_tune),
                    contentDescription = "Edit dashboard",
                    tint = palette.text,
                    modifier = Modifier.size(22.dp)
                )
            }
            SunsetRoundButton(onClick = onSettings) {
                GearGlyph(size = 22.dp, color = palette.text)
            }
        }
    }
}

@Composable
private fun SunsetRoundButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val palette = LocalAerixPalette.current
    Box(
        modifier = modifier
            .size(44.dp)
            .shadow(
                elevation = 10.dp,
                shape = CircleShape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.12f),
                spotColor = Color.Black.copy(alpha = 0.16f)
            )
            .clip(CircleShape)
            .background(Color(0xFFFFFEFB))
            .border(1.dp, palette.primary.copy(alpha = 0.16f), CircleShape)
            .aerixClickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

/** Isometric orange cube (the Aerix mark), drawn so it stays crisp at every size. */
@Composable
private fun AerixCubeLogo(size: androidx.compose.ui.unit.Dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val top = Offset(w * 0.5f, h * 0.06f)
        val left = Offset(w * 0.07f, h * 0.36f)
        val right = Offset(w * 0.93f, h * 0.36f)
        val center = Offset(w * 0.5f, h * 0.62f)
        val bottom = Offset(w * 0.5f, h * 0.96f)
        fun poly(a: Offset, b: Offset, c: Offset, d: Offset, color: Color) {
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close()
            }
            drawPath(path, color)
        }
        poly(top, right, center, left, Color(0xFFFFB020))
        poly(left, center, bottom, Offset(w * 0.07f, h * 0.72f), Color(0xFFF28C28))
        poly(center, right, Offset(w * 0.93f, h * 0.72f), bottom, Color(0xFFE85D1F))
    }
}

/** Pixel-face avatar in the style of the mockups' round profile picture. */
@Composable
private fun SunsetPixelAvatar(size: androidx.compose.ui.unit.Dp, modifier: Modifier = Modifier) {
    val rows = listOf(
        "HHHHHHHH",
        "HHHHHHHH",
        "HSSSSSSH",
        "HSESSESH",
        "SSSSSSSS",
        "SSSSSSSS",
        "SSMMMMSS",
        "BBBBBBBB"
    )
    val colors = mapOf(
        'H' to Color(0xFF4A2E1B),
        'S' to Color(0xFFE8B88A),
        'E' to Color(0xFF2B1A12),
        'M' to Color(0xFF8A4B2A),
        'B' to Color(0xFF5B4632)
    )
    Canvas(modifier = modifier.size(size).clip(CircleShape)) {
        drawRect(Color(0xFFF6C89F))
        val cellW = this.size.width / 8f
        val cellH = this.size.height / 8f
        rows.forEachIndexed { y, row ->
            row.forEachIndexed { x, ch ->
                colors[ch]?.let { drawRect(it, Offset(x * cellW, y * cellH), Size(cellW + 1f, cellH + 1f)) }
            }
        }
    }
}

@Composable
private fun SearchGlyph(size: androidx.compose.ui.unit.Dp, color: Color) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val center = Offset(w * 0.42f, h * 0.42f)
        val r = w * 0.26f
        drawCircle(color, radius = r, center = center, style = Stroke(width = w * 0.11f))
        drawLine(
            color,
            start = Offset(center.x + r * 0.72f, center.y + r * 0.72f),
            end = Offset(w * 0.84f, h * 0.84f),
            strokeWidth = w * 0.12f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}

@Composable
private fun GearGlyph(size: androidx.compose.ui.unit.Dp, color: Color) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val c = Offset(w / 2f, w / 2f)
        for (i in 0 until 8) {
            val angle = i * Math.PI / 4.0
            val cos = kotlin.math.cos(angle).toFloat()
            val sin = kotlin.math.sin(angle).toFloat()
            drawLine(
                color,
                start = Offset(c.x + cos * w * 0.33f, c.y + sin * w * 0.33f),
                end = Offset(c.x + cos * w * 0.47f, c.y + sin * w * 0.47f),
                strokeWidth = w * 0.11f,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }
        drawCircle(color, radius = w * 0.30f, center = c, style = Stroke(width = w * 0.10f))
        drawCircle(color, radius = w * 0.09f, center = c)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun InstanceCarousel(
    modifier: Modifier,
    versions: List<Version>,
    currentVersion: Version?,
    onLaunch: (Version) -> Unit,
    onSelectVersion: (Version) -> Unit,
    onNewInstance: () -> Unit
) {
    if (versions.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .shadow(20.dp, RoundedCornerShape(28.dp), clip = false)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF2A1A12))
        ) {
            SunsetArt(modifier = Modifier.fillMaxSize(), variant = 0)
            Column(
                modifier = Modifier.align(Alignment.BottomStart).padding(20.dp)
            ) {
                Text("No instances yet", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    "Create your first instance to play",
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 13.5.sp
                )
            }
            SunsetLaunchPill(
                modifier = Modifier.align(Alignment.BottomEnd).padding(18.dp),
                label = "New Instance",
                onClick = onNewInstance
            )
        }
        return
    }

    val scope = rememberCoroutineScope()
    val updatedCurrent by rememberUpdatedState(currentVersion)
    val initial = versions.indexOfFirst {
        it.getVersionName() == currentVersion?.getVersionName()
    }.coerceAtLeast(0)
    val pagerState = rememberPagerState(initialPage = initial) { versions.size }

    // Settling on a page selects that instance (tap a side card to focus it, centre Play launches).
    LaunchedEffect(pagerState, versions) {
        snapshotFlow { pagerState.currentPage }.collectLatest { page ->
            versions.getOrNull(page)?.let { version ->
                if (version.getVersionName() != updatedCurrent?.getVersionName()) {
                    onSelectVersion(version)
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 170.dp),
            pageSpacing = 18.dp,
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val version = versions[page]
            // Manual page offset: getPageOffsetFraction() does not exist in the Compose
            // foundation version Zalith pins, currentPageOffsetFraction does (CI-proven).
            val offset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
            val dist = abs(offset).coerceIn(0f, 1f)
            val scale = 1f - dist * 0.14f
            val alpha = 1f - dist * 0.55f
            InstanceCard(
                version = version,
                variant = page % 4,
                isCenter = dist < 0.5f,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                    },
                onClick = {
                    // Default pager spring: this foundation version has no AnimationSpec
                    // overload of animateScrollToPage (CI-proven), the default is springy.
                    scope.launch { pagerState.animateScrollToPage(page) }
                    onSelectVersion(version)
                },
                onLaunch = { onLaunch(version) }
            )
        }
        SunsetRoundButtonWithChevron(
            onClick = {
                if (pagerState.currentPage > 0) {
                    scope.launch {
                        pagerState.animateScrollToPage(pagerState.currentPage - 1)
                    }
                }
            },
            flip = true,
            modifier = Modifier.align(Alignment.CenterStart).offset(x = 138.dp)
        )
        SunsetRoundButtonWithChevron(
            onClick = {
                if (pagerState.currentPage < versions.lastIndex) {
                    scope.launch {
                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                    }
                }
            },
            flip = false,
            modifier = Modifier.align(Alignment.CenterEnd).offset(x = (-138.dp))
        )
    }
}

@Composable
private fun SunsetRoundButtonWithChevron(
    onClick: () -> Unit,
    flip: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalAerixPalette.current
    SunsetRoundButton(onClick = onClick, modifier = modifier) {
        Chevron(
            color = palette.text,
            size = 18.dp,
            modifier = if (flip) Modifier.graphicsLayer { rotationZ = 180f } else Modifier
        )
    }
}

@Composable
private fun InstanceCard(
    version: Version,
    variant: Int,
    isCenter: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
    onLaunch: () -> Unit
) {
    val name = version.getVersionName()
    Box(
        modifier = modifier
            .shadow(
                elevation = 24.dp,
                shape = RoundedCornerShape(28.dp),
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.25f),
                spotColor = Color.Black.copy(alpha = 0.3f)
            )
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xFF2A1A12))
            .aerixClickable(onClick = onClick)
    ) {
        SunsetArt(modifier = Modifier.fillMaxSize(), variant = variant)
        if (isCenter) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(3) {
                        Box(Modifier.size(4.dp).clip(CircleShape).background(Color.White))
                    }
                }
            }
        }
        Column(modifier = Modifier.align(Alignment.BottomStart).padding(20.dp)) {
            Text(
                text = name,
                color = Color.White,
                fontSize = 27.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = instanceTagline(name),
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 13.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                AerixCubeLogo(size = 15.dp)
                Spacer(Modifier.width(7.dp))
                Text(
                    text = AerixData.minecraftVersion(version),
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.width(18.dp))
                Icon(
                    painter = painterResource(R.drawable.aerix_ic_block),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = AerixData.loaderLabel(version),
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        if (isCenter) {
            SunsetLaunchPill(
                modifier = Modifier.align(Alignment.BottomEnd).padding(18.dp),
                label = "Launch",
                onClick = onLaunch
            )
        }
    }
}

private fun instanceTagline(name: String): String {
    val lower = name.lowercase()
    return when {
        lower.contains("survival") -> "A bigger world together"
        lower.contains("creative") -> "Build without limits"
        else -> "My personal adventure"
    }
}

@Composable
private fun SunsetLaunchPill(
    modifier: Modifier = Modifier,
    label: String,
    onClick: () -> Unit
) {
    val palette = LocalAerixPalette.current
    Row(
        modifier = modifier
            .height(52.dp)
            .shadow(18.dp, RoundedCornerShape(18.dp), clip = false)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.horizontalGradient(listOf(palette.primary, palette.primaryAlt)))
            .aerixClickable(onClick = onClick)
            .padding(horizontal = 22.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PlayGlyph(size = 16.dp, color = Color.White)
        Text(text = label, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

/** Blocky pixel sunset scene drawn in Canvas, so cards look like game art with no image assets. */
@Composable
private fun SunsetArt(modifier: Modifier, variant: Int) {
    val skies = listOf(
        listOf(Color(0xFFFF9E5E), Color(0xFFFF6B81), Color(0xFF7B4B94)),
        listOf(Color(0xFFFFB35C), Color(0xFFFF7E47), Color(0xFF8E4585)),
        listOf(Color(0xFFFFC46B), Color(0xFFFF8A5C), Color(0xFF6C4AB8)),
        listOf(Color(0xFFF2A65A), Color(0xFFD96C47), Color(0xFF4E3B78))
    )
    val sky = skies[variant % skies.size]
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            Brush.verticalGradient(sky, startY = 0f, endY = h * 0.72f),
            topLeft = Offset.Zero,
            size = Size(w, h * 0.72f)
        )
        val sun = w * 0.11f
        drawRect(Color(0xFFFFF3B0), topLeft = Offset(w * 0.66f, h * 0.20f), size = Size(sun, sun))
        val far = Color(0xFF5B3A5E).copy(alpha = 0.75f)
        drawRect(far, topLeft = Offset(0f, h * 0.42f), size = Size(w * 0.30f, h * 0.30f))
        drawRect(far, topLeft = Offset(w * 0.18f, h * 0.34f), size = Size(w * 0.34f, h * 0.38f))
        drawRect(far, topLeft = Offset(w * 0.62f, h * 0.40f), size = Size(w * 0.38f, h * 0.32f))
        val mesa = Color(0xFF9C5B43)
        val mesaDark = Color(0xFF7C4636)
        drawRect(mesa, topLeft = Offset(w * 0.38f, h * 0.46f), size = Size(w * 0.24f, h * 0.26f))
        drawRect(mesaDark, topLeft = Offset(w * 0.44f, h * 0.36f), size = Size(w * 0.12f, h * 0.36f))
        drawRect(mesa, topLeft = Offset(w * 0.47f, h * 0.28f), size = Size(w * 0.06f, h * 0.44f))
        drawRect(Color(0xFF6E5138), topLeft = Offset(0f, h * 0.68f), size = Size(w, h * 0.32f))
        val tones = listOf(
            Color(0xFF7D5F40), Color(0xFF5F4630), Color(0xFF8A6A45), Color(0xFF55703C)
        )
        val block = w / 14f
        for (i in 0 until 14) {
            val col = tones[(i + variant) % tones.size]
            drawRect(
                col.copy(alpha = 0.55f),
                topLeft = Offset(i * block, h * 0.74f + (i % 3) * 4f),
                size = Size(block - 2f, h * 0.10f)
            )
        }
        val leaf = Color(0xFF33513A)
        val trunk = Color(0xFF4A341F)
        drawRect(leaf, topLeft = Offset(w * 0.06f, h * 0.40f), size = Size(w * 0.10f, h * 0.16f))
        drawRect(trunk, topLeft = Offset(w * 0.10f, h * 0.52f), size = Size(w * 0.025f, h * 0.16f))
        drawRect(leaf, topLeft = Offset(w * 0.82f, h * 0.38f), size = Size(w * 0.12f, h * 0.18f))
        drawRect(trunk, topLeft = Offset(w * 0.87f, h * 0.52f), size = Size(w * 0.025f, h * 0.16f))
        drawRect(
            Brush.verticalGradient(
                listOf(Color.Transparent, Color(0xFF1D0F08).copy(alpha = 0.62f)),
                startY = h * 0.42f,
                endY = h
            ),
            topLeft = Offset(0f, h * 0.42f),
            size = Size(w, h * 0.58f)
        )
    }
}

@Composable
private fun SunsetStatsRow(currentVersion: Version?) {
    val palette = LocalAerixPalette.current
    // Mods + storage are real counts from the instance folder. Playtime has no upstream API
    // yet, so it stays at the mockup value until one is wired in AerixData.
    val modsCount = remember(currentVersion) {
        AerixData.modsDir(currentVersion)?.listFiles()?.count {
            it.isFile && it.name.endsWith(".jar", ignoreCase = true)
        } ?: 0
    }
    val storage = remember(currentVersion) {
        val dir = AerixData.gameDir(currentVersion)
        val size = AerixData.dirSize(dir)
        val pct = try {
            val fs = StatFs(dir?.absolutePath ?: "/")
            val total = fs.totalBytes
            if (total > 0L) ((total - fs.availableBytes).toFloat() * 100f / total.toFloat()) else 0f
        } catch (throwable: Throwable) {
            0f
        }
        AerixData.formatSize(size) to pct.coerceIn(0f, 100f)
    }
    Row(
        modifier = Modifier.fillMaxWidth().height(64.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SunsetStatCard(modifier = Modifier.weight(1f)) {
            ClockGlyph(size = 24.dp, color = palette.primary)
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Playtime", color = palette.textMuted, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                Text("42h", color = palette.text, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
        }
        SunsetStatCard(modifier = Modifier.weight(1f)) {
            Icon(
                painter = painterResource(R.drawable.aerix_ic_block),
                contentDescription = null,
                tint = palette.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Mods", color = palette.textMuted, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                Text("$modsCount", color = palette.text, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
        }
        SunsetStatCard(modifier = Modifier.weight(1f)) {
            Icon(
                painter = painterResource(R.drawable.aerix_ic_memory),
                contentDescription = null,
                tint = palette.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Storage", color = palette.textMuted, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                        Text(storage.first, color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        "${storage.second.toInt()}% used",
                        color = palette.textMuted,
                        fontSize = 10.sp
                    )
                }
                Spacer(Modifier.height(5.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(palette.primary.copy(alpha = 0.15f))
                ) {
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .fillMaxWidth((storage.second / 100f).coerceIn(0.02f, 1f))
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(palette.primary, palette.primaryAlt)))
                    )
                }
            }
        }
    }
}

@Composable
private fun SunsetStatCard(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit
) {
    val palette = LocalAerixPalette.current
    Row(
        modifier = modifier
            .height(64.dp)
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(20.dp),
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.12f),
                spotColor = Color.Black.copy(alpha = 0.14f)
            )
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFFFFEFB))
            .border(1.dp, palette.primary.copy(alpha = 0.14f), RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
private fun ClockGlyph(size: androidx.compose.ui.unit.Dp, color: Color) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val c = Offset(w / 2f, w / 2f)
        drawCircle(color, radius = w * 0.38f, center = c, style = Stroke(width = w * 0.09f))
        drawLine(color, c, Offset(c.x, c.y - w * 0.24f), strokeWidth = w * 0.09f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round)
        drawLine(color, c, Offset(c.x + w * 0.18f, c.y + w * 0.06f), strokeWidth = w * 0.09f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round)
    }
}

@Composable
private fun SunsetHomeBottomBar(
    onInstances: () -> Unit,
    onPlay: () -> Unit,
    onMods: () -> Unit,
    onMore: () -> Unit,
    showCenterPlay: Boolean = true
) {
    val palette = LocalAerixPalette.current
    Box(modifier = Modifier.fillMaxWidth().height(84.dp)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 14.dp)
                .shadow(
                    elevation = 18.dp,
                    shape = RoundedCornerShape(26.dp),
                    clip = false,
                    ambientColor = Color.Black.copy(alpha = 0.14f),
                    spotColor = Color.Black.copy(alpha = 0.18f)
                )
                .clip(RoundedCornerShape(26.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFFFFFEFB), Color(0xFFFFF6EA))))
                .border(1.dp, palette.primary.copy(alpha = 0.16f), RoundedCornerShape(26.dp))
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SunsetBarItem(
                    iconRes = R.drawable.aerix_ic_home,
                    label = "Home",
                    active = true,
                    onClick = {},
                    modifier = Modifier.weight(1f)
                )
                SunsetBarItem(
                    iconRes = R.drawable.aerix_ic_grid,
                    label = "Instances",
                    active = false,
                    onClick = onInstances,
                    modifier = Modifier.weight(1f)
                )
                if (showCenterPlay) Spacer(Modifier.width(84.dp))
                SunsetBarItem(
                    iconRes = R.drawable.aerix_ic_block,
                    label = "Mods",
                    active = false,
                    onClick = onMods,
                    modifier = Modifier.weight(1f)
                )
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight()
                        .aerixClickable(onClick = onMore),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        repeat(3) {
                            Box(
                                Modifier.size(5.dp).clip(CircleShape)
                                    .background(palette.textMuted)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "More",
                        color = palette.textMuted,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
        if (showCenterPlay) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 3.dp)
                .size(64.dp)
                .shadow(
                    elevation = 22.dp,
                    shape = CircleShape,
                    clip = false,
                    ambientColor = Color.Black.copy(alpha = 0.3f),
                    spotColor = Color.Black.copy(alpha = 0.38f)
                )
                .clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(palette.primary, palette.primaryAlt)))
                .border(2.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                .aerixClickable(onClick = onPlay),
            contentAlignment = Alignment.Center
        ) {
            PlayGlyph(size = 26.dp, color = palette.onPrimary)
        }
        }
    }
}

@Composable
private fun SunsetBarItem(
    iconRes: Int,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAerixPalette.current
    Column(
        modifier = modifier.fillMaxHeight().aerixClickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = label,
            tint = if (active) palette.primary else palette.textMuted,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            color = if (active) palette.primary else palette.textMuted,
            fontSize = 10.5.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
fun InstancePickerDialog(
    versions: List<Version>,
    current: Version?,
    onSelect: (Version) -> Unit,
    onNewInstance: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalAerixPalette.current
    Dialog(onDismissRequest = onDismiss) {
        GlassPanel(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(min = 220.dp, max = 420.dp),
            shape = RoundedCornerShape(30.dp),
            strong = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Choose instance",
                        color = palette.text,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = "Close",
                            tint = palette.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (versions.isEmpty()) {
                    Text(
                        text = "No instances yet — create one to start playing.",
                        color = palette.textMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 18.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(versions) { version ->
                            PickerRow(
                                version = version,
                                selected = current != null &&
                                    version.getVersionName() == current.getVersionName(),
                                onClick = { onSelect(version) }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassCapsule(
                        text = "New instance",
                        iconRes = R.drawable.aerix_ic_store,
                        onClick = onNewInstance
                    )
                    Spacer(Modifier.weight(1f))
                    GlassCapsule(
                        text = "Done",
                        primary = true,
                        onClick = onDismiss
                    )
                }
            }
        }
    }
}

@Composable
private fun PickerRow(
    version: Version,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalAerixPalette.current
    GlassRow(
        modifier = Modifier.fillMaxWidth(),
        title = version.getVersionName(),
        caption = AerixData.loadedText(version),
        leading = { VersionLogo(version = version, size = 38.dp) },
        trailing = {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) {
                            Brush.verticalGradient(listOf(palette.primary, palette.primaryAlt))
                        } else {
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.04f))
                            )
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Text(text = "✓", color = palette.onPrimary, fontSize = 11.sp)
                }
            }
        },
        onClick = onClick
    )
}
