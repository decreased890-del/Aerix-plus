package git.artdeell.mojo.aerix.compose

import androidx.compose.material3.MaterialTheme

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

data class AuroraSessionItem(
    val id: String,
    val instanceName: String,
    val dateLabel: String,
    val durationLabel: String,
    val note: String
)

data class AuroraTopInstanceStat(
    val name: String,
    val durationLabel: String,
    val fraction: Float
)

object AuroraPlaytimeBridge {
    interface SessionClickListener { fun onEditNote(sessionId: String) }

    var totalLabel by mutableStateOf("0m")
    var longestLabel by mutableStateOf("0m")
    var topInstance by mutableStateOf("—")
    var sessionCount by mutableStateOf(0)
    var dayHours by mutableStateOf(FloatArray(7))
    var topInstances by mutableStateOf<List<AuroraTopInstanceStat>>(emptyList())
    var sessions by mutableStateOf<List<AuroraSessionItem>>(emptyList())

    @JvmStatic
    fun update(
        total: String,
        longest: String,
        topName: String,
        count: Int,
        hours: FloatArray,
        tops: List<AuroraTopInstanceStat>,
        sessionList: List<AuroraSessionItem>
    ) {
        totalLabel = total
        longestLabel = longest
        topInstance = topName
        sessionCount = count
        dayHours = hours
        topInstances = tops
        sessions = sessionList
    }

    @JvmStatic
    fun bind(
        composeView: ComposeView,
        onBack: Runnable,
        onEditNote: SessionClickListener
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraPlaytimeScreen(
                    total = totalLabel,
                    longest = longestLabel,
                    topName = topInstance,
                    count = sessionCount,
                    dayHours = dayHours,
                    topInstances = topInstances,
                    sessions = sessions,
                    onBack = { onBack.run() },
                    onEditNote = { onEditNote.onEditNote(it) }
                )
            }
        }
    }
}

private val DAYS = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

@Composable
fun AuroraPlaytimeScreen(
    total: String,
    longest: String,
    topName: String,
    count: Int,
    dayHours: FloatArray,
    topInstances: List<AuroraTopInstanceStat>,
    sessions: List<AuroraSessionItem>,
    onBack: () -> Unit,
    onEditNote: (String) -> Unit
) {
    val maxH = (dayHours.maxOrNull() ?: 1f).coerceAtLeast(1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 14.dp, start = 20.dp, end = 20.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LiquidGlassCircleButton(icon = AuroraIcons.Back, contentDescription = "Back", size = 38.dp, onClick = onBack)
            GlassText(text = "Playtime & Activity", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.weight(1f))
            LiquidGlassPill(text = "$total Total", accentTint = AuroraState.preset.accentPrimary)
            LiquidGlassPill(text = "Longest $longest")
            LiquidGlassPill(text = "$count Sessions")
        }

        Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            // Left glowing coral-to-teal weekly bar chart
            LiquidGlassCard(
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(18.dp),
                modifier = Modifier.weight(1.25f).fillMaxHeight()
            ) {
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        GlassText(text = "Weekly Playtime", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        LiquidGlassPill(text = "Top: $topName")
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(top = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        DAYS.forEachIndexed { i, day ->
                            val hrs = if (i < dayHours.size) dayHours[i] else 0f
                            val frac = (hrs / maxH).coerceIn(0.06f, 1f)
                            val barBrush = if (i < 5) {
                                Brush.verticalGradient(0f to Color(0xFFFF8F70), 1f to Color(0xFFFFC182).copy(alpha = 0.72f))
                            } else {
                                Brush.verticalGradient(0f to Color(0xFF66E2E8), 1f to Color(0xFF39B9B2).copy(alpha = 0.72f))
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                GlassText(
                                    text = if (hrs > 0.05f) String.format(Locale.US, "%.1fh", hrs) else "0h",
                                    fontSize = 10.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(34.dp)
                                        .fillMaxHeight(frac * 0.78f)
                                        .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                        .background(barBrush)
                                        .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                GlassText(text = day, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }

            // Right: Top instances + recent session notes
            LiquidGlassCard(
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) {
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassText(text = "Top Instances & Sessions", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    topInstances.take(3).forEach { inst ->
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                GlassText(text = inst.name, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                                GlassText(text = inst.durationLabel, fontSize = 11.sp, color = Color.White.copy(alpha = 0.82f))
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.18f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(inst.fraction.coerceIn(0.05f, 1f))
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(Brush.horizontalGradient(0f to Color(0xFFFF8F70), 1f to Color(0xFF4DCBD0)))
                                )
                            }
                        }
                    }
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(sessions, key = { it.id }) { s ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.10f))
                                    .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                                    .clickable { onEditNote(s.id) }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    GlassText(text = "${s.dateLabel} • ${s.instanceName}", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                    GlassText(
                                        text = s.note.ifBlank { "Tap to add session note" },
                                        fontSize = 10.5.sp,
                                        color = Color.White.copy(alpha = 0.76f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                LiquidGlassPill(text = s.durationLabel)
                            }
                        }
                    }
                }
            }
        }
    }
}
