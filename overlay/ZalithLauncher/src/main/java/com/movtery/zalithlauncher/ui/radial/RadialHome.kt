/*
 * Zalith Launcher 2 — Aerix Launcher plus (radial light shell)
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.ui.radial

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.version.installed.Version
import kotlinx.coroutines.delay

/**
 * The radial home screen: five instance bubbles arranged on an arc above one
 * oversized emerald play disc. Every element enters with a staggered spring and
 * the selected bubble carries an animated amber ring.
 */
private data class BubbleSlot(val x: Float, val y: Float, val size: Float)

private val bubbleSlots = listOf(
    BubbleSlot(178f, 246f, 92f),
    BubbleSlot(302f, 206f, 100f),
    BubbleSlot(455f, 168f, 132f),
    BubbleSlot(608f, 206f, 100f),
    BubbleSlot(732f, 246f, 92f)
)

@Composable
fun RadialHome(
    versions: List<Version>,
    currentVersion: Version?,
    actions: RadialActions,
    moreVisible: Boolean,
    onMore: () -> Unit
) {
    val sc = LocalRadialScale.current
    val sound = LocalRadialSound.current

    val ordered = remember(versions) { versions.take(5) }
    val currentName = currentVersion?.getVersionName()
    val selectedIndex = remember(ordered, currentName) {
        val index = ordered.indexOfFirst { it.getVersionName() == currentName }
        if (index >= 0) index else 0
    }
    val slotStart = ((bubbleSlots.size - ordered.size) / 2).coerceAtLeast(0)

    // play disc breathing halo
    val pulse = rememberInfiniteTransition(label = "home-pulse")
    val halo by pulse.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "home-halo"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = sc.d(28), end = sc.d(28), top = sc.d(14)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(sc.d(10))
        ) {
            RadialIconCircle(
                iconRes = R.drawable.ic_dashboard_outlined,
                size = sc.d(36),
                tint = RadialPalette.TextPrimary,
                onClick = actions.openVersions
            )
            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = "Play Minecraft",
                    color = RadialPalette.TextPrimary,
                    fontSize = sc.d(24).value.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.6).sp,
                    maxLines = 1
                )
                RadialLabel(text = "PLAY · EXPLORE · CREATE")
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(sc.d(10))
            ) {
                RadialWordmark()
                RadialMoreButton(
                    visible = moreVisible,
                    onVisibleChange = { onMore() }
                )
            }
        }

        /* ---- instance arc ---- */
        if (ordered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = sc.d(60)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(sc.d(14))
                ) {
                    RadialCircle(
                        size = sc.d(126),
                        container = RadialPalette.Panel,
                        border = RadialPalette.PanelBorder,
                        onClick = actions.openVersions
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_add),
                            contentDescription = null,
                            tint = RadialPalette.Emerald,
                            modifier = Modifier.size(sc.d(46))
                        )
                    }
                    Text(
                        text = "No instance installed yet",
                        color = RadialPalette.TextPrimary,
                        fontSize = sc.d(12).value.sp,
                        fontWeight = FontWeight.Medium
                    )
                    RadialPrimaryPill(
                        text = "Add an instance",
                        iconRes = R.drawable.ic_add,
                        onClick = actions.openVersions
                    )
                }
            }
            RadialDock(
                selected = RadialRoute.HOME,
                onSelect = actions.navigate,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = sc.d(8))
            )
            return@Box
        }

        ordered.forEachIndexed { index, version ->
            val slot = bubbleSlots[slotStart + index]
            val selected = index == selectedIndex
            val appear = remember(version) { Animatable(0f) }
            LaunchedEffect(version) {
                delay(70L * index)
                appear.animateTo(1f, animationSpec = spring(dampingRatio = 0.7f, stiffness = 260f))
            }
            val ringColor by animateColorAsState(
                targetValue = if (selected) RadialPalette.Amber else Color.Transparent,
                animationSpec = tween(260),
                label = "bubble-ring"
            )
            val lift by animateFloatAsState(
                targetValue = if (selected) 1.06f else 1f,
                animationSpec = spring(dampingRatio = 0.6f, stiffness = 320f),
                label = "bubble-lift"
            )

            Column(
                modifier = Modifier
                    .offset(
                        x = sc.d(slot.x - slot.size / 2f),
                        y = sc.d(slot.y - slot.size / 2f)
                    )
                    .width(sc.d(slot.size + 46f))
                    .graphicsLayer {
                        alpha = appear.value
                        translationY = (1f - appear.value) * 26f
                        scaleX = appear.value * lift
                        scaleY = appear.value * lift
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                RadialCircle(
                    size = sc.d(slot.size),
                    container = RadialPalette.Panel,
                    border = null,
                    ring = if (selected) ringColor else null,
                    ringWidth = sc.d(3),
                    onClick = {
                        if (selected) {
                            actions.navigate(RadialRoute.INSTANCE)
                        } else {
                            actions.select(version)
                        }
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .size(sc.d(slot.size - 8f))
                            .clip(CircleShape)
                    ) {
                        InstanceArt(
                            version = version,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = sc.d(4), bottom = sc.d(4))
                                .size(sc.d(20))
                                .clip(CircleShape)
                                .background(RadialPalette.Emerald)
                                .border(sc.d(2), RadialPalette.Panel, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_play_arrow_filled),
                                contentDescription = null,
                                tint = RadialPalette.OnEmerald,
                                modifier = Modifier.size(sc.d(11))
                            )
                        }
                    }
                }
                Text(
                    modifier = Modifier
                        .padding(top = sc.d(6))
                        .width(sc.d(slot.size + 40f)),
                    text = version.getVersionName(),
                    color = if (selected) RadialPalette.TextPrimary else RadialPalette.TextSecondary,
                    fontSize = sc.d(10.5).value.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    modifier = Modifier.width(sc.d(slot.size + 40f)),
                    text = RadialData.loadedText(version),
                    color = RadialPalette.TextTertiary,
                    fontSize = sc.d(8).value.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        /* ---- selected instance card ---- */
        val active = ordered.getOrNull(selectedIndex)
        Box(
            modifier = Modifier
                .offset(x = sc.d(455f - 122f), y = sc.d(252f))
                .width(sc.d(244))
        ) {
            AnimatedContent(
                targetState = active?.getVersionName() ?: "",
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(140)) },
                label = "home-label"
            ) { name ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .shadow(
                                elevation = 12.dp,
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(sc.d(20)),
                                clip = false,
                                ambientColor = RadialPalette.Shadow,
                                spotColor = RadialPalette.Shadow
                            )
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(sc.d(20)))
                            .background(RadialPalette.Panel)
                            .border(
                                1.dp,
                                RadialPalette.PanelBorder,
                                androidx.compose.foundation.shape.RoundedCornerShape(sc.d(20))
                            )
                            .padding(horizontal = sc.d(16), vertical = sc.d(8)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = name,
                                color = RadialPalette.TextPrimary,
                                fontSize = sc.d(13).value.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = RadialData.loadedText(active),
                                color = RadialPalette.TextSecondary,
                                fontSize = sc.d(8.5).value.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        /* ---- the big play disc ---- */
        Box(
            modifier = Modifier
                .offset(x = sc.d(455f - 64f), y = sc.d(300f))
                .size(sc.d(128))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val scale = 1f + halo * 0.16f
                        scaleX = scale
                        scaleY = scale
                        alpha = 0.22f * (1f - halo)
                    }
                    .clip(CircleShape)
                    .background(RadialPalette.Emerald)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(sc.d(6))
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(RadialPalette.Emerald, RadialPalette.EmeraldDeep)
                        )
                    )
            )
            RadialCircle(
                size = sc.d(116),
                modifier = Modifier.align(Alignment.Center),
                container = Color.Transparent,
                border = null,
                onClick = {
                    sound?.launch()
                    actions.launch(active ?: currentVersion)
                }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_play_arrow_filled),
                    contentDescription = "Play",
                    tint = RadialPalette.OnEmerald,
                    modifier = Modifier.size(sc.d(48))
                )
            }
        }

        Column(
            modifier = Modifier
                .offset(x = sc.d(455f - 90f), y = sc.d(432f))
                .width(sc.d(180)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "PLAY",
                color = RadialPalette.EmeraldDeep,
                fontSize = sc.d(11).value.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 3.sp
            )
            Text(
                text = "JUMP INTO YOUR WORLD",
                color = RadialPalette.TextTertiary,
                fontSize = sc.d(7.5).value.sp,
                letterSpacing = 1.6.sp
            )
        }

        /* ---- footer notes ---- */
        Text(
            modifier = Modifier
                .offset(x = sc.d(690f), y = sc.d(446f))
                .width(sc.d(196)),
            text = "SAME BLOCKS ·\nBRIGHTER STORIES",
            color = RadialPalette.TextTertiary,
            fontSize = sc.d(7.5).value.sp,
            letterSpacing = 1.8.sp,
            textAlign = TextAlign.End
        )

        Text(
            modifier = Modifier
                .offset(x = sc.d(28f), y = sc.d(446f))
                .width(sc.d(200)),
            text = "INSTANCE ${selectedIndex + 1} OF ${ordered.size}",
            color = RadialPalette.TextTertiary,
            fontSize = sc.d(7.5).value.sp,
            letterSpacing = 1.8.sp
        )

        RadialDock(
            selected = RadialRoute.HOME,
            onSelect = actions.navigate,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = sc.d(8))
        )
    }
}
