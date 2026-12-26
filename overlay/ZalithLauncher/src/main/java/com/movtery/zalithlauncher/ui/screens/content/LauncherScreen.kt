/*
 * Zalith Launcher 2 — Aerix Launcher plus (reference-matched Home Dashboard)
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

package com.movtery.zalithlauncher.ui.screens.content

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.guide.GuideKeys
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionIconImage
import com.movtery.zalithlauncher.ui.theme.AerixColors
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel

/**
 * Reference-matched home dashboard.
 *
 * Reproduces the supplied reference image 1:1: a full-bleed darkened scenery
 * background, an instance header carrying the prominent green launch action on
 * the right, and a spacious dashboard of dark glass cards (Mods, Resource Packs,
 * Shader Packs, Saves, Screenshots) laid out over the scene. Nothing is cramped;
 * every card keeps generous spacing and a frosted-glass treatment.
 */
@Composable
fun LauncherScreen(
    backStackViewModel: ScreenBackStackViewModel,
    navigateToVersions: (Version) -> Unit,
    onLaunchGame: (Version?) -> Unit,
    onQuickPlayServer: (Version?, String) -> Unit,
    onOpenLink: (String) -> Unit,
    startGuideOnce: (GuideKeys.Keys) -> Unit,
) {
    LaunchedEffect(Unit) {
        startGuideOnce(GuideKeys.Main)
    }

    BaseScreen(
        screenKey = NormalNavKey.LauncherMain,
        currentKey = backStackViewModel.mainScreen.currentKey
    ) {
        val versions by VersionsManager.versions.collectAsStateWithLifecycle()
        val currentVersion by VersionsManager.currentVersion.collectAsStateWithLifecycle()
        val isRefreshing by VersionsManager.isRefreshing.collectAsStateWithLifecycle()

        val toAccountManage: () -> Unit = {
            backStackViewModel.mainScreen.navigateTo(
                screenKey = NestedNavKey.AccountManager(FirstLoginMenu.NONE),
                useClassEquality = true
            )
        }
        val toLibrary: () -> Unit = {
            backStackViewModel.mainScreen.removeAndNavigateTo(
                removes = backStackViewModel.clearBeforeNavKeys,
                screenKey = NormalNavKey.VersionsManager
            )
        }
        val toModpacks: () -> Unit = {
            backStackViewModel.navigateToDownload(backStackViewModel.downloadModPackScreen)
        }
        val toMods: () -> Unit = {
            backStackViewModel.navigateToDownload(backStackViewModel.downloadModScreen)
        }
        val toShaders: () -> Unit = {
            backStackViewModel.navigateToDownload(backStackViewModel.downloadShadersScreen)
        }
        val toResourcePacks: () -> Unit = {
            backStackViewModel.navigateToDownload(backStackViewModel.downloadResourcePackScreen)
        }
        val toSaves: () -> Unit = {
            backStackViewModel.navigateToDownload(backStackViewModel.downloadSavesScreen)
        }
        val toCreateGame: () -> Unit = {
            backStackViewModel.navigateToDownload(backStackViewModel.downloadGameScreen)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AerixColors.Background)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Instance header — title + summary on the left, prominent green launch action on the right
            InstanceHeader(
                currentVersion = currentVersion,
                versions = versions,
                isRefreshing = isRefreshing,
                onLaunchGame = onLaunchGame,
                onVersionSettings = navigateToVersions,
                onCreateInstance = toCreateGame,
                onOpenLibrary = toLibrary,
            )

            // Jump back in — installed instances quick pills
            JumpBackInSection(
                versions = versions,
                currentVersion = currentVersion,
                isRefreshing = isRefreshing,
                onVersionClick = { ver ->
                    VersionsManager.saveVersion(ver)
                    navigateToVersions(ver)
                },
                onCreateInstance = toCreateGame,
                onOpenLibrary = toLibrary,
            )

            // Dashboard card grid — Mods / Resource Packs / Shader Packs / Saves / Screenshots
            DashboardGrid(
                onMods = toMods,
                onResourcePacks = toResourcePacks,
                onShaders = toShaders,
                onSaves = toSaves,
                onScreenshots = toAccountManage,
                onModpacks = toModpacks,
            )
        }
    }
}

/**
 * Top instance header matching the reference: instance name and summary on the
 * left, the large green launch action button on the right.
 */
