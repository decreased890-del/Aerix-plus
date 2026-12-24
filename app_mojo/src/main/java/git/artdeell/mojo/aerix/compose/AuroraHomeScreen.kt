package git.artdeell.mojo.aerix.compose

import android.graphics.Bitmap
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class AuroraInstanceItem(
    val index: Int,
    val name: String,
    val versionBadge: String,
    val subtitle: String,
    val iconBitmap: Bitmap?
)

/**
 * Observable bridge connecting MainMenuFragment's real Instances data to the Aerix Deck Home screen.
 */
object AuroraHomeBridge {
    interface IndexListener { fun onSelect(index: Int) }

    var items by mutableStateOf<List<AuroraInstanceItem>>(emptyList())
    var selectedIndex by mutableStateOf(0)
    var isLoading by mutableStateOf(true)

    @JvmStatic
    fun updateData(newItems: List<AuroraInstanceItem>, selected: Int) {
        items = newItems
        selectedIndex = selected
        isLoading = false
    }

    @JvmStatic
    fun updateSelected(index: Int) {
        selectedIndex = index
    }

    @JvmStatic
    fun bind(
        composeView: ComposeView,
        onSelectInstance: IndexListener,
        onPlay: Runnable,
        onEditInstance: Runnable,
        onCreateInstance: Runnable
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraHomeScreen(
                    items = items,
                    selectedIndex = selectedIndex,
                    isLoading = isLoading,
                    onSelectInstance = { onSelectInstance.onSelect(it) },
                    onPlay = { onPlay.run() },
                    onEditInstance = { onEditInstance.run() },
                    onCreateInstance = { onCreateInstance.run() }
                )
            }
        }
    }
}

