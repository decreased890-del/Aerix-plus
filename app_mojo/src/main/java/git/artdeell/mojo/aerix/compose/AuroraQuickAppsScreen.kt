package git.artdeell.mojo.aerix.compose

import androidx.compose.material3.MaterialTheme

import android.graphics.Bitmap
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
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

data class AuroraQuickEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val enabled: Boolean,
    val icon: Bitmap? = null,
    val isApp: Boolean = false
)

object AuroraQuickAppsBridge {
    interface EntryListener { fun onAction(id: String) }
    interface ToggleListener { fun onToggle(id: String, enabled: Boolean) }

    private var showApps by mutableStateOf(false)
    private var websites by mutableStateOf<List<AuroraQuickEntry>>(emptyList())
    private var apps by mutableStateOf<List<AuroraQuickEntry>>(emptyList())

    @JvmStatic
    fun updateWebsites(list: List<AuroraQuickEntry>) {
        websites = list
    }

    @JvmStatic
    fun updateApps(list: List<AuroraQuickEntry>) {
        apps = list
    }

    @JvmStatic
    fun bind(
        composeView: ComposeView,
        onBack: Runnable,
        onOpenSettings: Runnable,
        onAddWebsite: Runnable,
        onSwitchTab: ToggleListener,
        onLaunchWebsite: EntryListener,
        onEditWebsite: EntryListener,
        onDeleteWebsite: EntryListener,
        onToggleWebsite: ToggleListener,
        onLaunchApp: EntryListener,
        onToggleApp: ToggleListener
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraQuickAppsScreen(
                    showApps = showApps,
                    entries = if (showApps) apps else websites,
                    onBack = { onBack.run() },
                    onOpenSettings = { onOpenSettings.run() },
                    onAddWebsite = { onAddWebsite.run() },
                    onTab = { isApp ->
                        showApps = isApp
                        onSwitchTab.onToggle("apps", isApp)
                    },
                    onLaunch = { id -> if (showApps) onLaunchApp.onAction(id) else onLaunchWebsite.onAction(id) },
                    onEdit = { id -> onEditWebsite.onAction(id) },
                    onDelete = { id -> onDeleteWebsite.onAction(id) },
                    onToggle = { id, en -> if (showApps) onToggleApp.onToggle(id, en) else onToggleWebsite.onToggle(id, en) }
                )
            }
        }
    }
}

@Composable
private fun AuroraQuickAppsScreen(
    showApps: Boolean,
    entries: List<AuroraQuickEntry>,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onAddWebsite: () -> Unit,
    onTab: (Boolean) -> Unit,
    onLaunch: (String) -> Unit,
    onEdit: (String) -> Unit,
    onDelete: (String) -> Unit,
    onToggle: (String, Boolean) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(entries, query) {
        if (query.isBlank()) entries
        else entries.filter {
            it.title.contains(query.trim(), ignoreCase = true) ||
                it.subtitle.contains(query.trim(), ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            LiquidGlassCircleButton(icon = AuroraIcons.Back, contentDescription = "Back", size = 38.dp, onClick = onBack)
            LiquidGlassPill(text = "Websites", active = !showApps, onClick = { onTab(false) })
            LiquidGlassPill(text = "Apps", active = showApps, onClick = { onTab(true) })
            LiquidGlassSearchBar(
                query = query,
                placeholder = "Search...",
                onQueryChange = { query = it },
                modifier = Modifier.weight(1f)
            )
            LiquidGlassCircleButton(icon = AuroraIcons.Settings, contentDescription = "Overlay Settings", size = 38.dp, onClick = onOpenSettings)
            if (!showApps) {
                CoralGlassButton(
                    text = "Add Site",
                    leadingIcon = AuroraIcons.Plus,
                    height = 40.dp,
                    horizontalPadding = 16.dp,
                    fontSize = 12.5.sp,
                    onClick = onAddWebsite
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 240.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 14.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filtered, key = { it.id }) { e ->
                LiquidGlassCard(
                    cornerRadius = 20.dp,
                    opacity = (AuroraState.glassOpacity * 0.86f).coerceIn(0.14f, 0.38f),
                    highlightBorder = e.enabled,
                    onClick = { onLaunch(e.id) },
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.14f))
                                .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (e.icon != null) {
                                Image(
                                    bitmap = e.icon.asImageBitmap(),
                                    contentDescription = e.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                GlassText(e.title.take(2).uppercase(), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            GlassText(e.title, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            GlassText(e.subtitle, fontSize = 10.5.sp, color = Color.White.copy(alpha = 0.72f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        if (!e.isApp) {
                            LiquidGlassCircleButton(icon = AuroraIcons.Edit, contentDescription = "Edit", size = 28.dp, onClick = { onEdit(e.id) })
                            Spacer(Modifier.width(4.dp))
                            LiquidGlassCircleButton(icon = AuroraIcons.Trash, contentDescription = "Delete", size = 28.dp, onClick = { onDelete(e.id) })
                            Spacer(Modifier.width(6.dp))
                        }
                        LiquidGlassSwitch(checked = e.enabled, onCheckedChange = { onToggle(e.id, it) })
                    }
                }
            }
        }
    }
}
