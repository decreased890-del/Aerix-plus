package git.artdeell.mojo.aerix.compose

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.geometry.Offset

data class AuroraInstanceItem(
    val index: Int,
    val name: String,
    val versionBadge: String,
    val lastPlayed: String,
    val iconBitmap: Bitmap?
)

/**
 * Bridge connecting MainMenuFragment.java to the full-bleed AERIX floating-dock Home dashboard.
 */
object AuroraHomeBridge {
    interface SelectListener { fun onSelect(index: Int) }

    var items by mutableStateOf<List<AuroraInstanceItem>>(emptyList())
    var selectedIndex by mutableIntStateOf(0)
    var isLoading by mutableStateOf(true)

    @JvmStatic
    fun updateData(newItems: List<AuroraInstanceItem>, newSelected: Int) {
        items = newItems
        selectedIndex = newSelected.coerceIn(0, (newItems.size - 1).coerceAtLeast(0))
        isLoading = false
    }

    @JvmStatic
    fun updateSelected(newSelected: Int) {
        selectedIndex = newSelected.coerceIn(0, (items.size - 1).coerceAtLeast(0))
    }

    @JvmStatic
    fun bind(
        composeView: ComposeView,
        onSelect: SelectListener,
        onPlay: Runnable,
        onEdit: Runnable,
        onCreateNew: Runnable
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraHomeScreen(
                    items = items,
                    selectedIndex = selectedIndex,
                    isLoading = isLoading,
                    onSelect = { onSelect.onSelect(it) },
                    onPlay = { onPlay.run() },
                    onEdit = { onEdit.run() },
                    onCreateNew = { onCreateNew.run() }
                )
            }
        }
    }
}

private fun isModdedBadge(badge: String): Boolean {
    val l = badge.lowercase()
    return l.contains("fabric") || l.contains("forge") || l.contains("quilt") || l.contains("neoforge") || l.contains("mod")
}

