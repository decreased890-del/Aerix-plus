package git.artdeell.mojo.aerix.compose

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp

/**
 * Slim 56dp vertical left icon rail for the Aerix Deck Material 3 Expressive design system.
 * Uses native Surface ink ripples, cutout-safe padding, and compact 36dp pills so it breathes
 * cleanly even on 360dp-tall landscape phones.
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(railBg)
            .displayCutoutPadding()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp),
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
}

@Composable
private fun RailIconItem(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val bg by animateColorAsState(
        targetValue = if (active) cs.primaryContainer else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "railBg"
    )
    val tint by animateColorAsState(
        targetValue = if (active) cs.onPrimaryContainer else cs.onSurfaceVariant,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "railTint"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = bg,
        modifier = Modifier.size(width = 42.dp, height = 36.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
