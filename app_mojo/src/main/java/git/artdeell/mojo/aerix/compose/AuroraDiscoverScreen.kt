package git.artdeell.mojo.aerix.compose

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

data class AuroraDiscoverItem(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String?,
    val apiSource: Int,
    val isModpack: Boolean,
    val contentType: String
)

data class AuroraFilterState(
    val sortBy: String = "relevance",
    val loader: String = "",
    val mcVersion: String = "",
    val category: String = ""
)

object AuroraDiscoverBridge {
    interface SearchListener { fun onSearch(query: String, contentType: String, filter: AuroraFilterState) }
    interface ItemClickListener { fun onClick(item: AuroraDiscoverItem) }

    var items by mutableStateOf<List<AuroraDiscoverItem>>(emptyList())
    var loading by mutableStateOf(false)
    var errorMsg by mutableStateOf("")
    var contentType by mutableStateOf("mod")
    var filterState by mutableStateOf(AuroraFilterState())
    var hasMore by mutableStateOf(false)

    @JvmStatic
    fun setState(newItems: List<AuroraDiscoverItem>, isLoading: Boolean, error: String, canLoadMore: Boolean) {
        items = newItems
        loading = isLoading
        errorMsg = error
        hasMore = canLoadMore
    }

    @JvmStatic
    fun setInitialType(type: String) {
        contentType = type
    }

    @JvmStatic
    fun bind(
        composeView: ComposeView,
        onSearch: SearchListener,
        onLoadMore: Runnable,
        onItemClick: ItemClickListener,
        onImportLocal: Runnable
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraDiscoverScreen(
                    items = items,
                    loading = loading,
                    errorMsg = errorMsg,
                    contentType = contentType,
                    filterState = filterState,
                    hasMore = hasMore,
                    onCategoryChange = { newType, q ->
                        contentType = newType
                        onSearch.onSearch(q, newType, filterState)
                    },
                    onSearchSubmit = { q, f ->
                        filterState = f
                        onSearch.onSearch(q, contentType, f)
                    },
                    onLoadMore = { onLoadMore.run() },
                    onItemClick = { onItemClick.onClick(it) },
                    onImportLocal = { onImportLocal.run() }
                )
            }
        }
    }
}

private val DISCOVER_TABS = listOf(
    "mod" to "Mods",
    "modpack" to "Modpacks",
    "shader" to "Shaders",
    "resourcepack" to "Packs",
    "world" to "Worlds"
)

