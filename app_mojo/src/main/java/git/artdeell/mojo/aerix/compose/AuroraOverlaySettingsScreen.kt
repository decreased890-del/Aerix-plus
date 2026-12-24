package git.artdeell.mojo.aerix.compose

import androidx.compose.material3.MaterialTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object AuroraOverlaySettingsBridge {
    interface SaveListener {
        fun onSave(
            barPosition: String,
            opacityPct: Int,
            sizePct: Int,
            cornerDp: Int,
            dockEnabled: Boolean,
            autoHideIdle: Boolean,
            ignoreBack: Boolean,
            rememberPosition: Boolean,
            showRealLogos: Boolean
        )
    }

    private var barPosition by mutableStateOf("right")
    private var opacityPct by mutableIntStateOf(88)
    private var sizePct by mutableIntStateOf(55)
    private var cornerDp by mutableIntStateOf(16)
    private var dockEnabled by mutableStateOf(true)
    private var autoHideIdle by mutableStateOf(false)
    private var ignoreBack by mutableStateOf(true)
    private var rememberPosition by mutableStateOf(true)
    private var showRealLogos by mutableStateOf(true)

    @JvmStatic
    fun load(
        pos: String, opacity: Int, size: Int, corner: Int,
        dock: Boolean, autoHide: Boolean, ignoreB: Boolean, rememberPos: Boolean, realLogos: Boolean
    ) {
        barPosition = pos
        opacityPct = opacity
        sizePct = size
        cornerDp = corner
        dockEnabled = dock
        autoHideIdle = autoHide
        ignoreBack = ignoreB
        rememberPosition = rememberPos
        showRealLogos = realLogos
    }

    @JvmStatic
    fun bind(composeView: ComposeView, onBack: Runnable, onReset: Runnable, onSave: SaveListener) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraOverlaySettingsScreen(
                    onBack = { onBack.run() },
                    onReset = { onReset.run() },
                    onSave = {
                        onSave.onSave(barPosition, opacityPct, sizePct, cornerDp, dockEnabled, autoHideIdle, ignoreBack, rememberPosition, showRealLogos)
                    }
                )
            }
        }
    }

    @Composable
    private fun AuroraOverlaySettingsScreen(onBack: () -> Unit, onReset: () -> Unit, onSave: () -> Unit) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                LiquidGlassCircleButton(icon = AuroraIcons.Back, contentDescription = "Back", size = 38.dp, onClick = onBack)
                Spacer(Modifier.width(12.dp))
                GlassText("Floating Overlay Studio", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                LiquidGlassPill(text = "Reset", onClick = onReset)
                Spacer(Modifier.width(8.dp))
                CoralGlassButton(text = "Save", height = 40.dp, horizontalPadding = 20.dp, fontSize = 13.sp, onClick = onSave)
            }

            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(
                    modifier = Modifier.weight(1.15f).fillMaxHeight().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidGlassCard(cornerRadius = 22.dp, opacity = (AuroraState.glassOpacity * 0.86f).coerceIn(0.14f, 0.38f), contentPadding = PaddingValues(14.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassText("BAR POSITION", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.78f))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("left" to "Left", "right" to "Right", "top" to "Top", "bottom" to "Bottom").forEach { (k, lbl) ->
                                    LiquidGlassPill(text = lbl, active = barPosition == k, modifier = Modifier.weight(1f), onClick = { barPosition = k })
                                }
                            }
                            GlassText("Window Opacity: $opacityPct%", fontSize = 12.sp)
                            LiquidGlassSlider(value = opacityPct.toFloat(), valueRange = 40f..100f, onValueChange = { opacityPct = it.toInt() })
                            GlassText("Default Size: $sizePct%", fontSize = 12.sp)
                            LiquidGlassSlider(value = sizePct.toFloat(), valueRange = 35f..85f, onValueChange = { sizePct = it.toInt() })
                            GlassText("Corner Radius: ${cornerDp}dp", fontSize = 12.sp)
                            LiquidGlassSlider(value = cornerDp.toFloat(), valueRange = 0f..28f, onValueChange = { cornerDp = it.toInt() })
                        }
                    }
                    LiquidGlassCard(cornerRadius = 22.dp, opacity = (AuroraState.glassOpacity * 0.86f).coerceIn(0.14f, 0.38f), contentPadding = PaddingValues(14.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OverlayToggle("Show Floating Dock In Game", dockEnabled) { dockEnabled = it }
                            OverlayToggle("Auto-Hide When Idle", autoHideIdle) { autoHideIdle = it }
                            OverlayToggle("Ignore Back Button", ignoreBack) { ignoreBack = it }
                            OverlayToggle("Remember Last Position", rememberPosition) { rememberPosition = it }
                            OverlayToggle("Show Real App Logos", showRealLogos) { showRealLogos = it }
                        }
                    }
                }

                // Live Preview
                LiquidGlassCard(
                    cornerRadius = 24.dp,
                    opacity = (AuroraState.glassOpacity * 0.82f).coerceIn(0.14f, 0.36f),
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        GlassText("LIVE PREVIEW", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.78f))
                        Spacer(Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.surfaceContainerHighest,
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                            MaterialTheme.colorScheme.surfaceContainerLow
                                        )
                                    )
                                )
                                .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                                .padding(10.dp)
                        ) {
                            // Floating mini-window preview
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .width((96 + sizePct).dp)
                                    .height((68 + sizePct * 0.6f).dp)
                                    .clip(RoundedCornerShape(cornerDp.dp))
                                    .background(Color.Black.copy(alpha = (opacityPct / 100f).coerceIn(0.4f, 0.96f) * 0.72f))
                                    .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), RoundedCornerShape(cornerDp.dp))
                                    .padding(10.dp)
                            ) {
                                Column {
                                    GlassText("Minecraft Wiki", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                    GlassText("Mini-window preview", fontSize = 9.5.sp, color = Color.White.copy(alpha = 0.74f))
                                }
                            }

                            if (dockEnabled) {
                                val horiz = barPosition == "top" || barPosition == "bottom"
                                val align = when (barPosition) {
                                    "left" -> Alignment.CenterStart
                                    "top" -> Alignment.TopCenter
                                    "bottom" -> Alignment.BottomCenter
                                    else -> Alignment.CenterEnd
                                }
                                Box(
                                    modifier = Modifier
                                        .align(align)
                                        .liquidGlass(RoundedCornerShape(14.dp), opacity = 0.28f)
                                        .padding(6.dp)
                                ) {
                                    if (horiz) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            listOf("D", "Y", "S").forEach { DockDot(it) }
                                        }
                                    } else {
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            listOf("D", "Y", "S").forEach { DockDot(it) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DockDot(letter: String) {
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color.White.copy(alpha = 0.22f))
            .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center
    ) {
        GlassText(letter, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun OverlayToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        GlassText(label, fontSize = 12.5.sp, modifier = Modifier.weight(1f))
        LiquidGlassSwitch(checked = checked, onCheckedChange = onChange)
    }
}
