package git.artdeell.mojo.aerix.compose

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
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
    val glowColor = cs.primary.copy(alpha = if (isDark) 0.18f else 0.14f)

    // Mathematically tuned for real 360dp-tall landscape Android phones with zero clipping:
    // Top pad 10 + header 34 + gap 10 + bento (~234) + gap 10 + strip (50) + bottom pad 10 = ~358dp
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Slim Header Row: Aerix Plus wordmark + compact Account pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Aerix Plus",
                color = cs.onSurface,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp
            )

            Surface(
                onClick = { AuroraNavBridge.accountHandler?.invoke() },
                shape = CircleShape,
                color = cs.surfaceContainer.copy(alpha = cardAlpha)
            ) {
                Row(
                    modifier = Modifier.padding(start = 4.dp, end = 11.dp, top = 3.dp, bottom = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    if (avatar != null) {
                        Image(
                            bitmap = avatar.asImageBitmap(),
                            contentDescription = "Account",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(cs.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = AuroraIcons.Person,
                                contentDescription = "Account",
                                tint = cs.onSecondaryContainer,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    Text(
                        text = AuroraState.accountName,
                        color = cs.onSurface,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Main Asymmetric Bento Row: borderless layered tonal surfaces
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // LEFT: Active Instance Hero Card with responsive radial glow
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = cs.surfaceContainer.copy(alpha = cardAlpha),
                modifier = Modifier
                    .weight(0.58f)
                    .fillMaxHeight()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(glowColor, Color.Transparent),
                                    center = Offset(size.width * 0.86f, size.height * 0.78f),
                                    radius = size.maxDimension * 0.65f
                                ),
                                radius = size.maxDimension * 0.65f,
                                center = Offset(size.width * 0.86f, size.height * 0.78f)
                            )
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    if (isLoading) {
                        Row(
                            modifier = Modifier.align(Alignment.Center),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = cs.primary
                            )
                            Text(
                                text = "Loading instances…",
                                color = cs.onSurfaceVariant,
                                fontSize = 13.sp
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(
                                                if (selectedItem != null) cs.primaryContainer
                                                else cs.surfaceContainerHigh
                                            )
                                            .padding(horizontal = 9.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = if (selectedItem != null) {
                                                "ACTIVE · ${selectedItem.versionBadge.ifBlank { "MINECRAFT" }.uppercase()}"
                                            } else {
                                                "GET STARTED"
                                            },
                                            color = if (selectedItem != null) cs.onPrimaryContainer else cs.onSurfaceVariant,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            letterSpacing = 0.5.sp,
                                            maxLines = 1
                                        )
                                    }

                                    Text(
                                        text = selectedItem?.name ?: "Create First Instance",
                                        color = cs.onSurface,
                                        fontSize = 21.sp,
                                        lineHeight = 25.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = (-0.3).sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Text(
                                        text = selectedItem?.subtitle?.ifBlank { "Ready to launch" }
                                            ?: "Vanilla, Fabric, Forge, NeoForge or modpack",
                                        color = cs.onSurfaceVariant,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                // Action buttons pinned cleanly at bottom of Hero card
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Button(
                                        onClick = if (selectedItem != null) onPlay else onCreateInstance,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = cs.primary,
                                            contentColor = cs.onPrimary
                                        ),
                                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 0.dp),
                                        modifier = Modifier.height(38.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (selectedItem != null) AuroraIcons.Play else AuroraIcons.Plus,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (selectedItem != null) "PLAY" else "Create",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.4.sp
                                        )
                                    }

                                    if (selectedItem != null) {
                                        HeroActionChip(
                                            icon = AuroraIcons.Edit,
                                            label = "Edit",
                                            onClick = onEditInstance
                                        )
                                        HeroActionChip(
                                            icon = AuroraIcons.Download,
                                            label = "Mods",
                                            onClick = { AuroraNavBridge.tabHandler?.invoke("discover") }
                                        )
                                    }
                                }
                            }

                            // Compact right artwork (76dp — never crowds text on phones!)
                            if (selectedItem?.iconBitmap != null) {
                                Image(
                                    bitmap = selectedItem.iconBitmap.asImageBitmap(),
                                    contentDescription = selectedItem.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(76.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(74.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(cs.primaryContainer.copy(alpha = 0.7f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = AuroraIcons.Layers,
                                        contentDescription = null,
                                        tint = cs.onPrimaryContainer,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // RIGHT: Compact 2x2 Bento Grid (fits effortlessly inside ~200dp height!)
            Column(
                modifier = Modifier
                    .weight(0.42f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BentoTile(
                        title = "Discover",
                        subtitle = "Mods & packs",
                        icon = AuroraIcons.Download,
                        chipBg = if (isDark) Color(0xFF1A3F48) else Color(0xFFD0ECF2),
                        chipFg = if (isDark) Color(0xFF8BE2F0) else Color(0xFF0E535E),
                        cardAlpha = cardAlpha,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { AuroraNavBridge.tabHandler?.invoke("discover") }
                    )
                    BentoTile(
                        title = "Servers",
                        subtitle = "Live ping",
                        icon = AuroraIcons.Globe,
                        chipBg = if (isDark) Color(0xFF1D402B) else Color(0xFFD4EEDB),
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BentoTile(
                        title = "Aerix AI",
                        subtitle = "Chat & Voice",
                        icon = AuroraIcons.Sparkle,
                        chipBg = if (isDark) Color(0xFF352852) else Color(0xFFE7DEFB),
                        chipFg = if (isDark) Color(0xFFCBB6FF) else Color(0xFF4A3185),
                        cardAlpha = cardAlpha,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { AuroraNavBridge.tabHandler?.invoke("ai") }
                    )
                    BentoTile(
                        title = "Tools",
                        subtitle = "9 utilities",
                        icon = AuroraIcons.Grid,
                        chipBg = if (isDark) Color(0xFF463418) else Color(0xFFFBE7C6),
                        chipFg = if (isDark) Color(0xFFFFD085) else Color(0xFF6B470D),
                        cardAlpha = cardAlpha,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { AuroraNavBridge.toolsHandler?.invoke() }
                    )
                }
            }
        }

        // Bottom QUICK SWITCH horizontal strip (compact 36dp pills)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "QUICK SWITCH",
                color = cs.onSurfaceVariant,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { inst ->
                    val isSel = inst.index == selectedIndex
                    Surface(
                        onClick = { onSelectInstance(inst.index) },
                        shape = RoundedCornerShape(11.dp),
                        color = if (isSel) cs.secondaryContainer else cs.surfaceContainer.copy(alpha = cardAlpha),
                        border = if (isSel) BorderStroke(1.5.dp, cs.primary) else null,
                        modifier = Modifier.height(36.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            if (inst.iconBitmap != null) {
                                Image(
                                    bitmap = inst.iconBitmap.asImageBitmap(),
                                    contentDescription = inst.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                )
                            } else {
                                Icon(
                                    imageVector = AuroraIcons.Layers,
                                    contentDescription = null,
                                    tint = if (isSel) cs.primary else cs.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = inst.name,
                                color = if (isSel) cs.onSecondaryContainer else cs.onSurface,
                                fontSize = 12.sp,
                                fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }

                Surface(
                    onClick = onCreateInstance,
                    shape = RoundedCornerShape(11.dp),
                    color = cs.surfaceContainerHigh,
                    modifier = Modifier.height(36.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = AuroraIcons.Plus,
                            contentDescription = "New instance",
                            tint = cs.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "New",
                            color = cs.onSurface,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroActionChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = cs.surfaceContainerHigh,
        modifier = Modifier.height(38.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = cs.onSurface,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                color = cs.onSurface,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium
            )
        }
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
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = cs.surfaceContainer.copy(alpha = cardAlpha),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(chipBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = chipFg,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = title,
                color = cs.onSurface,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(
                text = subtitle,
                color = cs.onSurfaceVariant,
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