@Composable
fun AuroraHomeScreen(
    items: List<AuroraInstanceItem>,
    selectedIndex: Int,
    isLoading: Boolean,
    onSelectInstance: (Int) -> Unit,
    onPlay: () -> Unit,
    onEditInstance: () -> Unit,
    onCreateInstance: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val selectedItem = items.getOrNull(selectedIndex) ?: items.firstOrNull()
    val avatar = remember(AuroraState.accountName) { AuroraNavBridge.avatarFn?.invoke() }
    val cardAlpha = if (AuroraState.hasCustomBackground) 0.86f else 1f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Minimal header: Aerix Plus wordmark + compact top-right account pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Aerix Plus",
                color = cs.onSurface,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp
            )

            // Compact Account switcher pill
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(cs.surfaceContainer.copy(alpha = cardAlpha))
                    .border(0.75.dp, cs.outlineVariant.copy(alpha = 0.55f), CircleShape)
                    .clickable { AuroraNavBridge.accountHandler?.invoke() }
                    .padding(start = 6.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (avatar != null) {
                    Image(
                        bitmap = avatar.asImageBitmap(),
                        contentDescription = "Account",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(cs.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = AuroraIcons.Person,
                            contentDescription = "Account",
                            tint = cs.onSecondaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = AuroraState.accountName,
                    color = cs.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Main Asymmetric Bento Row: Left Hero Instance Card + Right 2x2 Shortcut Grid
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // LEFT: Active Instance Hero Card
            val heroShape = RoundedCornerShape(24.dp)
            val heroBrush = Brush.radialGradient(
                colors = listOf(
                    cs.primary.copy(alpha = if (isDark) 0.16f else 0.12f),
                    Color.Transparent
                ),
                center = Offset(720f, 380f),
                radius = 540f
            )
            Box(
                modifier = Modifier
                    .weight(0.60f)
                    .fillMaxHeight()
                    .clip(heroShape)
                    .background(cs.surfaceContainer.copy(alpha = cardAlpha))
                    .background(heroBrush)
                    .border(0.75.dp, cs.outlineVariant.copy(alpha = 0.50f), heroShape)
                    .padding(20.dp)
            ) {
                if (isLoading) {
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                            color = cs.primary
                        )
                        Text(
                            text = "Loading instances…",
                            color = cs.onSurfaceVariant,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                // Active badge pill
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(
                                            if (selectedItem != null) cs.primaryContainer.copy(alpha = 0.72f)
                                            else cs.surfaceContainerHigh
                                        )
                                        .padding(horizontal = 11.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (selectedItem != null) {
                                            "ACTIVE · ${selectedItem.versionBadge.ifBlank { "MINECRAFT" }.uppercase()}"
                                        } else {
                                            "GET STARTED"
                                        },
                                        color = if (selectedItem != null) cs.onPrimaryContainer else cs.onSurfaceVariant,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 0.5.sp,
                                        maxLines = 1
                                    )
                                }

                                Text(
                                    text = selectedItem?.name ?: "Create Your First Instance",
                                    color = cs.onSurface,
                                    fontSize = 26.sp,
                                    lineHeight = 30.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.4).sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Text(
                                    text = selectedItem?.subtitle?.ifBlank { "Ready to launch" }
                                        ?: "Pick Vanilla, Fabric, Forge, NeoForge or import a modpack.",
                                    color = cs.onSurfaceVariant,
                                    fontSize = 13.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Action pills inside Hero card
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = if (selectedItem != null) onPlay else onCreateInstance,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = cs.primary,
                                        contentColor = cs.onPrimary
                                    ),
                                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 0.dp),
                                    modifier = Modifier.height(44.dp)
                                ) {
                                    Icon(
                                        imageVector = if (selectedItem != null) AuroraIcons.Play else AuroraIcons.Plus,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (selectedItem != null) "PLAY" else "Create",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.4.sp
                                    )
                                }

                                if (selectedItem != null) {
                                    HeroSecondaryPill(
                                        icon = AuroraIcons.Edit,
                                        label = "Edit",
                                        onClick = onEditInstance
                                    )
                                    HeroSecondaryPill(
                                        icon = AuroraIcons.Download,
                                        label = "Mods",
                                        onClick = { AuroraNavBridge.tabHandler?.invoke("discover") }
                                    )
                                }
                            }
                        }

                        // Right artwork inside Hero card
                        if (selectedItem?.iconBitmap != null) {
                            Image(
                                bitmap = selectedItem.iconBitmap.asImageBitmap(),
                                contentDescription = selectedItem.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(104.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .border(1.dp, cs.outlineVariant.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(cs.primaryContainer.copy(alpha = 0.65f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = AuroraIcons.Layers,
                                    contentDescription = null,
                                    tint = cs.onPrimaryContainer,
                                    modifier = Modifier.size(44.dp)
                                )
                            }
                        }
                    }
                }
            }

            // RIGHT: 2x2 Bento Quick-Launch Grid
            Column(
                modifier = Modifier
                    .weight(0.40f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BentoTile(
                        title = "Discover",
                        subtitle = "Modrinth & CF",
                        icon = AuroraIcons.Download,
                        chipBg = if (isDark) Color(0xFF1D414A) else Color(0xFFD0ECF2),
                        chipFg = if (isDark) Color(0xFF8BE2F0) else Color(0xFF0E535E),
                        cardAlpha = cardAlpha,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { AuroraNavBridge.tabHandler?.invoke("discover") }
                    )
                    BentoTile(
                        title = "Servers",
                        subtitle = "Live ping",
                        icon = AuroraIcons.Globe,
                        chipBg = if (isDark) Color(0xFF1F422D) else Color(0xFFD4EEDB),
                        chipFg = if (isDark) Color(0xFF8EE5A8) else Color(0xFF17552B),
                        cardAlpha = cardAlpha,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { AuroraNavBridge.tabHandler?.invoke("servers") }
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BentoTile(
                        title = "Aerix AI",
                        subtitle = "Chat & Voice",
                        icon = AuroraIcons.Sparkle,
                        chipBg = if (isDark) Color(0xFF392B57) else Color(0xFFE7DEFB),
                        chipFg = if (isDark) Color(0xFFCBB6FF) else Color(0xFF4A3185),
                        cardAlpha = cardAlpha,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { AuroraNavBridge.tabHandler?.invoke("ai") }
                    )
                    BentoTile(
                        title = "Tools",
                        subtitle = "9 utilities",
                        icon = AuroraIcons.Grid,
                        chipBg = if (isDark) Color(0xFF4A371A) else Color(0xFFFBE7C6),
                        chipFg = if (isDark) Color(0xFFFFD085) else Color(0xFF6B470D),
                        cardAlpha = cardAlpha,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { AuroraNavBridge.toolsHandler?.invoke() }
                    )
                }
            }
        }

        // Bottom QUICK SWITCH horizontal strip
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "QUICK SWITCH",
                color = cs.onSurfaceVariant,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { inst ->
                    val isSel = inst.index == selectedIndex
                    Row(
                        modifier = Modifier
                            .height(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isSel) cs.secondaryContainer.copy(alpha = 0.78f)
                                else cs.surfaceContainer.copy(alpha = cardAlpha)
                            )
                            .border(
                                width = if (isSel) 1.5.dp else 0.75.dp,
                                color = if (isSel) cs.primary else cs.outlineVariant.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectInstance(inst.index) }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (inst.iconBitmap != null) {
                            Image(
                                bitmap = inst.iconBitmap.asImageBitmap(),
                                contentDescription = inst.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            )
                        } else {
                            Icon(
                                imageVector = AuroraIcons.Layers,
                                contentDescription = null,
                                tint = if (isSel) cs.primary else cs.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = inst.name,
                            color = if (isSel) cs.onSecondaryContainer else cs.onSurface,
                            fontSize = 12.5.sp,
                            fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }

                // + New instance pill
                Row(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Transparent)
                        .border(1.dp, cs.outlineVariant.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
                        .clickable(onClick = onCreateInstance)
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = AuroraIcons.Plus,
                        contentDescription = "New instance",
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "New",
                        color = cs.onSurfaceVariant,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroSecondaryPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(cs.surfaceContainerHigh)
            .border(0.75.dp, cs.outlineVariant.copy(alpha = 0.50f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = cs.onSurface,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            color = cs.onSurface,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun BentoTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    chipBg: Color,
    chipFg: Color,
    cardAlpha: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bentoScale"
    )
    Column(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(22.dp))
            .background(cs.surfaceContainer.copy(alpha = cardAlpha))
            .border(0.75.dp, cs.outlineVariant.copy(alpha = 0.48f), RoundedCornerShape(22.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(chipBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = chipFg,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            color = cs.onSurface,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
        Text(
            text = subtitle,
            color = cs.onSurfaceVariant,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
