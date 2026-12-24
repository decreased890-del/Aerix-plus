package git.artdeell.mojo.aerix.compose

import androidx.compose.material3.MaterialTheme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object AuroraCrosshairBridge {
    interface SaveListener {
        fun onSave(enabled: Boolean, shape: String, sizePx: Int, thicknessPx: Int, gapPx: Int, opacityPct: Int, colorArgb: Int, outline: Boolean, hideInMenus: Boolean)
    }

    var enabled by mutableStateOf(false)
    var shape by mutableStateOf("cross")
    var sizePx by mutableIntStateOf(14)
    var thicknessPx by mutableIntStateOf(2)
    var gapPx by mutableIntStateOf(4)
    var opacityPct by mutableIntStateOf(90)
    var colorArgb by mutableIntStateOf(0xFF56CCF2.toInt())
    var outline by mutableStateOf(true)
    var hideInMenus by mutableStateOf(false)

    @JvmStatic
    fun load(
        en: Boolean, sh: String, sz: Int, th: Int, gp: Int, op: Int, col: Int, ol: Boolean, hide: Boolean
    ) {
        enabled = en
        shape = sh
        sizePx = sz
        thicknessPx = th
        gapPx = gp
        opacityPct = op
        colorArgb = col
        outline = ol
        hideInMenus = hide
    }

    @JvmStatic
    fun bind(
        composeView: ComposeView,
        onBack: Runnable,
        onSave: SaveListener
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraCrosshairScreen(
                    onBack = { onBack.run() },
                    onSave = {
                        onSave.onSave(enabled, shape, sizePx, thicknessPx, gapPx, opacityPct, colorArgb, outline, hideInMenus)
                    }
                )
            }
        }
    }
}

private val CROSSHAIR_SHAPES = listOf("cross" to "Cross", "dot" to "Dot", "circle" to "Circle", "tshape" to "T-Shape")
private val CROSSHAIR_COLORS = listOf(0xFF56CCF2.toInt(), 0xFFFFFFFF.toInt(), 0xFF7BE495.toInt(), 0xFFA794FF.toInt(), 0xFFFF6B6B.toInt(), 0xFFF5B851.toInt())

@Composable
fun AuroraCrosshairScreen(
    onBack: () -> Unit,
    onSave: () -> Unit
) {
    val activeColor = Color(AuroraCrosshairBridge.colorArgb).copy(alpha = AuroraCrosshairBridge.opacityPct / 100f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 12.dp, start = 16.dp, end = 16.dp, bottom = 70.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LiquidGlassCircleButton(icon = AuroraIcons.Back, contentDescription = "Back", size = 38.dp, onClick = onBack)
            GlassText(text = "Crosshair Studio", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.weight(1f))
            LiquidGlassPill(
                text = if (AuroraCrosshairBridge.enabled) "Overlay ON" else "Overlay OFF",
                active = AuroraCrosshairBridge.enabled,
                accentTint = if (AuroraCrosshairBridge.enabled) Color(0xFF47DF94) else null,
                onClick = { AuroraCrosshairBridge.enabled = !AuroraCrosshairBridge.enabled }
            )
            CoralGlassButton(text = "SAVE", height = 40.dp, horizontalPadding = 22.dp, fontSize = 13.sp, onClick = onSave)
        }

        Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            // Left: live crosshair preview stage
            LiquidGlassCard(
                cornerRadius = 24.dp,
                opacity = 0.14f,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.weight(1.15f).fillMaxHeight()
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val c = center
                        val s = AuroraCrosshairBridge.sizePx * density * 1.4f
                        val g = AuroraCrosshairBridge.gapPx * density * 1.2f
                        val t = AuroraCrosshairBridge.thicknessPx * density * 1.1f
                        val ol = AuroraCrosshairBridge.outline

                        if (AuroraCrosshairBridge.shape == "dot") {
                            if (ol) drawCircle(Color.Black.copy(alpha = 0.65f), radius = t * 1.6f + 2f, center = c)
                            drawCircle(activeColor, radius = t * 1.6f, center = c)
                        } else if (AuroraCrosshairBridge.shape == "circle") {
                            if (ol) drawCircle(Color.Black.copy(alpha = 0.65f), radius = s, center = c, style = Stroke(t + 3f))
                            drawCircle(activeColor, radius = s, center = c, style = Stroke(t))
                        } else {
                            val drawSeg = { a: Offset, b: Offset ->
                                if (ol) drawLine(Color.Black.copy(alpha = 0.65f), a, b, strokeWidth = t + 3f)
                                drawLine(activeColor, a, b, strokeWidth = t)
                            }
                            if (AuroraCrosshairBridge.shape != "tshape") {
                                drawSeg(Offset(c.x, c.y - g - s), Offset(c.x, c.y - g))
                            }
                            drawSeg(Offset(c.x, c.y + g), Offset(c.x, c.y + g + s))
                            drawSeg(Offset(c.x - g - s, c.y), Offset(c.x - g, c.y))
                            drawSeg(Offset(c.x + g, c.y), Offset(c.x + g + s, c.y))
                        }
                    }

                    LiquidGlassPill(
                        text = "LIVE PREVIEW",
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp)
                    )
                }
            }

            // Right: inspector controls
            LiquidGlassCard(
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassText(text = "Style", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CROSSHAIR_SHAPES.forEach { (id, label) ->
                            LiquidGlassPill(
                                text = label,
                                active = AuroraCrosshairBridge.shape == id,
                                onClick = { AuroraCrosshairBridge.shape = id }
                            )
                        }
                    }

                    CrosshairSliderRow("Size", AuroraCrosshairBridge.sizePx, 4f..32f, "px") { AuroraCrosshairBridge.sizePx = it }
                    CrosshairSliderRow("Thickness", AuroraCrosshairBridge.thicknessPx, 1f..6f, "px") { AuroraCrosshairBridge.thicknessPx = it }
                    CrosshairSliderRow("Gap", AuroraCrosshairBridge.gapPx, 0f..14f, "px") { AuroraCrosshairBridge.gapPx = it }
                    CrosshairSliderRow("Opacity", AuroraCrosshairBridge.opacityPct, 20f..100f, "%") { AuroraCrosshairBridge.opacityPct = it }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        GlassText(text = "Color", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        CROSSHAIR_COLORS.forEach { col ->
                            val selected = AuroraCrosshairBridge.colorArgb == col
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(col))
                                    .border(if (selected) 2.5.dp else 1.dp, Color.White, CircleShape)
                                    .clickable { AuroraCrosshairBridge.colorArgb = col }
                            )
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        GlassText(text = "Outer Outline", fontSize = 12.5.sp)
                        LiquidGlassSwitch(checked = AuroraCrosshairBridge.outline, onCheckedChange = { AuroraCrosshairBridge.outline = it })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        GlassText(text = "Hide In Menus", fontSize = 12.5.sp)
                        LiquidGlassSwitch(checked = AuroraCrosshairBridge.hideInMenus, onCheckedChange = { AuroraCrosshairBridge.hideInMenus = it })
                    }
                }
            }
        }
    }
}

@Composable
private fun CrosshairSliderRow(label: String, value: Int, range: ClosedFloatingPointRange<Float>, unit: String, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        GlassText(text = label, fontSize = 12.sp, modifier = Modifier.width(68.dp))
        LiquidGlassSlider(
            value = value.toFloat(),
            valueRange = range,
            onValueChange = { onChange(it.toInt()) },
            modifier = Modifier.weight(1f)
        )
        GlassText(text = "$value$unit", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(42.dp))
    }
}
