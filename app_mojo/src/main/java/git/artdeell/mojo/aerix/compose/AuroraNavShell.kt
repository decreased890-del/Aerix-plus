package git.artdeell.mojo.aerix.compose

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.graphics.Bitmap
import androidx.compose.foundation.Image

/**
 * Floating crystal-clear Liquid Glass top capsule navigation bar matching AURORA CONSOLE mockups.
 * Tabs: Play · Library · Discover · Servers · AI + right-side Tools, Settings, and Avatar circles.
 */
object AuroraNavBridge {
    interface TabListener { fun onTabSelected(tabId: String) }
    interface AvatarProvider { fun getAvatar(): Bitmap? }

    @JvmStatic
    fun bindTopBar(
        composeView: ComposeView,
        onTabSelected: TabListener,
        onToolsClick: Runnable,
        onSettingsClick: Runnable,
        onAccountClick: Runnable,
        onCustomizeClick: Runnable,
        avatarProvider: AvatarProvider
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraTopNavBar(
                    activeTab = AuroraState.activeNavTab,
                    avatarBitmap = avatarProvider.getAvatar(),
                    onTabSelected = { onTabSelected.onTabSelected(it) },
                    onToolsClick = { onToolsClick.run() },
                    onSettingsClick = { onSettingsClick.run() },
                    onAccountClick = { onAccountClick.run() },
                    onCustomizeClick = { onCustomizeClick.run() }
                )
            }
        }
    }
}

private data class AuroraNavItem(val id: String, val label: String)

private val NAV_ITEMS = listOf(
    AuroraNavItem("play", "Play"),
    AuroraNavItem("library", "Library"),
    AuroraNavItem("discover", "Discover"),
    AuroraNavItem("servers", "Servers"),
    AuroraNavItem("ai", "AI")
)

@Composable
fun AuroraTopNavBar(
    activeTab: String,
    avatarBitmap: Bitmap?,
    onTabSelected: (String) -> Unit,
    onToolsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAccountClick: () -> Unit,
    onCustomizeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        // Left-side compact customize / tools pill icons
        Row(
            modifier = Modifier.align(Alignment.CenterStart),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiquidGlassCircleButton(
                icon = AuroraIcons.Edit,
                contentDescription = "Customize Background or Skin",
                size = 38.dp,
                onClick = onCustomizeClick
            )
            LiquidGlassCircleButton(
                icon = AuroraIcons.Grid,
                contentDescription = "Tools Hub",
                size = 38.dp,
                active = activeTab == "tools",
                onClick = onToolsClick
            )
        }

        // Centered crystal-clear refractive capsule navigation bar
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .height(44.dp)
                .liquidGlass(
                    shape = CircleShape,
                    opacity = (AuroraState.glassOpacity * 0.90f).coerceIn(0.16f, 0.42f),
                    borderAlpha = 0.78f
                )
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            NAV_ITEMS.forEach { item ->
                val selected = activeTab == item.id
                val pillFill by animateColorAsState(
                    targetValue = if (selected) Color.White.copy(alpha = 0.34f) else Color.Transparent,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "navPillFill"
                )
                val interaction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(CircleShape)
                        .background(pillFill, CircleShape)
                        .then(
                            if (selected) {
                                Modifier.border(
                                    1.dp,
                                    Brush.linearGradient(
                                        0f to Color.White.copy(alpha = 0.92f),
                                        1f to Color.White.copy(alpha = 0.35f)
                                    ),
                                    CircleShape
                                )
                            } else Modifier
                        )
                        .clickable(interactionSource = interaction, indication = null) {
                            onTabSelected(item.id)
                        }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    GlassText(
                        text = item.label,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) Color.White else Color.White.copy(alpha = 0.84f),
                        maxLines = 1
                    )
                }
            }
        }

        // Right-side Settings gear + Account avatar glass circles
        Row(
            modifier = Modifier.align(Alignment.CenterEnd),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiquidGlassCircleButton(
                icon = AuroraIcons.Settings,
                contentDescription = "Settings",
                size = 38.dp,
                active = activeTab == "settings",
                onClick = onSettingsClick
            )
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .liquidGlass(shape = CircleShape, opacity = 0.30f, borderAlpha = 0.88f)
                    .clickable { onAccountClick() },
                contentAlignment = Alignment.Center
            ) {
                if (avatarBitmap != null) {
                    Image(
                        bitmap = avatarBitmap.asImageBitmap(),
                        contentDescription = "Account",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                    )
                } else {
                    Icon(
                        imageVector = AuroraIcons.User,
                        contentDescription = "Account",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}
