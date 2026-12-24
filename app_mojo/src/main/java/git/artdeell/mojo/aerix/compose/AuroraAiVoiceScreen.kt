package git.artdeell.mojo.aerix.compose

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

object AuroraAiVoiceBridge {
    interface AskListener { fun onAsk(text: String) }

    var statusText by mutableStateOf("Tap orb to speak")
    var transcript by mutableStateOf("Try: \"Find optimization mods for Fabric 1.21.4\"")
    var aiReply by mutableStateOf("")
    var isActive by mutableStateOf(false)
    var amplitude by mutableFloatStateOf(0f)
    var muted by mutableStateOf(false)

    @JvmStatic
    fun update(status: String, userText: String, reply: String, active: Boolean) {
        statusText = status
        if (userText.isNotEmpty()) transcript = userText
        aiReply = reply
        isActive = active
    }

    @JvmStatic
    fun updateAmplitude(amp: Float) {
        amplitude = amp.coerceIn(0f, 1f)
    }

    @JvmStatic
    fun bind(
        composeView: ComposeView,
        onBack: Runnable,
        onToggleMic: Runnable,
        onToggleMute: Runnable,
        onOpenSettings: Runnable,
        onQuickAsk: AskListener
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraAiVoiceScreen(
                    status = statusText,
                    transcript = transcript,
                    aiReply = aiReply,
                    active = isActive,
                    amplitude = amplitude,
                    muted = muted,
                    onBack = { onBack.run() },
                    onToggleMic = { onToggleMic.run() },
                    onToggleMute = {
                        muted = !muted
                        onToggleMute.run()
                    },
                    onOpenSettings = { onOpenSettings.run() },
                    onQuickAsk = { onQuickAsk.onAsk(it) }
                )
            }
        }
    }
}

@Composable
fun AuroraAiVoiceScreen(
    status: String,
    transcript: String,
    aiReply: String,
    active: Boolean,
    amplitude: Float,
    muted: Boolean,
    onBack: () -> Unit,
    onToggleMic: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenSettings: () -> Unit,
    onQuickAsk: (String) -> Unit
) {
    var quickText by remember { mutableStateOf("") }
    val inf = rememberInfiniteTransition(label = "voiceOrb")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(tween(4600, easing = LinearEasing), RepeatMode.Restart),
        label = "orbPhase"
    )
    val pulse by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2100, easing = LinearEasing), RepeatMode.Restart),
        label = "orbPulse"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 12.dp, start = 16.dp, end = 16.dp, bottom = 70.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top status pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiquidGlassCircleButton(icon = AuroraIcons.Back, contentDescription = "Back", size = 38.dp, onClick = onBack)
            LiquidGlassPill(
                text = "Aerix Voice  •  $status",
                accentTint = if (active) AuroraState.preset.accentPrimary else null,
                active = active
            )
            LiquidGlassCircleButton(icon = AuroraIcons.Settings, contentDescription = "AI Settings", size = 38.dp, onClick = onOpenSettings)
        }

        // Center iridescent Liquid Glass Voice Orb
        Box(
            modifier = Modifier
                .size(196.dp)
                .clickable { onToggleMic() },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val c = center
                val baseR = size.minDimension * 0.34f
                val boost = if (active) (0.08f + amplitude * 0.14f) * baseR else 0f

                // Concentric liquid ripple rings
                for (i in 0 until 3) {
                    val p = ((pulse + i / 3f) % 1f)
                    val rr = baseR * (1.05f + p * if (active) 0.85f else 0.42f)
                    val ra = (1f - p) * (if (active) 0.42f else 0.18f)
                    drawCircle(
                        color = Color.White.copy(alpha = ra),
                        radius = rr,
                        center = c,
                        style = Stroke(width = 1.8f)
                    )
                }

                // Swirling iridescent pearl / coral / aqua core glow
                val wobbleX = cos(phase) * baseR * 0.24f
                val wobbleY = sin(phase) * baseR * 0.20f
                drawCircle(
                    brush = Brush.radialGradient(
                        0f to Color.White.copy(alpha = 0.82f),
                        0.45f to Color(0xFFFFB28B).copy(alpha = 0.62f),
                        0.78f to Color(0xFF66E2E8).copy(alpha = 0.48f),
                        1f to Color.Transparent,
                        center = Offset(c.x + wobbleX, c.y + wobbleY),
                        radius = (baseR + boost) * 1.15f
                    ),
                    radius = baseR + boost,
                    center = c
                )

                // Secondary counter-rotating aqua sheen
                val w2x = cos(-phase + 1.5f) * baseR * 0.26f
                val w2y = sin(-phase + 1.5f) * baseR * 0.22f
                drawCircle(
                    brush = Brush.radialGradient(
                        0f to Color(0xFF8BF5FF).copy(alpha = 0.56f),
                        0.55f to Color(0xFFD6A8FF).copy(alpha = 0.32f),
                        1f to Color.Transparent,
                        center = Offset(c.x + w2x, c.y + w2y),
                        radius = baseR * 0.92f
                    ),
                    radius = baseR + boost,
                    center = c
                )

                // Razor-thin optical glass specular sphere rim
                drawCircle(
                    brush = Brush.linearGradient(
                        0f to Color.White.copy(alpha = 0.95f),
                        0.5f to Color.White.copy(alpha = 0.28f),
                        1f to Color(0xFFFFC18B).copy(alpha = 0.88f)
                    ),
                    radius = baseR + boost,
                    center = c,
                    style = Stroke(width = 2.6f)
                )
            }
        }

        // Live transcript & reply
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(0.76f)
        ) {
            GlassText(
                text = transcript,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 2
            )
            if (aiReply.isNotBlank()) {
                GlassText(
                    text = aiReply,
                    fontSize = 12.5.sp,
                    color = Color.White.copy(alpha = 0.84f),
                    maxLines = 2
                )
            }
        }

        // Bottom floating capsule dock: Quick Ask + Mute + Switch-to-Chat + End
        Row(
            modifier = Modifier
                .liquidGlass(shape = CircleShape, opacity = 0.26f, borderAlpha = 0.78f)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LiquidGlassCircleButton(
                icon = AuroraIcons.Mic,
                contentDescription = "Mute",
                size = 38.dp,
                active = active && !muted,
                onClick = onToggleMute
            )
            LiquidGlassSearchBar(
                query = quickText,
                placeholder = "Ask Aerix by text...",
                onQueryChange = { quickText = it },
                modifier = Modifier.width(240.dp)
            )
            CoralGlassButton(
                text = "Ask",
                height = 38.dp,
                horizontalPadding = 16.dp,
                fontSize = 12.5.sp,
                onClick = {
                    val q = quickText.trim()
                    if (q.isNotEmpty()) {
                        quickText = ""
                        onQuickAsk(q)
                    }
                }
            )
            LiquidGlassPill(text = "Chat", onClick = onBack)
        }
    }
}
