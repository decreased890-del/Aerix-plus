package git.artdeell.mojo.aerix.compose

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
    val cs = MaterialTheme.colorScheme
    var query by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf("all") }

    val filtered = remember(items, query, filterMode) {
        val q = query.trim().lowercase()
        items.filter { item ->
            val isVanilla = item.versionBadge.contains("vanilla", true) || item.meta.contains("vanilla", true)
            val matchesFilter = when (filterMode) {
                "vanilla" -> isVanilla
                "modded" -> !isVanilla
                else -> true
            }
            val matchesQuery = q.isEmpty()
                || item.title.lowercase().contains(q)
                || item.versionBadge.lowercase().contains(q)
                || item.meta.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Row 1: Title + count pill + Install button (never crowds on phones!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Instances",
                    color = cs.onSurface,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(cs.surfaceContainerHigh)
                        .padding(horizontal = 9.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${items.size}",
                        color = cs.onSurfaceVariant,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Button(
                onClick = onNewInstance,
                shape = RoundedCornerShape(11.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = cs.primary,
                    contentColor = cs.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Icon(
                    imageVector = AuroraIcons.Plus,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Install",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Row 2: Roomy Search + Segmented Filter Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LiquidGlassSearchBar(
                query = query,
                placeholder = "Search instances…",
                onQueryChange = { query = it },
                modifier = Modifier.weight(1f).height(38.dp)
            )

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(cs.surfaceContainerHigh)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                LibraryFilterChip("All", filterMode == "all") { filterMode = "all" }
                LibraryFilterChip("Vanilla", filterMode == "vanilla") { filterMode = "vanilla" }
                LibraryFilterChip("Modded", filterMode == "modded") { filterMode = "modded" }
            }
        }

        if (filtered.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = cs.surfaceContainer,
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = AuroraIcons.Folder,
                        contentDescription = null,
                        tint = cs.onSurfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.size(38.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (items.isEmpty()) "No installed instances" else "No matching instances",
                        color = cs.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (items.isEmpty()) "Tap + Install to create your first instance."
                        else "Try clearing your search or changing filters.",
                        color = cs.onSurfaceVariant,
                        fontSize = 12.5.sp
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 250.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 74.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.id }) { item ->
                    Surface(
                        onClick = { onPlayItem(item.id) },
                        shape = RoundedCornerShape(20.dp),
                        color = if (item.isSelected) cs.secondaryContainer.copy(alpha = 0.78f) else cs.surfaceContainer.copy(alpha = AuroraState.glassOpacity.coerceIn(0.76f, 0.96f)),
                        border = if (item.isSelected) BorderStroke(1.5.dp, cs.primary) else null,
                        shadowElevation = if (item.isSelected) 6.dp else 4.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (item.iconBitmap != null) {
                                    Image(
                                        bitmap = item.iconBitmap.asImageBitmap(),
                                        contentDescription = item.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(11.dp))
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(cs.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = AuroraIcons.Layers,
                                            contentDescription = null,
                                            tint = cs.onPrimaryContainer,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        color = cs.onSurface,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = listOf(item.versionBadge, item.meta)
                                            .filter { it.isNotBlank() }
                                            .joinToString(" · "),
                                        color = cs.onSurfaceVariant,
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (item.isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(cs.primaryContainer)
                                            .padding(horizontal = 9.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = "Active",
                                            color = cs.onPrimaryContainer,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.width(1.dp))
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        onClick = { onEditItem(item.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = cs.surfaceContainerHigh,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = AuroraIcons.Edit,
                                                contentDescription = "Edit",
                                                tint = cs.onSurface,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Button(
                                        onClick = { onPlayItem(item.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = cs.primary,
                                            contentColor = cs.onPrimary
                                        ),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = AuroraIcons.Play,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Play",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) cs.secondaryContainer else Color.Transparent
    ) {
        Text(
            text = label,
            color = if (selected) cs.onSecondaryContainer else cs.onSurfaceVariant,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
        )
    }
}
