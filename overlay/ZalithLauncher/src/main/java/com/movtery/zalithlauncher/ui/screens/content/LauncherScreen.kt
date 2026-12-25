/*
 * Zalith Launcher 2 — Aerix Launcher plus (Modrinth-inspired Home Dashboard)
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
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.account.getAccountTypeName
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.guide.GuideKeys
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.content.elements.CommonVersionInfoLayout
import com.movtery.zalithlauncher.ui.screens.content.elements.PlayerFace
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionIconImage
import com.movtery.zalithlauncher.ui.theme.AerixColors
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel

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
        val toCreateGame: () -> Unit = {
            backStackViewModel.navigateToDownload(backStackViewModel.downloadGameScreen)
        }
        val toResourcePacks: () -> Unit = {
            backStackViewModel.navigateToDownload(backStackViewModel.downloadResourcePackScreen)
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(AerixColors.Background)
        ) {
            // Left / Center main dashboard (Modrinth-style ~73% width)
            Column(
                modifier = Modifier
                    .weight(0.73f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Text(
                    text = "Welcome to Aerix Launcher plus!",
                    color = AerixColors.TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                // Jump back in (installed instances quick pills)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = toLibrary)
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

                    if (isRefreshing) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = AerixColors.Emerald,
                            trackColor = AerixColors.Card
                        )
                    } else if (versions.isEmpty()) {
                        Surface(
                            onClick = toCreateGame,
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
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            versions.take(6).forEach { ver ->
                                val isCurrent = currentVersion?.getVersionName() == ver.getVersionName()
                                JumpBackInChip(
                                    version = ver,
                                    selected = isCurrent,
                                    onClick = {
                                        VersionsManager.saveVersion(ver)
                                        navigateToVersions(ver)
                                    }
                                )
                            }
                        }
                    }
                }

                // Discover a modpack (exact Modrinth 2x2 grid)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = toModpacks)
                            .padding(vertical = 2.dp)
                    ) {
                        Text(
                            text = "Discover a modpack",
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DiscoverCard(
                            modifier = Modifier.weight(1f),
                            title = "Modpacks",
                            subtitle = "Browse Modrinth & CurseForge packs ready to play in one tap",
                            tag = "1-Click Install",
                            iconRes = R.drawable.ic_package_2_outlined,
                            accentTop = Color(0xFF1F4E3A),
                            accentBottom = Color(0xFF13261F),
                            accentColor = AerixColors.Emerald,
                            onClick = toModpacks
                        )
                        DiscoverCard(
                            modifier = Modifier.weight(1f),
                            title = "Mods",
                            subtitle = "Sodium, Iris, Lithium, Create and thousands more Fabric & NeoForge mods",
                            tag = "Optimization",
                            iconRes = R.drawable.ic_extension_outlined,
                            accentTop = Color(0xFF283A5E),
                            accentBottom = Color(0xFF182032),
                            accentColor = Color(0xFF60A5FA),
                            onClick = toMods
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DiscoverCard(
                            modifier = Modifier.weight(1f),
                            title = "Shaders",
                            subtitle = "Enhance lighting, shadows, reflections, and atmosphere with shader packs",
                            tag = "Visuals",
                            iconRes = R.drawable.ic_blur_circular_filled,
                            accentTop = Color(0xFF432A5B),
                            accentBottom = Color(0xFF21172C),
                            accentColor = Color(0xFFC084FC),
                            onClick = toShaders
                        )
                        DiscoverCard(
                            modifier = Modifier.weight(1f),
                            title = "Resource Packs",
                            subtitle = "Fresh textures, crisp UI packs, sounds, and custom models for any version",
                            tag = "Textures",
                            iconRes = R.drawable.ic_photo_library_outlined,
                            accentTop = Color(0xFF5A3B1E),
                            accentBottom = Color(0xFF291D12),
                            accentColor = Color(0xFFFBBF24),
                            onClick = toResourcePacks
                        )
                    }
                }
            }

            VerticalDivider(
                modifier = Modifier.fillMaxHeight(),
                thickness = 1.dp,
                color = AerixColors.Border
            )

            // Right context sidebar (exact Modrinth "Playing as" + "Quick Launch" + stats)
            RightContextSidebar(
                modifier = Modifier
                    .weight(0.27f)
                    .fillMaxHeight()
                    .background(AerixColors.Surface),
                versions = versions,
                currentVersion = currentVersion,
                onAccountClick = toAccountManage,
                onLaunchGame = onLaunchGame,
                onManageLibrary = toLibrary,
                onVersionSettings = navigateToVersions,
                onCreateInstance = toCreateGame,
            )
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

@Composable
private fun DiscoverCard(
    title: String,
    subtitle: String,
    tag: String,
    iconRes: Int,
    accentTop: Color,
    accentBottom: Color,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = AerixColors.Card,
        border = BorderStroke(1.dp, AerixColors.Border)
    ) {
        Column {
            // Gradient banner artwork area matching Modrinth card top
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(accentTop, accentBottom)
                        )
                    )
                    .padding(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = tag,
                        color = accentColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.BottomStart)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AerixColors.Card),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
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
                    lineHeight = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun RightContextSidebar(
    versions: List<Version>,
    currentVersion: Version?,
    onAccountClick: () -> Unit,
    onLaunchGame: (Version?) -> Unit,
    onManageLibrary: () -> Unit,
    onVersionSettings: (Version) -> Unit,
    onCreateInstance: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    var showVersionMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Playing as card
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Playing as",
                color = AerixColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Surface(
                onClick = onAccountClick,
                shape = RoundedCornerShape(10.dp),
                color = AerixColors.Card,
                border = BorderStroke(1.dp, AerixColors.Border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (account != null) {
                        PlayerFace(
                            account = account!!,
                            avatarSize = 30.dp
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(AerixColors.EmeraldContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_add),
                                contentDescription = null,
                                tint = AerixColors.Emerald,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = account?.username ?: "Select account",
                            color = AerixColors.TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = account?.let { getAccountTypeName(it) } ?: "Not signed in",
                            color = AerixColors.TextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Icon(
                        painter = painterResource(R.drawable.ic_keyboard_arrow_down),
                        contentDescription = null,
                        tint = AerixColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Quick Launch card with signature emerald PLAY pill
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Quick Launch",
                color = AerixColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = AerixColors.Card,
                border = BorderStroke(1.dp, AerixColors.Border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (currentVersion != null) {
                        Box {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        if (versions.size > 1) showVersionMenu = true
                                        else onVersionSettings(currentVersion)
                                    }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                VersionIconImage(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(7.dp)),
                                    version = currentVersion
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = currentVersion.getVersionName(),
                                        color = AerixColors.TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (currentVersion.isValid()) {
                                        Text(
                                            text = currentVersion.getVersionSummary(),
                                            color = AerixColors.TextSecondary,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (versions.size > 1) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_keyboard_arrow_down),
                                        contentDescription = null,
                                        tint = AerixColors.TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = showVersionMenu,
                                onDismissRequest = { showVersionMenu = false },
                                modifier = Modifier.width(230.dp)
                            ) {
                                versions.forEach { ver ->
                                    DropdownMenuItem(
                                        text = {
                                            CommonVersionInfoLayout(
                                                version = ver,
                                                iconSize = 24.dp
                                            )
                                        },
                                        onClick = {
                                            VersionsManager.saveVersion(ver)
                                            showVersionMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = { onLaunchGame(currentVersion) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp),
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
                        Text(
                            text = "Install a Minecraft version or modpack to start playing.",
                            color = AerixColors.TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                        Button(
                            onClick = onCreateInstance,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp),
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
            }
        }

        // Quick status card
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Overview",
                color = AerixColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = AerixColors.Card,
                border = BorderStroke(1.dp, AerixColors.Border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onManageLibrary),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Installed instances",
                            color = AerixColors.TextSecondary,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "${versions.size}",
                            color = AerixColors.Emerald,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    HorizontalDivider(color = AerixColors.Border)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Package ID",
                            color = AerixColors.TextSecondary,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "as.aerixplus.net",
                            color = AerixColors.TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
