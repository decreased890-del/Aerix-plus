package git.artdeell.mojo.aerix.compose

import android.content.Context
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/**
 * Full crystal-clear Liquid Glass Settings & Atmosphere screen matching aurora-glass-settings.png.
 */
object AuroraSettingsBridge {
    interface CategoryListener { fun onOpen(categoryId: String) }

    @JvmStatic
    fun bind(
        composeView: ComposeView,
        ramTag: String,
        rendererTag: String,
        onOpenCategory: CategoryListener,
        onThemeChanged: Runnable
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraSettingsScreen(
                    context = composeView.context,
                    ramTag = ramTag,
                    rendererTag = rendererTag,
                    onOpenCategory = { onOpenCategory.onOpen(it) },
                    onThemeChanged = { onThemeChanged.run() }
                )
            }
        }
    }
}

private data class SettingsCat(
    val id: String,
    val title: String,
    val subtitle: String,
    val pill: String,
    val icon: ImageVector,
    val tint: Color
)

@Composable
fun AuroraSettingsScreen(
    context: Context,
    ramTag: String,
    rendererTag: String,
    onOpenCategory: (String) -> Unit,
    onThemeChanged: () -> Unit
) {
    val glassPct = (AuroraState.glassOpacity * 100f).roundToInt()

    val categories = listOf(
        SettingsCat("java", "Game & Java", "Java runtime, memory & launch flags", ramTag, AuroraIcons.Layers, Color(0xFF9E7BFF)),
        SettingsCat("video", "Video & Renderer", "Graphics, shaders & scaling", rendererTag, AuroraIcons.Play, Color(0xFF3FD5E2)),
        SettingsCat("controls", "Controls", "Touch buttons, mouse & gamepad", "Customize", AuroraIcons.Gamepad, Color(0xFFF39376)),
        SettingsCat("appearance", "Backgrounds & Skins", "Live videos, images & 3D skin", "Open", AuroraIcons.Image, Color(0xFF5BA8FF)),
        SettingsCat("ai", "Aerix AI", "Models, voice, keys & language", "Configure", AuroraIcons.Sparkle, Color(0xFFAC7BFF)),
        SettingsCat("misc", "Misc & Updates", "Storage, experimental & about", "Glass $glassPct%", AuroraIcons.Settings, Color(0xFF66D17E))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 68.dp, start = 22.dp, end = 22.dp, bottom = 14.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Upper Atmosphere & Theme crystal-clear glass hero card
        LiquidGlassCard(
            cornerRadius = 26.dp,
            contentPadding = PaddingValues(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        GlassText(
                            text = "Atmosphere & Theme",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        GlassText(
                            text = "Choose your horizon and tune optical Liquid Glass.",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.80f)
                        )
                    }
                    LiquidGlassPill(
                        text = "AURORA CONSOLE",
                        icon = AuroraIcons.Sparkle
                    )
                }

                // 5 Circular Horizon Theme Orbs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AuroraPreset.entries.forEach { p ->
                        val selected = AuroraState.preset == p
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.clickable {
                                AuroraState.preset = p
                                AuroraState.persist(context)
                                onThemeChanged()
                            }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (selected) 58.dp else 52.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.verticalGradient(
                                            0f to p.skyTop,
                                            0.55f to p.skyMid,
                                            0.8f to p.skyHorizon,
                                            1f to p.waterDeep
                                        ),
                                        CircleShape
                                    )
                                    .border(
                                        width = if (selected) 2.5.dp else 1.2.dp,
                                        color = if (selected) p.accentPrimary else Color.White.copy(alpha = 0.72f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(p.accentPrimary, CircleShape)
                                            .border(1.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = AuroraIcons.Check,
                                            contentDescription = "Selected",
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                            GlassText(
                                text = p.displayName,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.80f)
                            )
                        }
                    }
                }

                // Glass Opacity slider + Toggles row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1.3f)
                    ) {
                        GlassText(text = "Glass", fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.width(10.dp))
                        LiquidGlassSlider(
                            value = AuroraState.glassOpacity,
                            valueRange = 0.08f..0.60f,
                            onValueChange = { AuroraState.glassOpacity = it },
                            onValueChangeFinished = {
                                AuroraState.persist(context)
                                onThemeChanged()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        GlassText(text = "$glassPct%", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlassText(text = "Parallax", fontSize = 12.sp)
                        LiquidGlassSwitch(
                            checked = AuroraState.parallaxCarousel,
                            onCheckedChange = {
                                AuroraState.parallaxCarousel = it
                                AuroraState.persist(context)
                                onThemeChanged()
                            }
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlassText(text = "3D Skin", fontSize = 12.sp)
                        LiquidGlassSwitch(
                            checked = AuroraState.showSkinOnHome,
                            onCheckedChange = {
                                AuroraState.showSkinOnHome = it
                                AuroraState.persist(context)
                                onThemeChanged()
                            }
                        )
                    }
                }
            }
        }

        // 2x3 translucent glass category tiles
        for (rowIdx in 0..1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (colIdx in 0..2) {
                    val cat = categories[rowIdx * 3 + colIdx]
                    LiquidGlassCard(
                        cornerRadius = 22.dp,
                        onClick = { onOpenCategory(cat.id) },
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            0f to cat.tint.copy(alpha = 0.85f),
                                            1f to cat.tint.copy(alpha = 0.45f)
                                        ),
                                        CircleShape
                                    )
                                    .border(1.1.dp, Color.White.copy(alpha = 0.78f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = cat.icon,
                                    contentDescription = cat.title,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                GlassText(
                                    text = cat.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                GlassText(
                                    text = cat.subtitle,
                                    fontSize = 10.5.sp,
                                    color = Color.White.copy(alpha = 0.80f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(5.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.22f))
                                        .border(0.7.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    GlassText(text = cat.pill, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
