package git.artdeell.mojo.aerix.compose

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/**
 * Aerix Deck Material 3 Expressive Settings screen matching aerix-deck-settings-dark.png.
 * Horizontal category pill tabs + 2-column Bento cards (Color Theme, Appearance Mode,
 * Wallpaper & Opacity, Quick Jumps).
 */
object AuroraSettingsBridge {
    interface CategoryListener { fun onOpen(categoryId: String) }

    @JvmStatic
    fun bind(
        composeView: ComposeView,
        ramTag: String,
        rendererTag: String,
        onOpenCategory: CategoryListener,
        onThemeChanged: Runnable
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraSettingsScreen(
                    context = composeView.context,
                    ramTag = ramTag,
                    rendererTag = rendererTag,
                    onOpenCategory = { onOpenCategory.onOpen(it) },
                    onThemeChanged = { onThemeChanged.run() }
                )
            }
        }
    }
}

private data class SettingsTabPill(val id: String, val label: String)
private data class QuickJumpRow(val id: String, val title: String, val badge: String, val icon: ImageVector)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuroraSettingsScreen(
    context: Context,
    ramTag: String,
    rendererTag: String,
    onOpenCategory: (String) -> Unit,
    onThemeChanged: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val tabs = listOf(
        SettingsTabPill("appearance_tab", "Appearance"),
        SettingsTabPill("java", "Java & RAM"),
        SettingsTabPill("video", "Renderer"),
        SettingsTabPill("controls", "Controls"),
        SettingsTabPill("ai", "Aerix AI"),
        SettingsTabPill("misc", "Misc")
    )

    val quickJumps = listOf(
        QuickJumpRow("java", "Game & Java", ramTag, AuroraIcons.Layers),
        QuickJumpRow("video", "Video & Renderer", rendererTag, AuroraIcons.Play),
        QuickJumpRow("controls", "Controls & Gamepad", "Configure", AuroraIcons.Gamepad),
        QuickJumpRow("appearance", "Wallpapers & 3D Skin", "Open", AuroraIcons.Image),
        QuickJumpRow("ai", "Aerix AI & Language", "Configure", AuroraIcons.Sparkle),
        QuickJumpRow("misc", "Misc & About", "System", AuroraIcons.Settings)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Settings",
            color = cs.onSurface,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        // Horizontal category pill tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEach { tab ->
                val active = tab.id == "appearance_tab"
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (active) cs.primary else cs.surfaceContainerHigh)
                        .clickable { if (tab.id != "appearance_tab") onOpenCategory(tab.id) }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = tab.label,
                        color = if (active) cs.onPrimary else cs.onSurfaceVariant,
                        fontSize = 13.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }

        // 2-column Bento layout
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            // LEFT COLUMN: Color Theme + Appearance Mode
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(cs.surfaceContainer)
                        .border(0.75.dp, cs.outlineVariant.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column {
                        Text(
                            text = "Color Theme",
                            color = cs.onSurface,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Material 3 palette across all screens",
                            color = cs.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        AuroraPreset.entries.forEach { preset ->
                            val selected = AuroraState.preset == preset
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (selected) cs.secondaryContainer else cs.surfaceContainerHigh)
                                    .border(
                                        width = if (selected) 1.5.dp else 0.75.dp,
                                        color = if (selected) cs.primary else cs.outlineVariant.copy(alpha = 0.45f),
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        AuroraState.preset = preset
                                        AuroraState.persist(context)
                                        onThemeChanged()
                                    }
                                    .padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(13.dp)
                                        .clip(CircleShape)
                                        .background(preset.swatch)
                                )
                                Text(
                                    text = preset.displayName,
                                    color = if (selected) cs.onSecondaryContainer else cs.onSurface,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(cs.surfaceContainer)
                        .border(0.75.dp, cs.outlineVariant.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column {
                        Text(
                            text = "Appearance Mode",
                            color = cs.onSurface,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Selected: ${AuroraState.themeMode.displayName}",
                            color = cs.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(cs.surfaceContainerHigh)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            val active = AuroraState.themeMode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (active) cs.primary else Color.Transparent)
                                    .clickable {
                                        AuroraState.themeMode = mode
                                        AuroraState.persist(context)
                                        onThemeChanged()
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (mode == ThemeMode.SYSTEM) "System" else mode.displayName,
                                    color = if (active) cs.onPrimary else cs.onSurfaceVariant,
                                    fontSize = 12.5.sp,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // RIGHT COLUMN: Wallpaper & Opacity + Quick Jumps
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(cs.surfaceContainer)
                        .border(0.75.dp, cs.outlineVariant.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Wallpaper & Opacity",
                            color = cs.onSurface,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${(AuroraState.glassOpacity * 100f).roundToInt()}%",
                            color = cs.primary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = "Card readability over custom image or live video backgrounds",
                        color = cs.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                    LiquidGlassSlider(
                        value = AuroraState.glassOpacity,
                        valueRange = 0.08f..0.65f,
                        onValueChange = { AuroraState.glassOpacity = it },
                        onValueChangeFinished = {
                            AuroraState.persist(context)
                            onThemeChanged()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(cs.surfaceContainerHigh)
                            .border(0.75.dp, cs.outlineVariant.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .clickable { onOpenCategory("appearance") }
                            .padding(vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = AuroraIcons.Image,
                            contentDescription = null,
                            tint = cs.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Browse Wallpapers & Skins",
                            color = cs.onSurface,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(cs.surfaceContainer)
                        .border(0.75.dp, cs.outlineVariant.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Quick Jumps",
                        color = cs.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                    quickJumps.forEach { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenCategory(row.id) }
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(cs.secondaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = row.icon,
                                    contentDescription = null,
                                    tint = cs.onSecondaryContainer,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = row.title,
                                    color = cs.onSurface,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = row.badge,
                                    color = cs.onSurfaceVariant,
                                    fontSize = 11.5.sp,
                                    maxLines = 1
                                )
                            }
                            Icon(
                                imageVector = AuroraIcons.ChevronRight,
                                contentDescription = null,
                                tint = cs.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
