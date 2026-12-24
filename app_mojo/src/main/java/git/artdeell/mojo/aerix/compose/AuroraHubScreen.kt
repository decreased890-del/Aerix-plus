package git.artdeell.mojo.aerix.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class HubTile(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector,
    val tint: Color
)

object AuroraHubBridge {
    interface ToolListener { fun onOpen(toolId: String) }

    @JvmStatic
    fun bind(
        composeView: ComposeView,
        onOpenTool: ToolListener
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraHubScreen(onOpenTool = { onOpenTool.onOpen(it) })
            }
        }
    }
}

@Composable
fun AuroraHubScreen(onOpenTool: (String) -> Unit) {
    val tiles = listOf(
        HubTile("stats", "Playtime Stats", "Sessions, streaks & weekly chart", "Activity", AuroraIcons.Clock, Color(0xFF42A5F5)),
        HubTile("updates", "Mod Updates", "Check, backup & rollback jars", "Mods", AuroraIcons.Refresh, Color(0xFF26C6A8)),
        HubTile("cleaner", "Storage Cleaner", "Reclaim cache, logs & backups", "Disk", AuroraIcons.Trash, Color(0xFFF5A65B)),
        HubTile("crosshair", "Crosshair Studio", "Custom PvP dot & reticle", "Overlay", AuroraIcons.Crosshair, Color(0xFF9C7AFF)),
        HubTile("overlay", "Floating Overlay", "Customize dock & mini window", "HUD", AuroraIcons.Grid, Color(0xFF4DC3F7)),
        HubTile("controls", "Control Layouts", "Presets & JSON layout import", "Touch", AuroraIcons.Gamepad, Color(0xFF66D17E)),
        HubTile("macros", "Voice Macros", "Spoken hands-free commands", "Voice", AuroraIcons.Mic, Color(0xFFEC74A6)),
        HubTile("quickapps", "Quick Apps", "Pin Discord, Wiki & web apps", "Dock", AuroraIcons.Layers, Color(0xFF7B8BFF)),
        HubTile("ai_settings", "AI & Language", "Models, voice, keys & storage", "Aerix AI", AuroraIcons.Sparkle, Color(0xFFF39376))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 68.dp, start = 22.dp, end = 22.dp, bottom = 14.dp)
    ) {
        GlassText(
            text = "Tools & Utilities",
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(tiles, key = { it.id }) { tile ->
                LiquidGlassCard(
                    cornerRadius = 22.dp,
                    onClick = { onOpenTool(tile.id) },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        0f to tile.tint.copy(alpha = 0.85f),
                                        1f to tile.tint.copy(alpha = 0.45f)
                                    ),
                                    CircleShape
                                )
                                .border(1.2.dp, Color.White.copy(alpha = 0.78f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = tile.icon,
                                contentDescription = tile.title,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            GlassText(
                                text = tile.title,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            GlassText(
                                text = tile.subtitle,
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.80f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(tile.tint.copy(alpha = 0.34f))
                                    .border(0.7.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                GlassText(
                                    text = tile.badge,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