@Composable
fun AuroraDiscoverScreen(
    items: List<AuroraDiscoverItem>,
    loading: Boolean,
    errorMsg: String,
    contentType: String,
    filterState: AuroraFilterState,
    hasMore: Boolean,
    onCategoryChange: (String, String) -> Unit,
    onSearchSubmit: (String, AuroraFilterState) -> Unit,
    onLoadMore: () -> Unit,
    onItemClick: (AuroraDiscoverItem) -> Unit,
    onImportLocal: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var showFilterModal by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 68.dp, start = 20.dp, end = 20.dp, bottom = 10.dp)
        ) {
            // Row 1: Search bar + Coral Filter pill + Segmented glass category tabs + Import
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidGlassSearchBar(
                    query = query,
                    placeholder = "Search ${DISCOVER_TABS.firstOrNull { it.first == contentType }?.second?.lowercase() ?: "mods"}...",
                    onQueryChange = { query = it },
                    modifier = Modifier.weight(1f)
                )
                CoralGlassButton(
                    text = "Go",
                    height = 42.dp,
                    horizontalPadding = 16.dp,
                    fontSize = 12.5.sp,
                    onClick = { onSearchSubmit(query, filterState) }
                )
                LiquidGlassPill(
                    text = "Filter",
                    icon = AuroraIcons.Layers,
                    accentTint = AuroraState.preset.accentPrimary,
                    active = filterState.loader.isNotEmpty() || filterState.mcVersion.isNotEmpty() || filterState.category.isNotEmpty(),
                    onClick = { showFilterModal = true }
                )
                LiquidGlassPill(
                    text = "Import",
                    icon = AuroraIcons.Plus,
                    onClick = onImportLocal
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Segmented glass category bar
            Row(
                modifier = Modifier
                    .liquidGlass(
                        shape = CircleShape,
                        opacity = (AuroraState.glassOpacity * 0.85f).coerceIn(0.14f, 0.36f)
                    )
                    .horizontalScroll(rememberScrollState())
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                DISCOVER_TABS.forEach { (id, label) ->
                    val selected = contentType == id
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) Color.White.copy(alpha = 0.34f) else Color.Transparent, CircleShape)
                            .then(
                                if (selected) Modifier.border(1.dp, Color.White.copy(alpha = 0.88f), CircleShape)
                                else Modifier
                            )
                            .clickable { onCategoryChange(id, query) }
                            .padding(horizontal = 16.dp, vertical = 7.dp)
                    ) {
                        GlassText(
                            text = label,
                            fontSize = 12.5.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.82f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (loading && items.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 3.dp)
                }
            } else if (errorMsg.isNotEmpty() && items.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    LiquidGlassCard(cornerRadius = 24.dp, contentPadding = PaddingValues(24.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassText(text = errorMsg, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            CoralGlassButton(
                                text = "Retry",
                                height = 38.dp,
                                fontSize = 12.sp,
                                onClick = { onSearchSubmit(query, filterState) }
                            )
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(items, key = { "${it.apiSource}_${it.id}" }) { item ->
                        AuroraDiscoverCard(item = item, onClick = { onItemClick(item) })
                    }
                    if (hasMore) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                LiquidGlassPill(
                                    text = if (loading) "Loading..." else "Load More",
                                    active = !loading,
                                    onClick = { if (!loading) onLoadMore() }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Crystal-clear Liquid Glass Filter Modal (matching aurora-glass-filter-modal.png)
        if (showFilterModal) {
            AuroraFilterModal(
                initial = filterState,
                onDismiss = { showFilterModal = false },
                onApply = { newFilter ->
                    showFilterModal = false
                    onSearchSubmit(query, newFilter)
                }
            )
        }
    }
}

@Composable
private fun AuroraDiscoverCard(
    item: AuroraDiscoverItem,
    onClick: () -> Unit
) {
    var iconBmp by remember(item.imageUrl) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(item.imageUrl) {
        val url = item.imageUrl
        if (!url.isNullOrBlank()) {
            iconBmp = withContext(Dispatchers.IO) { fetchBitmapSimple(url) }
        }
    }

    LiquidGlassCard(
        cornerRadius = 22.dp,
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.16f))
                    .border(1.dp, Color.White.copy(alpha = 0.62f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (iconBmp != null) {
                    Image(
                        bitmap = iconBmp!!.asImageBitmap(),
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = AuroraIcons.Layers,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                GlassText(
                    text = item.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                GlassText(
                    text = item.description.ifBlank { "Minecraft project" },
                    fontSize = 11.5.sp,
                    color = Color.White.copy(alpha = 0.82f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val srcLabel = if (item.apiSource == 1) "Modrinth" else "CurseForge"
                    val srcColor = if (item.apiSource == 1) Color(0xFF2BD98C) else Color(0xFFF39376)
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(srcColor.copy(alpha = 0.34f))
                            .border(0.7.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        GlassText(text = srcLabel, fontSize = 9.5.sp, fontWeight = FontWeight.Medium)
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.20f))
                            .border(0.7.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        GlassText(
                            text = item.contentType.replaceFirstChar { it.uppercase() },
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuroraFilterModal(
    initial: AuroraFilterState,
    onDismiss: () -> Unit,
    onApply: (AuroraFilterState) -> Unit
) {
    var sortBy by remember { mutableStateOf(initial.sortBy) }
    var loader by remember { mutableStateOf(initial.loader) }
    var mcVersion by remember { mutableStateOf(initial.mcVersion) }
    var category by remember { mutableStateOf(initial.category) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.38f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassCard(
            cornerRadius = 28.dp,
            opacity = 0.34f,
            highlightBorder = true,
            onClick = {},
            contentPadding = PaddingValues(22.dp),
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassText(text = "Filters", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LiquidGlassPill(
                            text = "Reset",
                            onClick = {
                                sortBy = "relevance"
                                loader = ""
                                mcVersion = ""
                                category = ""
                            }
                        )
                        LiquidGlassPill(text = "Close", onClick = onDismiss)
                    }
                }

                FilterSection("Sort", listOf("relevance" to "Relevance", "downloads" to "Downloads", "updated" to "Updated", "newest" to "Newest"), sortBy) { sortBy = it }
                FilterSection("Loader", listOf("" to "Any", "fabric" to "Fabric", "neoforge" to "NeoForge", "forge" to "Forge", "quilt" to "Quilt"), loader) { loader = it }
                FilterSection("Minecraft Version", listOf("" to "Any", "1.21.4" to "1.21.4", "1.21.1" to "1.21.1", "1.20.6" to "1.20.6", "1.20.4" to "1.20.4", "1.20.1" to "1.20.1"), mcVersion) { mcVersion = it }
                FilterSection("Category", listOf("" to "Any", "optimization" to "Optimization", "magic" to "Magic", "technology" to "Tech", "adventure" to "Adventure", "decoration" to "Decor"), category) { category = it }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    CoralGlassButton(
                        text = "APPLY FILTERS",
                        height = 44.dp,
                        horizontalPadding = 24.dp,
                        fontSize = 13.sp,
                        onClick = { onApply(AuroraFilterState(sortBy, loader, mcVersion, category)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterSection(
    title: String,
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        GlassText(text = title, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.White.copy(alpha = 0.85f))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { (valId, label) ->
                LiquidGlassPill(
                    text = label,
                    active = selected == valId,
                    onClick = { onSelect(valId) }
                )
            }
        }
    }
}

private fun fetchBitmapSimple(urlStr: String): Bitmap? {
    return try {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = 5000
            readTimeout = 5000
            instanceFollowRedirects = true
        }
        conn.inputStream.use { BitmapFactory.decodeStream(it) }
    } catch (_: Exception) {
        null
    }
}
