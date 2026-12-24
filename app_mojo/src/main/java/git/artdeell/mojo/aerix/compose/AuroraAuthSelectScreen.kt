package git.artdeell.mojo.aerix.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object AuroraAuthSelectBridge {
    @JvmStatic
    fun bind(
        composeView: ComposeView,
        onMicrosoft: Runnable,
        onElyBy: Runnable,
        onLocal: Runnable,
        onBack: Runnable
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraAuthSelectScreen(
                    onMicrosoft = { onMicrosoft.run() },
                    onElyBy = { onElyBy.run() },
                    onLocal = { onLocal.run() },
                    onBack = { onBack.run() }
                )
            }
        }
    }
}

@Composable
private fun AuroraAuthSelectScreen(
    onMicrosoft: () -> Unit,
    onElyBy: () -> Unit,
    onLocal: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 24.dp, end = 24.dp, top = 14.dp, bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiquidGlassCircleButton(
                icon = AuroraIcons.Back,
                contentDescription = "Back",
                size = 40.dp,
                onClick = onBack
            )
            Spacer(Modifier.width(12.dp))
            Column {
                GlassText("Sign In", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                GlassText(
                    "Connect a Minecraft account to launch & sync skins",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AuthPortalCard(
                title = "Microsoft Account",
                badge = "OFFICIAL",
                description = "Recommended for licensed Minecraft Java Edition, Realms, and online servers.",
                cta = "Continue with Microsoft",
                tint = Color(0xFF42A5F5),
                primary = true,
                modifier = Modifier.weight(1f),
                onClick = onMicrosoft
            )
            AuthPortalCard(
                title = "Ely.by",
                badge = "ALT AUTH",
                description = "Sign in with your Ely.by profile for custom skins and supported servers.",
                cta = "Sign in with Ely.by",
                tint = Color(0xFF63D492),
                primary = false,
                modifier = Modifier.weight(1f),
                onClick = onElyBy
            )
            AuthPortalCard(
                title = "Offline / Local",
                badge = "LOCAL",
                description = "Create a local player profile for singleplayer testing and LAN worlds.",
                cta = "Create Offline Profile",
                tint = Color(0xFFFFB86C),
                primary = false,
                modifier = Modifier.weight(1f),
                onClick = onLocal
            )
        }
    }
}

@Composable
private fun AuthPortalCard(
    title: String,
    badge: String,
    description: String,
    cta: String,
    tint: Color,
    primary: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    LiquidGlassCard(
        cornerRadius = 26.dp,
        opacity = if (primary) (AuroraState.glassOpacity * 1.15f).coerceIn(0.20f, 0.46f)
        else (AuroraState.glassOpacity * 0.85f).coerceIn(0.14f, 0.38f),
        highlightBorder = primary,
        onClick = onClick,
        modifier = modifier,
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(tint.copy(alpha = 0.65f), tint.copy(alpha = 0.25f))))
                        .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AuroraIcons.User,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
                LiquidGlassPill(text = badge, accentTint = tint)
            }

            GlassText(title, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            GlassText(
                description,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.80f),
                maxLines = 4
            )
            Spacer(Modifier.height(6.dp))
            if (primary) {
                CoralGlassButton(
                    text = cta,
                    height = 42.dp,
                    horizontalPadding = 16.dp,
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onClick
                )
            } else {
                LiquidGlassPill(
                    text = cta,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onClick
                )
            }
        }
    }
}
