package git.artdeell.mojo.aerix.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView

/**
 * Shared Compose host for the full-bleed animated Aurora horizon backdrop behind all screens.
 * Automatically yields to the user's custom live video / image wallpaper when active.
 */
object AuroraBackdropBridge {
    var parallaxOffset by mutableFloatStateOf(0f)

    @JvmStatic
    fun bindBackdrop(composeView: ComposeView) {
        composeView.setContent {
            AuroraMaterialTheme {
                AnimatedVisibility(
                    visible = !AuroraState.hasCustomBackground,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    AuroraHorizonBackdrop(
                        preset = AuroraState.preset,
                        parallaxOffset = if (AuroraState.parallaxCarousel) parallaxOffset else 0f
                    )
                }
            }
        }
    }
}
