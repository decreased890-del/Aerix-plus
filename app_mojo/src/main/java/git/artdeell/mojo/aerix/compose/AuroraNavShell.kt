package git.artdeell.mojo.aerix.compose

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Floating bottom pill navigation dock for the AERIX Material 3 Expressive design system.
 * Frees the entire landscape wallpaper and hero card while delivering tactile spring-animated
 * pill feedback and native ink ripples across all 7 primary destinations.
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
    internal var avatarProvider: (() -> Bitmap?)? = null

    @JvmStatic
    fun setBackHandler(onBack: Runnable) {
        backHandler = { onBack.run() }
    }

    @JvmStatic
    fun openAccountMenu() {
        accountHandler?.invoke()
    }

    @JvmStatic
    fun openCustomizeMenu() {
        customizeHandler?.invoke()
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
        this.avatarProvider = { avatarProvider.getAvatar() }

        composeView.setContent {
            AuroraMaterialTheme {
                AerixFloatingBottomDock(
                    activeTab = AuroraState.activeNavTab,
                    onTabSelected = { onTabSelected.onTabSelected(it) },
                    onToolsClick = { onToolsClick.run() },
                    onSettingsClick = { onSettingsClick.run() }
                )
            }
        }
    }
}

private data class DockDestination(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
private fun AerixFloatingBottomDock(
    activeTab: String,
    onTabSelected: (String) -> Unit,
    onToolsClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val dockColor = if (isDark) {
        cs.surfaceContainerLow.copy(alpha = 0.92f)
    } else {
        cs.surfaceContainerLowest.copy(alpha = 0.94f)
    }

    val destinations = listOf(
        DockDestination("play", "Home", AuroraIcons.Home) { onTabSelected("play") },
        DockDestination("library", "Library", AuroraIcons.Layers) { onTabSelected("library") },
        DockDestination("discover", "Discover", AuroraIcons.Download) { onTabSelected("discover") },
        DockDestination("servers", "Servers", AuroraIcons.Globe) { onTabSelected("servers") },
        DockDestination("ai", "AI", AuroraIcons.Sparkle) { onTabSelected("ai") },
        DockDestination("tools", "Tools", AuroraIcons.Grid) { onToolsClick() },
        DockDestination("settings", "Settings", AuroraIcons.Settings) { onSettingsClick() }
    )

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = dockColor,
        tonalElevation = 4.dp,
        shadowElevation = 12.dp,
        modifier = Modifier
            .navigationBarsPadding()
            .displayCutoutPadding()
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            destinations.forEach { dest ->
                DockItem(
                    label = dest.label,
                    icon = dest.icon,
                    active = activeTab == dest.id,
                    onClick = dest.onClick
                )
            }
        }
    }
}

@Composable
private fun DockItem(
    label: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val bgColor by animateColorAsState(
        targetValue = if (active) cs.primary else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "dockPillBg"
    )
    val fgColor by animateColorAsState(
        targetValue = if (active) cs.onPrimary else cs.onSurfaceVariant,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "dockPillFg"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = bgColor,
        contentColor = fgColor,
        modifier = Modifier
            .height(42.dp)
            .widthIn(min = 52.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = fgColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                color = fgColor,
                fontSize = 9.5.sp,
                lineHeight = 11.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
        }
    }
}
