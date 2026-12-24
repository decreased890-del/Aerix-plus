package git.artdeell.mojo.aerix.compose

import androidx.compose.material3.MaterialTheme

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.view.View
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object AuroraSkinPickerBridge {
    interface NameListener { fun onName(username: String) }

    private var currentUsername by mutableStateOf("Steve")
    private val presetSkins = listOf(
        "Steve", "Alex", "Dream", "Technoblade",
        "Grian", "MumboJumbo", "Ph1LzA", "Illumina",
        "Sapnap", "TommyInnit", "Notch", "Herobrine"
    )

    @JvmStatic
    fun setActiveUsername(name: String) {
        currentUsername = name
    }

    @JvmStatic
    fun bind(
        composeView: ComposeView,
        skin3dView: View,
        onBack: Runnable,
        onPreview: NameListener,
        onApply: NameListener,
        onHide: Runnable
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraSkinPickerScreen(
                    skin3dView = skin3dView,
                    activeName = currentUsername,
                    presets = presetSkins,
                    onBack = { onBack.run() },
                    onPreview = {
                        currentUsername = it
                        onPreview.onName(it)
                    },
                    onApply = { onApply.onName(currentUsername) },
                    onHide = { onHide.run() }
                )
            }
        }
    }
}

@Composable
private fun AuroraSkinPickerScreen(
    skin3dView: View,
    activeName: String,
    presets: List<String>,
    onBack: () -> Unit,
    onPreview: (String) -> Unit,
    onApply: () -> Unit,
    onHide: () -> Unit
) {
    var query by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            LiquidGlassCircleButton(icon = AuroraIcons.Back, contentDescription = "Back", size = 38.dp, onClick = onBack)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                GlassText("Skin Studio 3D", fontSize = 21.sp, fontWeight = FontWeight.Bold)
                GlassText("Search any Minecraft username & spin the live 3D model", fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.78f))
            }
        }

        Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            // LEFT: Search + Preset Head Grid
            Column(modifier = Modifier.weight(1.25f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LiquidGlassSearchBar(
                        query = query,
                        placeholder = "Search Minecraft username...",
                        onQueryChange = { query = it },
                        modifier = Modifier.weight(1f)
                    )
                    CoralGlassButton(
                        text = "Find",
                        height = 42.dp,
                        horizontalPadding = 18.dp,
                        fontSize = 13.sp,
                        onClick = { if (query.isNotBlank()) onPreview(query.trim()) }
                    )
                }

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 98.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(presets, key = { it }) { name ->
                        SkinPresetCard(
                            name = name,
                            selected = name.equals(activeName, ignoreCase = true),
                            onClick = { onPreview(name) }
                        )
                    }
                }
            }

            // RIGHT: Live 3D Skin Stage
            LiquidGlassCard(
                cornerRadius = 26.dp,
                opacity = (AuroraState.glassOpacity * 0.90f).coerceIn(0.16f, 0.42f),
                highlightBorder = true,
                modifier = Modifier.weight(0.9f).fillMaxHeight(),
                contentPadding = PaddingValues(14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LiquidGlassPill(text = activeName.uppercase())
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.Black.copy(alpha = 0.14f))
                    ) {
                        AndroidView(
                            factory = { skin3dView },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    CoralGlassButton(
                        text = "APPLY SKIN",
                        height = 42.dp,
                        horizontalPadding = 22.dp,
                        fontSize = 13.sp,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onApply
                    )
                    LiquidGlassPill(
                        text = "Hide Character on Home",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onHide
                    )
                }
            }
        }
    }
}

@Composable
private fun SkinPresetCard(name: String, selected: Boolean, onClick: () -> Unit) {
    var headBmp by remember(name) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(name) {
        headBmp = withContext(Dispatchers.IO) {
            try {
                val url = "https://mc-heads.net/avatar/${URLEncoder.encode(name, "UTF-8")}/96"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 5000
                    readTimeout = 5000
                }
                conn.inputStream.use { BitmapFactory.decodeStream(it) }
            } catch (_: Exception) {
                null
            }
        }
    }
    LiquidGlassCard(
        cornerRadius = 18.dp,
        opacity = if (selected) 0.36f else (AuroraState.glassOpacity * 0.80f).coerceIn(0.13f, 0.34f),
        highlightBorder = selected,
        onClick = onClick,
        contentPadding = PaddingValues(10.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (headBmp != null) {
                    Image(
                        bitmap = headBmp!!.asImageBitmap(),
                        contentDescription = name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    GlassText(name.take(2).uppercase(), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(6.dp))
            GlassText(name, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
