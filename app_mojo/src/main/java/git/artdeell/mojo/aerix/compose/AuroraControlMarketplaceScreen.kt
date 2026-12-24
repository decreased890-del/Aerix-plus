package git.artdeell.mojo.aerix.compose

import androidx.compose.material3.MaterialTheme

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class AuroraControlPreset(
    val title: String,
    val meta: String,
    val stats: String,
    val fileName: String,
    val json: String,
    val layoutHint: Int
)

object AuroraControlMarketplaceBridge {
    interface InstallListener { fun onInstall(preset: AuroraControlPreset) }

    @JvmStatic
    fun bind(
        composeView: ComposeView,
        presets: List<AuroraControlPreset>,
        onBack: Runnable,
        onImportJson: Runnable,
        onInstall: InstallListener
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraControlMarketplaceScreen(
                    presets = presets,
                    onBack = { onBack.run() },
                    onImportJson = { onImportJson.run() },
                    onInstall = { onInstall.onInstall(it) }
                )
            }
        }
    }
}

@Composable
private fun AuroraControlMarketplaceScreen(
    presets: List<AuroraControlPreset>,
    onBack: () -> Unit,
    onImportJson: () -> Unit,
    onInstall: (AuroraControlPreset) -> Unit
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
                GlassText("Control Marketplace", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                GlassText(
                    "Install curated touch presets straight into your Controls folder",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }
            LiquidGlassPill(text = "Import .JSON", onClick = onImportJson)
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 220.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(presets, key = { it.fileName }) { preset ->
                LiquidGlassCard(
                    cornerRadius = 22.dp,
                    opacity = (AuroraState.glassOpacity * 0.88f).coerceIn(0.15f, 0.40f),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassText(preset.title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        GlassText(preset.meta, fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.76f))

                        // Translucent visual schematic of touch buttons
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(98.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.Black.copy(alpha = 0.28f))
                                .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height
                                val c = Color.White.copy(alpha = 0.65f)
                                // D-pad / joystick preview
                                drawCircle(c, radius = h * 0.20f, center = Offset(w * 0.18f, h * 0.66f), style = Stroke(2f))
                                // Action buttons on right
                                val count = if (preset.layoutHint == 0) 4 else if (preset.layoutHint == 1) 2 else 3
                                for (i in 0 until count) {
                                    val bx = w * (0.86f - i * 0.10f)
                                    val by = h * (if (i % 2 == 0) 0.66f else 0.34f)
                                    drawCircle(
                                        AuroraState.preset.accentPrimary.copy(alpha = 0.55f),
                                        radius = h * 0.11f,
                                        center = Offset(bx, by)
                                    )
                                    drawCircle(c, radius = h * 0.11f, center = Offset(bx, by), style = Stroke(1.8f))
                                }
                            }
                        }

                        GlassText(preset.stats, fontSize = 11.sp, color = Color.White.copy(alpha = 0.78f))
                        CoralGlassButton(
                            text = "INSTALL",
                            height = 40.dp,
                            horizontalPadding = 16.dp,
                            fontSize = 12.5.sp,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onInstall(preset) }
                        )
                    }
                }
            }
        }
    }
}