@Composable
fun AuroraHomeScreen(
    items: List<AuroraInstanceItem>,
    selectedIndex: Int,
    isLoading: Boolean,
    onSelect: (Int) -> Unit,
    onPlay: () -> Unit,
    onEdit: () -> Unit,
    onCreateNew: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val active = items.getOrNull(selectedIndex) ?: items.firstOrNull()
    var showInstanceMenu by remember { mutableStateOf(false) }

    val cardBg = if (isDark) {
        cs.surfaceContainerLow.copy(alpha = AuroraState.glassOpacity.coerceIn(0.84f, 0.96f))
    } else {
        cs.surfaceContainerLowest.copy(alpha = 0.94f)
    }
    val topPillBg = if (isDark) cs.surfaceContainerLow.copy(alpha = 0.88f) else cs.surfaceContainerLowest.copy(alpha = 0.92f)
    val wordmarkColor = if (isDark) Color.White else Color(0xFF1A2512)
    val activeIsModded = active?.let { isModdedBadge(it.versionBadge) } ?: false

    Box(
        modifier = Modifier
            .fillMaxSize()
            .displayCutoutPadding()
            .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 68.dp)
    ) {
        // TOP-LEFT: Minimal spaced AERIX wordmark
        Text(
            text = "AERIX",
            style = TextStyle(
                color = wordmarkColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 6.sp,
                shadow = Shadow(
                    color = if (isDark) Color(0x88000000) else Color(0x66FFFFFF),
                    offset = Offset(0f, 1.5f),
                    blurRadius = 6f
                )
            ),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 6.dp, start = 2.dp)
        )

        // TOP-RIGHT: Compact rounded Account Switcher pill
        Surface(
            onClick = { AuroraNavBridge.openAccountMenu() },
            shape = CircleShape,
            color = topPillBg,
            contentColor = cs.onSurface,
            shadowElevation = 6.dp,
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Row(
                modifier = Modifier.padding(start = 5.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val avatarBmp = remember(AuroraState.accountName) { AuroraNavBridge.avatarProvider?.invoke() }
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(cs.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    if (avatarBmp != null) {
                        Image(
                            bitmap = avatarBmp.asImageBitmap(),
                            contentDescription = AuroraState.accountName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = AuroraIcons.User,
                            contentDescription = null,
                            tint = cs.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = AuroraState.accountName,
                    color = cs.onSurface,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 128.dp)
                )
                Icon(
                    imageVector = AuroraIcons.ChevronRight,
                    contentDescription = "Switch account",
                    tint = cs.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        // BOTTOM-LEFT: Anchored compact M3 Expressive Hero Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = cardBg,
            contentColor = cs.onSurface,
            shadowElevation = 10.dp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .widthIn(min = 264.dp, max = 304.dp)
        ) {
            if (isLoading && items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = cs.primary,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(30.dp)
                    )
                }
            } else if (active == null) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = cs.primary.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = "WELCOME",
                            color = cs.primary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = "AERIX DECK",
                        color = cs.onSurface,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                    Text(
                        text = "Create your first Minecraft Java instance to start playing.",
                        color = cs.onSurfaceVariant,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                    CoralGlassButton(
                        text = "CREATE INSTANCE",
                        leadingIcon = AuroraIcons.Plus,
                        height = 42.dp,
                        onClick = onCreateNew,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Column(
                    modifier = Modifier.padding(13.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Badge row: active loader badge + Boost chip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = cs.primary
                        ) {
                            Text(
                                text = active.versionBadge.uppercase(),
                                color = cs.onPrimary,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.4.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            onClick = { AuroraNavBridge.openCustomizeMenu() },
                            shape = CircleShape,
                            color = cs.surfaceContainerHigh
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = AuroraIcons.Sparkle,
                                    contentDescription = null,
                                    tint = cs.primary,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "Customize",
                                    color = cs.onSurfaceVariant,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Title + subtitle
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = active.name.uppercase(),
                            color = cs.onSurface,
                            fontSize = 21.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.2).sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Optimized engine · ${active.lastPlayed}",
                            color = cs.onSurfaceVariant,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Segmented toggle pill: Vanilla | Modded
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(32.dp)
                            .clip(CircleShape)
                            .background(cs.surfaceContainerHigh)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        val vanillaBg by animateColorAsState(
                            targetValue = if (!activeIsModded) cs.primary else Color.Transparent,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "segVanillaBg"
                        )
                        val moddedBg by animateColorAsState(
                            targetValue = if (activeIsModded) cs.primary else Color.Transparent,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "segModdedBg"
                        )
                        Surface(
                            onClick = {
                                val target = items.firstOrNull { !isModdedBadge(it.versionBadge) }
                                if (target != null) onSelect(target.index)
                                else AuroraNavBridge.tabHandler?.invoke("library")
                            },
                            shape = CircleShape,
                            color = vanillaBg,
                            modifier = Modifier
                                .weight(1f)
                                .height(26.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Vanilla",
                                    color = if (!activeIsModded) cs.onPrimary else cs.onSurfaceVariant,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (!activeIsModded) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                        Surface(
                            onClick = {
                                val target = items.firstOrNull { isModdedBadge(it.versionBadge) }
                                if (target != null) onSelect(target.index)
                                else AuroraNavBridge.tabHandler?.invoke("library")
                            },
                            shape = CircleShape,
                            color = moddedBg,
                            modifier = Modifier
                                .weight(1f)
                                .height(26.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Modded",
                                    color = if (activeIsModded) cs.onPrimary else cs.onSurfaceVariant,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (activeIsModded) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Instance selector row with instant inline dropdown switcher
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            onClick = {
                                if (items.size > 1) showInstanceMenu = true
                                else AuroraNavBridge.tabHandler?.invoke("library")
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = cs.surfaceContainerHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = AuroraIcons.Layers,
                                    contentDescription = null,
                                    tint = cs.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Instance: ${active.name}",
                                    color = cs.onSurface,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = AuroraIcons.ChevronRight,
                                    contentDescription = "Switch instance",
                                    tint = cs.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showInstanceMenu,
                            onDismissRequest = { showInstanceMenu = false },
                            containerColor = cs.surfaceContainerHigh
                        ) {
                            items.forEach { item ->
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = item.name,
                                                color = if (item.index == active.index) cs.primary else cs.onSurface,
                                                fontSize = 13.sp,
                                                fontWeight = if (item.index == active.index) FontWeight.Bold else FontWeight.Medium
                                            )
                                            Text(
                                                text = item.versionBadge,
                                                color = cs.onSurfaceVariant,
                                                fontSize = 11.sp
                                            )
                                        }
                                    },
                                    onClick = {
                                        showInstanceMenu = false
                                        onSelect(item.index)
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = AuroraIcons.Plus,
                                            contentDescription = null,
                                            tint = cs.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Create New Instance",
                                            color = cs.primary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                },
                                onClick = {
                                    showInstanceMenu = false
                                    onCreateNew()
                                }
                            )
                        }
                    }

                    // Primary action row: big lime PLAY pill + rounded square Edit/Settings button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onPlay,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = cs.primary,
                                contentColor = cs.onPrimary
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                        ) {
                            Icon(
                                imageVector = AuroraIcons.Play,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "PLAY",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.6.sp,
                                maxLines = 1
                            )
                        }

                        Surface(
                            onClick = onEdit,
                            shape = RoundedCornerShape(14.dp),
                            color = cs.surfaceContainerHigh,
                            contentColor = cs.onSurface,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = AuroraIcons.Settings,
                                    contentDescription = "Instance settings",
                                    tint = cs.onSurface,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
