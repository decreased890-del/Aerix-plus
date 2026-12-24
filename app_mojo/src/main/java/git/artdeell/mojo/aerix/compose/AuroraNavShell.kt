package git.artdeell.mojo.aerix.compose

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp

/**
 * Slim 64dp vertical left icon rail for the Aerix Deck Material 3 Expressive design system.
 * Delivers instant 120Hz silky-smooth switching with spring-animated tonal indicators.
 */
object AuroraNavBridge {
    interface TabListener { fun onTabSelected(tabId: String) }
    interface AvatarProvider { fun getAvatar(): Bitmap? }

    internal var tabHandler: ((String) -> Unit)? = null
    internal var toolsHandler: (() -> Unit)? = null
    internal var settingsHandler: (() -> Unit)? = null
    internal var accountHandler: (() -> Unit)? = null
    internal var customizeHandler: (() -> Unit)? = null
    internal var backHandler: (() -> Unit)? = null
    internal var avatarFn: (() -> Bitmap?)? = null

    @JvmStatic
    fun setBackHandler(onBack: Runnable) {
        backHandler = { onBack.run() }
    }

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
        tabHandler = { onTabSelected.onTabSelected(it) }
        toolsHandler = { onToolsClick.run() }
        settingsHandler = { onSettingsClick.run() }
        accountHandler = { onAccountClick.run() }
        customizeHandler = { onCustomizeClick.run() }
        avatarFn = { avatarProvider.getAvatar() }

        composeView.setContent {
            AuroraMaterialTheme {
                AuroraLeftRail(
                    activeTab = AuroraState.activeNavTab,
                    onTabSelected = { onTabSelected.onTabSelected(it) },
                    onToolsClick = { onToolsClick.run() },
                    onSettingsClick = { onSettingsClick.run() }
                )
            }
        }
    }
}

private data class RailDestination(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
fun AuroraLeftRail(
    activeTab: String,
    onTabSelected: (String) -> Unit,
    onToolsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val railBg = if (AuroraState.hasCustomBackground) {
        cs.surfaceContainerLow.copy(alpha = 0.88f)
    } else {
        cs.surfaceContainerLow
    }

    val topDestinations = listOf(
        RailDestination("play", "Home", AuroraIcons.Home) { onTabSelected("play") },
        RailDestination("library", "Library", AuroraIcons.Layers) { onTabSelected("library") },
        RailDestination("discover", "Discover", AuroraIcons.Download) { onTabSelected("discover") },
        RailDestination("servers", "Servers", AuroraIcons.Globe) { onTabSelected("servers") },
        RailDestination("ai", "AI", AuroraIcons.Sparkle) { onTabSelected("ai") },
        RailDestination("tools", "Tools", AuroraIcons.Grid) { onToolsClick() }
    )

    Row(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(railBg)
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                topDestinations.forEach { dest ->
                    RailIconItem(
                        icon = dest.icon,
                        contentDescription = dest.label,
                        active = activeTab == dest.id,
                        onClick = dest.onClick
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            RailIconItem(
                icon = AuroraIcons.Settings,
                contentDescription = "Settings",
                active = activeTab == "settings",
                onClick = onSettingsClick
            )
        }

        // Razor-thin vertical divider separating the 64dp rail from the content canvas
        Box(
            modifier = Modifier
                .width(0.75.dp)
                .fillMaxHeight()
                .background(cs.outlineVariant.copy(alpha = 0.50f))
        )
    }
}

@Composable
private fun RailIconItem(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "railScale"
    )
    val bg by animateColorAsState(
        targetValue = if (active) cs.primaryContainer else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "railBg"
    )
    val tint by animateColorAsState(
        targetValue = if (active) cs.onPrimaryContainer else cs.onSurfaceVariant,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "railTint"
    )

    Box(
        modifier = Modifier
            .size(width = 48.dp, height = 42.dp)
            .scale(scale)
            .clip(RoundedCornerShape(14.dp))
            .background(bg, RoundedCornerShape(14.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(21.dp)
        )
    }
}
