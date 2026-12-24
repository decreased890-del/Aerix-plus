package git.artdeell.mojo.aerix.compose

import android.graphics.Bitmap
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private fun lerpF(start: Float, stop: Float, fraction: Float): Float {
    return start + (stop - start) * fraction
}

data class AuroraInstanceItem(
    val index: Int,
    val name: String,
    val versionBadge: String,
    val subtitle: String,
    val iconBitmap: Bitmap?
)

/**
 * Observable bridge connecting MainMenuFragment's real Instances data to AuroraHomeScreen.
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
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 64.dp, bottom = 20.dp)
    ) {
        if (items.isEmpty() && !isLoading) {
            // Empty state: clean floating glass portal card
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                LiquidGlassCard(
                    cornerRadius = 28.dp,
                    highlightBorder = true,
                    contentPadding = PaddingValues(horizontal = 36.dp, vertical = 28.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .liquidGlass(shape = RoundedCornerShape(18.dp), opacity = 0.36f),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = AuroraIcons.Plus,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        GlassText(
                            text = "Create your first world",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        GlassText(
                            text = "Pick Vanilla, Fabric, NeoForge, Forge, or Quilt.",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.80f)
                        )
                        CoralGlassButton(
                            text = "NEW INSTANCE",
                            leadingIcon = AuroraIcons.Plus,
                            onClick = onCreateInstance
                        )
                    }
                }
            }
            return@Box
        }

        if (items.isNotEmpty()) {
            val safeInitial = selectedIndex.coerceIn(0, items.lastIndex)
            val pagerState = rememberPagerState(
                initialPage = safeInitial,
                pageCount = { items.size }
            )
            val scope = rememberCoroutineScope()

            LaunchedEffect(selectedIndex, items.size) {
                val target = selectedIndex.coerceIn(0, items.lastIndex)
                if (pagerState.currentPage != target && !pagerState.isScrollInProgress) {
                    pagerState.animateScrollToPage(
                        target,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                    )
                }
            }

            LaunchedEffect(pagerState.settledPage, items.size) {
                val idx = pagerState.settledPage.coerceIn(0, items.lastIndex)
                if (idx != selectedIndex) {
                    onSelectInstance(idx)
                }
            }

            LaunchedEffect(pagerState.currentPage, pagerState.currentPageOffsetFraction) {
                val norm = if (items.size <= 1) 0f
                else ((pagerState.currentPage + pagerState.currentPageOffsetFraction) / items.lastIndex.toFloat()) * 2f - 1f
                AuroraBackdropBridge.parallaxOffset = norm.coerceIn(-1f, 1f)
            }

            val current = items[pagerState.currentPage.coerceIn(0, items.lastIndex)]

            // Sculptural 3D-depth horizontal instance portal carousel (center-stage!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(bottom = 26.dp),
                contentAlignment = Alignment.Center
            ) {
                HorizontalPager(
                    state = pagerState,
                    pageSize = PageSize.Fixed(186.dp),
                    contentPadding = PaddingValues(horizontal = 240.dp),
                    pageSpacing = 22.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                ) { page ->
                    val item = items[page]
                    val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                    val absOffset = pageOffset.absoluteValue.coerceIn(0f, 2f)
                    val isFocused = absOffset < 0.35f

                    val cardScale = lerpF(1.06f, 0.78f, (absOffset / 1.4f).coerceIn(0f, 1f))
                    val cardAlpha = lerpF(1f, 0.56f, (absOffset / 1.6f).coerceIn(0f, 1f))
                    val rotY = if (AuroraState.parallaxCarousel) {
                        (pageOffset * 16f).coerceIn(-24f, 24f)
                    } else 0f

                    InstancePortalTile(
                        item = item,
                        isFocused = isFocused,
                        modifier = Modifier
                            .size(186.dp)
                            .graphicsLayer {
                                scaleX = cardScale
                                scaleY = cardScale
                                alpha = cardAlpha
                                rotationY = rotY
                                cameraDistance = 14f * density
                            }
                            .clickable {
                                if (page == pagerState.currentPage) {
                                    onEditInstance()
                                } else {
                                    scope.launch {
                                        pagerState.animateScrollToPage(page)
                                    }
                                }
                            }
                    )
                }
            }

            // Bottom-left: Selected instance title + live status dot & playtime/last played
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 28.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    GlassText(
                        text = current.name,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(AuroraState.preset.accentSecondary)
                        )
                        GlassText(
                            text = "${current.versionBadge}  •  ${current.subtitle}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        LiquidGlassPill(
                            text = "Edit",
                            icon = AuroraIcons.Edit,
                            onClick = onEditInstance
                        )
                    }
                }

                // Bottom-right: Iconic glowing coral-gold Liquid Glass PLAY capsule!
                CoralGlassButton(
                    text = "PLAY",
                    trailingIcon = AuroraIcons.Play,
                    height = 54.dp,
                    horizontalPadding = 34.dp,
                    fontSize = 16.sp,
                    onClick = onPlay
                )
            }
        }
    }
}

@Composable
private fun InstancePortalTile(
    item: AuroraInstanceItem,
    isFocused: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(28.dp)
    val rimBrush = if (isFocused) {
        Brush.linearGradient(
            0f to Color.White.copy(alpha = 0.96f),
            0.5f to Color.White.copy(alpha = 0.48f),
            1f to AuroraState.preset.accentSecondary.copy(alpha = 0.92f)
        )
    } else {
        Brush.linearGradient(
            0f to Color.White.copy(alpha = 0.56f),
            1f to Color.White.copy(alpha = 0.22f)
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    0f to Color.White.copy(alpha = 0.26f),
                    1f to Color(0xFF0E2630).copy(alpha = 0.42f)
                ),
                shape
            )
            .border(if (isFocused) 2.dp else 1.dp, rimBrush, shape)
    ) {
        if (item.iconBitmap != null) {
            Image(
                bitmap = item.iconBitmap.asImageBitmap(),
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Subtle atmospheric placeholder cube badge
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            0f to AuroraState.preset.skyTop.copy(alpha = 0.8f),
                            1f to AuroraState.preset.waterDeep.copy(alpha = 0.85f)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = AuroraIcons.Layers,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        // Crystal-clear refractive gradient scrim along bottom for crisp legibility
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.62f)
                    )
                )
        )

        // Subtle glass glare diagonal highlight across top edge
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        0f to Color.White.copy(alpha = if (isFocused) 0.30f else 0.16f),
                        1f to Color.Transparent
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            GlassText(
                text = item.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            GlassText(
                text = item.versionBadge,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.84f),
                maxLines = 1
            )
        }
    }
}