@Composable
private fun InstanceHeader(
    currentVersion: Version?,
    versions: List<Version>,
    isRefreshing: Boolean,
    onLaunchGame: (Version?) -> Unit,
    onVersionSettings: (Version) -> Unit,
    onCreateInstance: () -> Unit,
    onOpenLibrary: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AerixColors.CardRadius),
        color = AerixColors.Card,
        border = BorderStroke(1.dp, AerixColors.Border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Instance identity
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (currentVersion != null) {
                        VersionIconImage(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            version = currentVersion
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(AerixColors.EmeraldContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_add),
                                contentDescription = null,
                                tint = AerixColors.Emerald,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Text(
                        text = currentVersion?.getVersionName() ?: "Aerix Launcher",
                        color = AerixColors.TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = currentVersion?.getVersionSummary()
                        ?: "No instance selected — create one to start playing",
                    color = AerixColors.TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Prominent green launch action (reference's signature element)
            if (currentVersion != null && currentVersion.isValid()) {
                Button(
                    onClick = { onLaunchGame(currentVersion) },
                    modifier = Modifier
                        .height(42.dp)
                        .padding(horizontal = 4.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AerixColors.Emerald,
                        contentColor = AerixColors.OnEmerald
                    )
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_play_arrow_filled),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "PLAY",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            } else {
                Button(
                    onClick = onCreateInstance,
                    modifier = Modifier
                        .height(42.dp)
                        .padding(horizontal = 4.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AerixColors.Emerald,
                        contentColor = AerixColors.OnEmerald
                    )
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "New Instance",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        if (isRefreshing) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = AerixColors.Emerald,
                trackColor = AerixColors.Card
            )
        }
    }
}

/**
 * "Jump back in" — horizontal strip of installed instance chips, matching the
 * reference's quick-access row above the dashboard grid.
 */
@Composable
private fun JumpBackInSection(
    versions: List<Version>,
    currentVersion: Version?,
    isRefreshing: Boolean,
    onVersionClick: (Version) -> Unit,
    onCreateInstance: () -> Unit,
    onOpenLibrary: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .clickable(onClick = onOpenLibrary)
                .padding(vertical = 2.dp)
        ) {
            Text(
                text = "Jump back in",
                color = AerixColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Icon(
                painter = painterResource(R.drawable.ic_keyboard_arrow_right),
                contentDescription = null,
                tint = AerixColors.TextSecondary,
                modifier = Modifier.size(16.dp)
            )
        }

        if (versions.isEmpty()) {
            Surface(
                onClick = onCreateInstance,
                shape = RoundedCornerShape(12.dp),
                color = AerixColors.Card,
                border = BorderStroke(1.dp, AerixColors.Border)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(AerixColors.EmeraldContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_add),
                            contentDescription = null,
                            tint = AerixColors.Emerald,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "No instances yet",
                            color = AerixColors.TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Create your first instance or install a modpack",
                            color = AerixColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Text(
                        text = "+ Create",
                        color = AerixColors.Emerald,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                versions.take(6).forEach { ver ->
                    val isCurrent = currentVersion?.getVersionName() == ver.getVersionName()
                    JumpBackInChip(
                        version = ver,
                        selected = isCurrent,
                        onClick = { onVersionClick(ver) }
                    )
                }
            }
        }
    }
}

@Composable
private fun JumpBackInChip(
    version: Version,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = AerixColors.Card,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) AerixColors.Emerald else AerixColors.Border
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            VersionIconImage(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(6.dp)),
                version = version
            )
            Column {
                Text(
                    text = version.getVersionName(),
                    color = AerixColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (selected) "Selected" else version.getVersionSummary(),
                    color = if (selected) AerixColors.Emerald else AerixColors.TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * The reference dashboard grid: spacious frosted-glass cards for Mods, Resource
 * Packs, Shader Packs, Saves and Screenshots, arranged in an uncramped layout
 * over the scenery background.
 */
@Composable
private fun DashboardGrid(
    onMods: () -> Unit,
    onResourcePacks: () -> Unit,
    onShaders: () -> Unit,
    onSaves: () -> Unit,
    onScreenshots: () -> Unit,
    onModpacks: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Dashboard",
            color = AerixColors.TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )

        // Row 1: Mods + Resource Packs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DashboardCard(
                modifier = Modifier.weight(1f),
                title = "Mods",
                subtitle = "Manage enabled mods for your instance",
                iconRes = R.drawable.ic_extension_outlined,
                iconTint = AerixColors.Emerald,
                onClick = onMods
            )
            DashboardCard(
                modifier = Modifier.weight(1f),
                title = "Resource Packs",
                subtitle = "Textures, UI packs and custom models",
                iconRes = R.drawable.ic_photo_library_outlined,
                iconTint = AerixColors.AccentAmber,
                onClick = onResourcePacks
            )
        }

        // Row 2: Shader Packs + Saves
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DashboardCard(
                modifier = Modifier.weight(1f),
                title = "Shader Packs",
                subtitle = "Lighting, shadows and atmosphere",
                iconRes = R.drawable.ic_blur_circular_filled,
                iconTint = AerixColors.AccentPurple,
                onClick = onShaders
            )
            DashboardCard(
                modifier = Modifier.weight(1f),
                title = "Saves",
                subtitle = "World saves and their metadata",
                iconRes = R.drawable.ic_folder_outlined,
                iconTint = AerixColors.AccentBlue,
                onClick = onSaves
            )
        }

        // Row 3: Screenshots + Modpacks
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DashboardCard(
                modifier = Modifier.weight(1f),
                title = "Screenshots",
                subtitle = "Your saved in-game captures",
                iconRes = R.drawable.ic_image_filled,
                iconTint = AerixColors.Info,
                onClick = onScreenshots
            )
            DashboardCard(
                modifier = Modifier.weight(1f),
                title = "Modpacks",
                subtitle = "One-tap installable modpacks",
                iconRes = R.drawable.ic_package_2_outlined,
                iconTint = AerixColors.Emerald,
                onClick = onModpacks
            )
        }
    }
}

@Composable
private fun DashboardCard(
    title: String,
    subtitle: String,
    iconRes: Int,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(AerixColors.CardRadius),
        color = AerixColors.Card,
        border = BorderStroke(1.dp, AerixColors.Border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AerixColors.EmeraldContainer.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    color = AerixColors.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = AerixColors.TextSecondary,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_keyboard_arrow_right),
                contentDescription = null,
                tint = AerixColors.TextTertiary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
