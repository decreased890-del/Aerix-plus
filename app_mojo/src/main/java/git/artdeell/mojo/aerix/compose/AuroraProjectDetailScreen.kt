package git.artdeell.mojo.aerix.compose

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

data class AuroraProjectDetailState(
    val title: String = "Project",
    val subtitle: String = "Modrinth",
    val description: String = "",
    val fullBody: String = "",
    val iconUrl: String? = null,
    val loading: Boolean = true,
    val downloads: String = "",
    val followers: String = "",
    val screenshots: List<String> = emptyList(),
    val loaders: List<String> = emptyList(),
    val categories: List<String> = emptyList(),
    val gameVersions: List<String> = emptyList()
)

object AuroraProjectDetailBridge {
    private var state by mutableStateOf(AuroraProjectDetailState())

    @JvmStatic
    fun update(newState: AuroraProjectDetailState) {
        state = newState
    }

    @JvmStatic
    fun bind(
        composeView: ComposeView,
        onInstall: Runnable,
        onBack: Runnable
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraProjectDetailScreen(
                    state = state,
                    onInstall = { onInstall.run() },
                    onBack = { onBack.run() }
                )
            }
        }
    }
}

@Composable
private fun AuroraProjectDetailScreen(
    state: AuroraProjectDetailState,
    onInstall: () -> Unit,
    onBack: () -> Unit
) {
    var iconBmp by remember(state.iconUrl) { mutableStateOf<Bitmap?>(null) }
    var fullscreenUrl by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(state.iconUrl) {
        iconBmp = fetchRemoteBitmap(state.iconUrl)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 14.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero header glass card
            LiquidGlassCard(
                cornerRadius = 24.dp,
                opacity = (AuroraState.glassOpacity * 0.92f).coerceIn(0.16f, 0.42f),
                highlightBorder = true,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        AuroraState.preset.accentSecondary.copy(alpha = 0.55f),
                                        AuroraState.preset.accentPrimary.copy(alpha = 0.42f)
                                    )
                                )
                            )
                            .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (iconBmp != null) {
                            Image(
                                bitmap = iconBmp!!.asImageBitmap(),
                                contentDescription = state.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            GlassText(
                                text = state.title.take(2).uppercase(),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        GlassText(
                            text = state.title,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(3.dp))
                        GlassText(
                            text = state.subtitle,
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.80f),
                            maxLines = 1
                        )
                        if (state.downloads.isNotEmpty() || state.followers.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (state.downloads.isNotEmpty()) {
                                    LiquidGlassPill(text = "${state.downloads} DL")
                                }
                                if (state.followers.isNotEmpty()) {
                                    LiquidGlassPill(text = "${state.followers} Follow")
                                }
                            }
                        }
                    }

                    Spacer(Modifier.width(12.dp))

                    CoralGlassButton(
                        text = "INSTALL",
                        height = 44.dp,
                        horizontalPadding = 22.dp,
                        fontSize = 13.5.sp,
                        onClick = onInstall
                    )

                    Spacer(Modifier.width(8.dp))

                    LiquidGlassCircleButton(
                        icon = AuroraIcons.Back,
                        contentDescription = "Back",
                        size = 42.dp,
                        onClick = onBack
                    )
                }
            }

            if (state.loading) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        color = AuroraState.preset.accentPrimary,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    GlassText("Loading details...", fontSize = 12.sp, color = Color.White.copy(alpha = 0.82f))
                }
            }

            // Screenshots gallery
            if (state.screenshots.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassText(
                        text = "SCREENSHOTS (${state.screenshots.size}) · TAP FOR FULLSCREEN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.80f),
                        letterSpacing = 0.8.sp
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        state.screenshots.forEach { url ->
                            ScreenshotThumb(url = url, onClick = { fullscreenUrl = url })
                        }
                    }
                }
            }

            // Overview & Full body
            LiquidGlassCard(
                cornerRadius = 22.dp,
                opacity = (AuroraState.glassOpacity * 0.82f).coerceIn(0.14f, 0.36f),
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassText(
                        text = "OVERVIEW",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.78f),
                        letterSpacing = 0.8.sp
                    )
                    val cleanBody = (state.fullBody.ifBlank { state.description })
                        .replace(Regex("!\\[[^\\]]*\\]\\([^)]*\\)"), "")
                        .replace(Regex("\\[([^\\]]+)\\]\\([^)]*\\)"), "$1")
                        .replace(Regex("<[^>]+>"), "")
                        .trim()
                    GlassText(
                        text = cleanBody.ifBlank { "No description provided." },
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            }

            // Compatibility pills
            if (state.loaders.isNotEmpty() || state.categories.isNotEmpty() || state.gameVersions.isNotEmpty()) {
                LiquidGlassCard(
                    cornerRadius = 22.dp,
                    opacity = (AuroraState.glassOpacity * 0.78f).coerceIn(0.13f, 0.34f),
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (state.loaders.isNotEmpty()) {
                            ChipStrip(label = "LOADERS", items = state.loaders)
                        }
                        if (state.categories.isNotEmpty()) {
                            ChipStrip(label = "CATEGORIES", items = state.categories)
                        }
                        if (state.gameVersions.isNotEmpty()) {
                            ChipStrip(label = "GAME VERSIONS", items = state.gameVersions.takeLast(12).reversed())
                        }
                    }
                }
            }
        }
    }

    if (fullscreenUrl != null) {
        Dialog(
            onDismissRequest = { fullscreenUrl = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            var fullBmp by remember(fullscreenUrl) { mutableStateOf<Bitmap?>(null) }
            LaunchedEffect(fullscreenUrl) {
                fullBmp = fetchRemoteBitmap(fullscreenUrl)
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.86f))
                    .clickable { fullscreenUrl = null },
                contentAlignment = Alignment.Center
            ) {
                if (fullBmp != null) {
                    Image(
                        bitmap = fullBmp!!.asImageBitmap(),
                        contentDescription = "Screenshot",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize().padding(20.dp)
                    )
                } else {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(20.dp)
                        .liquidGlass(shape = CircleShape, opacity = 0.35f)
                        .clickable { fullscreenUrl = null }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    GlassText("Close", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun ScreenshotThumb(url: String, onClick: () -> Unit) {
    var bmp by remember(url) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(url) { bmp = fetchRemoteBitmap(url) }
    Box(
        modifier = Modifier
            .width(236.dp)
            .height(132.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.14f))
            .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp!!.asImageBitmap(),
                contentDescription = "Screenshot",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun ChipStrip(label: String, items: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        GlassText(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = 0.74f),
            letterSpacing = 0.8.sp
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items.forEach { LiquidGlassPill(text = it) }
        }
    }
}

private suspend fun fetchRemoteBitmap(urlStr: String?): Bitmap? {
    if (urlStr.isNullOrBlank()) return null
    return withContext(Dispatchers.IO) {
        try {
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
                setRequestProperty("User-Agent", "AerixPlus-Android")
            }
            conn.inputStream.use { BitmapFactory.decodeStream(it) }
        } catch (_: Exception) {
            null
        }
    }
}
