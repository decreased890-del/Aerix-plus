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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class ProfileTypeEntry(
    val key: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val tint: Color
)

private val PROFILE_TYPES = listOf(
    ProfileTypeEntry("vanilla", "Vanilla", "Official Mojang releases & snapshots", "STD", Color(0xFF63D492)),
    ProfileTypeEntry("fabric", "Fabric", "Lightweight, modern, fast modding", "MOD", Color(0xFFD9C7A3)),
    ProfileTypeEntry("forge", "Forge", "Classic large-modpack ecosystem", "MOD", Color(0xFF7B9FE6)),
    ProfileTypeEntry("neoforge", "NeoForge", "Next-gen fork for 1.20.4+ mods", "NEW", Color(0xFFFF9166)),
    ProfileTypeEntry("quilt", "Quilt", "Community fork with Fabric compat", "MOD", Color(0xFFC08CFF)),
    ProfileTypeEntry("optifine", "OptiFine", "Shaders & classic FPS boosts", "GFX", Color(0xFFF06A6A)),
    ProfileTypeEntry("modpack", "Modpack", "Browse Modrinth & CurseForge packs", "HUB", Color(0xFFFFB86C)),
    ProfileTypeEntry("legacy_fabric", "Legacy Fabric", "Retro versions (1.8.9, 1.12.2)", "OLD", Color(0xFF7CD3E6)),
    ProfileTypeEntry("bta", "Better Than Adventure", "Community-expanded Beta 1.7.3", "BTA", Color(0xFFE0B46C))
)

object AuroraProfileTypeBridge {
    interface PickListener { fun onPick(key: String) }

    @JvmStatic
    fun bind(composeView: ComposeView, onPick: PickListener, onBack: Runnable) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraProfileTypeScreen(
                    onPick = { onPick.onPick(it) },
                    onBack = { onBack.run() }
                )
            }
        }
    }
}

@Composable
private fun AuroraProfileTypeScreen(
    onPick: (String) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            LiquidGlassCircleButton(
                icon = AuroraIcons.Back,
                contentDescription = "Back",
                size = 40.dp,
                onClick = onBack
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                GlassText("New Instance", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                GlassText(
                    "Choose a Minecraft loader or curated modpack source",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 195.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(PROFILE_TYPES, key = { it.key }) { item ->
                LiquidGlassCard(
                    cornerRadius = 22.dp,
                    opacity = (AuroraState.glassOpacity * 0.88f).coerceIn(0.15f, 0.40f),
                    onClick = { onPick(item.key) },
                    contentPadding = PaddingValues(15.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(item.tint.copy(alpha = 0.56f), item.tint.copy(alpha = 0.24f))
                                        )
                                    )
                                    .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = AuroraIcons.Layers,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            LiquidGlassPill(text = item.badge, accentTint = item.tint)
                        }
                        GlassText(item.title, fontSize = 15.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        GlassText(
                            item.subtitle,
                            fontSize = 11.5.sp,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }
}
