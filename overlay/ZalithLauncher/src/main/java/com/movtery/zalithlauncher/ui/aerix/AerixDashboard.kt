/*
 * Zalith Launcher 2 — Aerix Launcher plus (reference dashboard)
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.ui.aerix

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.ui.components.LocalImage
import com.movtery.zalithlauncher.ui.components.rememberLocalImageModel
import com.movtery.zalithlauncher.ui.theme.AerixSkin
import androidx.compose.ui.unit.sp

/**
 * Screen 01 — the reference dashboard, reproduced with the same card matrix:
 * Mods + Saves on the left, Resource Packs + Shader Pack in the middle and the
 * full-height Screenshots panel on the right.
 */
@Composable
fun AerixDashboard(
    currentVersion: Version?,
    modifier: Modifier = Modifier,
    actions: AerixActions
) {
    val sc = LocalAerixScale.current

    val mods = AerixData.addons(AerixData.modsDir(currentVersion), ".jar")
    val resourcePacks = AerixData.addons(AerixData.resourcePacksDir(currentVersion), ".zip")
    val shaderPacks = AerixData.addons(AerixData.shaderPacksDir(currentVersion), ".zip")
    val worlds = AerixData.worlds(currentVersion)
    val screenshots = AerixData.screenshots(currentVersion)

    Row(
        modifier = modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(sc.d(7))
    ) {
        // Column 1 — Mods over Saves
        Column(
            modifier = Modifier
                .weight(240f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(sc.d(9))
        ) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(176f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = sc.d(14), vertical = sc.d(11)),
                    verticalArrangement = Arrangement.spacedBy(sc.d(7))
                ) {
                    AerixCardTitle(title = "Mods", iconRes = R.drawable.ic_extension_outlined)
                    AerixBodyText(
                        text = "${mods.size} Mods enabled",
                        color = AerixSkin.TextSecondary
                    )
                    ModBadgeRow(count = mods.size)
                    Spacer(Modifier.weight(1f))
                    AerixLink(text = "MANAGE MODS") {
                        actions.navigate(AerixRoute.MODS)
                    }
                }
            }

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(96f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = sc.d(14), vertical = sc.d(11)),
                    verticalArrangement = Arrangement.spacedBy(sc.d(6))
                ) {
                    AerixCardTitle(title = "Saves", iconRes = R.drawable.ic_save_filled)
                    AerixBodyText(
                        text = if (worlds.isEmpty()) "You have 0 worlds"
                        else "You have ${worlds.size} ${if (worlds.size == 1) "world" else "worlds"}"
                    )
                    Spacer(Modifier.weight(1f))
                    AerixLink(text = "MANAGE SAVES") {
                        actions.navigate(AerixRoute.WORLDS)
                    }
                }
            }
        }

        // Column 2 — Resource Packs over Shader Pack
        Column(
            modifier = Modifier
                .weight(253f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(sc.d(9))
        ) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(109f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = sc.d(14), vertical = sc.d(11)),
                    verticalArrangement = Arrangement.spacedBy(sc.d(6))
                ) {
                    AerixCardTitle(title = "Resource Packs", iconRes = R.drawable.ic_photo_library_outlined)
                    AerixBodyText(text = "${resourcePacks.size} resource packs enabled")
                    Spacer(Modifier.weight(1f))
                    AerixLink(text = "MANAGE RESOURCE PACKS") {
                        actions.navigate(AerixRoute.RESOURCE_PACKS)
                    }
                }
            }

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(111f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = sc.d(14), vertical = sc.d(11)),
                    verticalArrangement = Arrangement.spacedBy(sc.d(6))
                ) {
                    AerixCardTitle(title = "Shader Pack", iconRes = R.drawable.ic_blur_circular_filled)
                    AerixBodyText(
                        text = shaderPacks.firstOrNull()?.let { "Using ${AerixData.addonName(it)}" }
                            ?: "No shader pack selected"
                    )
                    Spacer(Modifier.weight(1f))
                    AerixLink(text = "MANAGE SHADER PACKS") {
                        actions.navigate(AerixRoute.SHADERS)
                    }
                }

                Spacer(Modifier.weight(33f))
            }
        }

        // Column 3 — full height Screenshots panel
        GlassCard(
            modifier = Modifier
                .weight(250f)
                .fillMaxHeight()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = sc.d(14), vertical = sc.d(11))
                ) {
                    Text(
                        text = "Screenshots",
                        color = AerixSkin.TextPrimary,
                        fontSize = sc.d(15).value.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    if (screenshots.isEmpty()) {
                        AerixEmptyScreenshots(modifier = Modifier.fillMaxSize())
                    } else {
                        ScreenshotStrip(
                            files = screenshots,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = sc.d(10))
                        )
                    }
                }

                Icon(
                    painter = painterResource(R.drawable.aerix_ic_expand),
                    contentDescription = "Open gallery",
                    tint = AerixSkin.TextSecondary,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(sc.d(12))
                        .size(sc.d(13))
                        .clip(RoundedCornerShape(sc.d(3)))
                        .clickable { actions.navigate(AerixRoute.SCREENSHOTS) }
                )
            }
        }
    }
}

@Composable
private fun AerixEmptyScreenshots(modifier: Modifier = Modifier) {
    val sc = LocalAerixScale.current
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(sc.d(12))
        ) {
            Box(
                modifier = Modifier
                    .size(sc.d(24))
                    .clip(RoundedCornerShape(sc.d(5)))
                    .background(AerixSkin.TextSecondary.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_image_filled),
                    contentDescription = null,
                    tint = AerixSkin.GlassStrong,
                    modifier = Modifier.size(sc.d(15))
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(sc.d(8))
            ) {
                Box(
                    modifier = Modifier
                        .size(sc.d(15))
                        .clip(RoundedCornerShape(sc.d(3)))
                        .background(AerixSkin.TextSecondary.copy(alpha = 0.55f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_image_filled),
                        contentDescription = null,
                        tint = AerixSkin.GlassStrong,
                        modifier = Modifier.size(sc.d(10))
                    )
                }
                Text(
                    text = "You don't have any screenshots",
                    color = AerixSkin.TextSecondary,
                    fontSize = sc.d(12).value.sp
                )
            }
        }
    }
}

@Composable
private fun ScreenshotStrip(
    files: List<java.io.File>,
    modifier: Modifier = Modifier
) {
    val sc = LocalAerixScale.current
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(sc.d(6))
    ) {
        files.take(3).forEach { file ->
            LocalImage(
                model = rememberLocalImageModel(file),
                modifier = Modifier
                    .weight(1f)
                    .height(sc.d(60))
                    .clip(RoundedCornerShape(sc.d(6))),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
private fun ModBadgeRow(count: Int) {
    val sc = LocalAerixScale.current
    val badges = AerixSkin.ModBadges
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(sc.d(2))
    ) {
        repeat(7) { index ->
            val color = badges[index % badges.size]
            Box(
                modifier = Modifier
                    .size(sc.d(18))
                    .clip(CircleShape)
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                if (index == 2 || index == 3) {
                    Image(
                        painter = painterResource(R.drawable.img_minecraft),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(sc.d(18))
                            .clip(CircleShape)
                    )
                } else {
                    Text(
                        text = "A",
                        color = AerixSkin.GlassStrong,
                        fontSize = sc.d(9).value.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (count > 0) {
            Surface(
                modifier = Modifier.size(sc.d(18)),
                shape = CircleShape,
                color = Color(0xCC9AA0A6)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "F1",
                        color = AerixSkin.GlassStrong,
                        fontSize = sc.d(7).value.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Clip
                    )
                }
            }
        }
    }
}
