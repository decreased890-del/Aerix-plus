package git.artdeell.mojo.aerix.compose

import android.graphics.Bitmap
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class AuroraLibraryCardItem(
    val id: String,
    val title: String,
    val versionBadge: String,
    val meta: String,
    val isSelected: Boolean,
    val iconBitmap: Bitmap?
)

object AuroraLibraryBridge {
    interface ItemActionListener { fun onAction(itemId: String) }

    var items by mutableStateOf<List<AuroraLibraryCardItem>>(emptyList())
    var countLabel by mutableStateOf("")

    @JvmStatic
    fun updateData(newItems: List<AuroraLibraryCardItem>) {
        items = newItems
        countLabel = "${newItems.size} instances"
    }

    @JvmStatic
    fun bind(
        composeView: ComposeView,
        onNewInstance: Runnable,
        onPlayItem: ItemActionListener,
        onEditItem: ItemActionListener
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraLibraryScreen(
                    items = items,
                    onNewInstance = { onNewInstance.run() },
                    onPlayItem = { onPlayItem.onAction(it) },
                    onEditItem = { onEditItem.onAction(it) }
                )
            }
        }
    }
}

@Composable
fun AuroraLibraryScreen(
    items: List<AuroraLibraryCardItem>,
    onNewInstance: () -> Unit,
    onPlayItem: (String) -> Unit,
    onEditItem: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(items, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) items
        else items.filter {
            it.title.lowercase().contains(q) || it.versionBadge.lowercase().contains(q) || it.meta.lowercase().contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 68.dp, start = 22.dp, end = 22.dp, bottom = 14.dp)
    ) {
        // Floating clear glass search pill + coral + New Instance button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LiquidGlassSearchBar(
                query = query,
                placeholder = "Search instances...",
                onQueryChange = { query = it },
                modifier = Modifier.width(280.dp)
            )
            CoralGlassButton(
                text = "New Instance",
                leadingIcon = AuroraIcons.Plus,
                height = 42.dp,
                horizontalPadding = 18.dp,
                fontSize = 13.sp,
                onClick = onNewInstance
            )
            Spacer(modifier = Modifier.weight(1f))
            LiquidGlassPill(text = "${filtered.size} instances")
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                LiquidGlassCard(cornerRadius = 24.dp, contentPadding = PaddingValues(28.dp)) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassText(
                            text = if (query.isEmpty()) "No instances yet" else "No matching instances",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        CoralGlassButton(
                            text = "CREATE INSTANCE",
                            leadingIcon = AuroraIcons.Plus,
                            height = 42.dp,
                            onClick = onNewInstance
                        )
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 230.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.id }) { card ->
                    AuroraLibraryInstanceCard(
                        item = card,
                        onPlay = { onPlayItem(card.id) },
                        onEdit = { onEditItem(card.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AuroraLibraryInstanceCard(
    item: AuroraLibraryCardItem,
    onPlay: () -> Unit,
    onEdit: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    val rimBrush = if (item.isSelected) {
        Brush.linearGradient(
            0f to Color.White.copy(alpha = 0.96f),
            1f to AuroraState.preset.accentSecondary.copy(alpha = 0.90f)
        )
    } else {
        Brush.linearGradient(
            0f to Color.White.copy(alpha = 0.72f),
            1f to Color.White.copy(alpha = 0.30f)
        )
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(166.dp)
            .clip(shape)
            .border(if (item.isSelected) 1.8.dp else 1.dp, rimBrush, shape)
            .clickable { onPlay() }
    ) {
        if (item.iconBitmap != null) {
            Image(
                bitmap = item.iconBitmap.asImageBitmap(),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            0f to AuroraState.preset.skyTop.copy(alpha = 0.75f),
                            1f to AuroraState.preset.waterDeep.copy(alpha = 0.85f)
                        )
                    )
            )
        }

        // True transparent liquid glass footer strip (sky & art shine straight through!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        0f to Color.White.copy(alpha = 0.14f),
                        1f to Color(0xFF0A1D24).copy(alpha = 0.56f)
                    )
                )
                .border(
                    width = 0.5.dp,
                    color = Color.White.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                GlassText(
                    text = item.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f))
                            .border(0.7.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        GlassText(
                            text = item.versionBadge,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                    GlassText(
                        text = item.meta,
                        fontSize = 10.5.sp,
                        color = Color.White.copy(alpha = 0.82f),
                        maxLines = 1
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            LiquidGlassCircleButton(
                icon = AuroraIcons.Play,
                contentDescription = "Play",
                size = 34.dp,
                active = item.isSelected,
                onClick = onPlay
            )
            Spacer(modifier = Modifier.width(6.dp))
            LiquidGlassCircleButton(
                icon = AuroraIcons.Settings,
                contentDescription = "Edit Instance",
                size = 34.dp,
                onClick = onEdit
            )
        }
    }
}
