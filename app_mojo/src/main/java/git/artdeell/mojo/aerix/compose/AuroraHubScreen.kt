package git.artdeell.mojo.aerix.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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

private data class HubTile(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector,
    val darkBg: Color,
    val darkFg: Color,
    val lightBg: Color,
    val lightFg: Color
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
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val tiles = listOf(
        HubTile("stats", "Playtime Stats", "Sessions & weekly chart", "Activity", AuroraIcons.Clock, Color(0xFF233856), Color(0xFF8EC0FF), Color(0xFFD6E6FB), Color(0xFF1D4F8C)),
        HubTile("updates", "Mod Updates", "Check, backup & rollback", "Mods", AuroraIcons.Refresh, Color(0xFF1B403B), Color(0xFF7BE3CF), Color(0xFFCDEEE8), Color(0xFF115B4E)),
        HubTile("cleaner", "Storage Cleaner", "Reclaim cache & logs", "Disk", AuroraIcons.Trash, Color(0xFF4B3818), Color(0xFFFFD07B), Color(0xFFFBE9C8), Color(0xFF6B480C)),
        HubTile("crosshair", "Crosshair Studio", "Custom PvP reticle", "Overlay", AuroraIcons.Crosshair, Color(0xFF392B57), Color(0xFFCBB6FF), Color(0xFFE7DEFB), Color(0xFF4A3185)),
        HubTile("overlay", "Floating Overlay", "Dock & mini window", "HUD", AuroraIcons.Grid, Color(0xFF193C4B), Color(0xFF7CD9F7), Color(0xFFCCEDF7), Color(0xFF0E536B)),
        HubTile("controls", "Control Layouts", "Presets & JSON import", "Touch", AuroraIcons.Gamepad, Color(0xFF1F422D), Color(0xFF8EE5A8), Color(0xFFD4EEDB), Color(0xFF17552B)),
        HubTile("macros", "Voice Macros", "Hands-free commands", "Voice", AuroraIcons.Mic, Color(0xFF4C283B), Color(0xFFFFB2D0), Color(0xFFFBE0EA), Color(0xFF6B2442)),
        HubTile("quickapps", "Quick Apps", "Pin Discord & web apps", "Dock", AuroraIcons.Layers, Color(0xFF2A2F58), Color(0xFFADB8FF), Color(0xFFDDE1FC), Color(0xFF2F3A87)),
        HubTile("ai_settings", "AI & Language", "Models, voice & keys", "Aerix AI", AuroraIcons.Sparkle, Color(0xFF4A2E23), Color(0xFFFFBA9B), Color(0xFFFCE3D7), Color(0xFF733519))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column {
            Text(
                text = "Tools",
                color = cs.onSurface,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Utilities, overlays & maintenance",
                color = cs.onSurfaceVariant,
                fontSize = 12.5.sp
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(tiles, key = { it.id }) { tile ->
                val chipBg = if (isDark) tile.darkBg else tile.lightBg
                val chipFg = if (isDark) tile.darkFg else tile.lightFg
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(cs.surfaceContainer)
                        .border(0.75.dp, cs.outlineVariant.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                        .clickable { onOpenTool(tile.id) }
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(chipBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = tile.icon,
                                contentDescription = tile.title,
                                tint = chipFg,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(chipBg.copy(alpha = 0.72f))
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = tile.badge,
                                color = chipFg,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = tile.title,
                            color = cs.onSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = tile.subtitle,
                            color = cs.onSurfaceVariant,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
