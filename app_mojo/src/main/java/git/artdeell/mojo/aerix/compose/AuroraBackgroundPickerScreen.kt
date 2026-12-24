package git.artdeell.mojo.aerix.compose

import androidx.compose.material3.MaterialTheme

import android.view.View
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Liquid Glass Aurora Console shell wrapping the live-video wallpaper scraper & WebView sniffer.
 */
object AuroraBackgroundPickerBridge {
    interface TabListener { fun onTab(index: Int) }

    private var activeTab by mutableIntStateOf(0)
    private var statusText by mutableStateOf("Loading preview cards...")
    private var showProgress by mutableStateOf(false)
    private var progressPct by mutableIntStateOf(-1)
    private val tabs = listOf("Wallsflow", "MotionBGs", "MoeWalls", "DesktopHut", "Browser")

    @JvmStatic
    fun updateTab(index: Int) {
        activeTab = index
    }

    @JvmStatic
    fun updateStatus(text: String) {
        statusText = text
    }

    @JvmStatic
    fun updateProgress(visible: Boolean, percent: Int) {
        showProgress = visible
        progressPct = percent
    }

    @JvmStatic
    fun bind(
        composeView: ComposeView,
        bodyContainer: View,
        onBack: Runnable,
        onResetBlack: Runnable,
        onSelectTab: TabListener
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 70.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        LiquidGlassCircleButton(icon = AuroraIcons.Back, contentDescription = "Back", size = 38.dp, onClick = { onBack.run() })
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            GlassText("Live Backgrounds", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            GlassText(statusText, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                        LiquidGlassPill(text = "Reset Black", onClick = { onResetBlack.run() })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tabs.forEachIndexed { idx, label ->
                            LiquidGlassPill(
                                text = label,
                                active = activeTab == idx,
                                onClick = {
                                    activeTab = idx
                                    onSelectTab.onTab(idx)
                                }
                            )
                        }
                    }

                    if (showProgress) {
                        if (progressPct in 0..100) {
                            LinearProgressIndicator(
                                progress = { progressPct / 100f },
                                color = AuroraState.preset.accentPrimary,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                modifier = Modifier.fillMaxWidth().height(3.dp)
                            )
                        } else {
                            LinearProgressIndicator(
                                color = AuroraState.preset.accentPrimary,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                modifier = Modifier.fillMaxWidth().height(3.dp)
                            )
                        }
                    }

                    LiquidGlassCard(
                        cornerRadius = 22.dp,
                        opacity = (AuroraState.glassOpacity * 0.56f).coerceIn(0.08f, 0.26f),
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(8.dp)
                    ) {
                        AndroidView(
                            factory = { bodyContainer },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}
