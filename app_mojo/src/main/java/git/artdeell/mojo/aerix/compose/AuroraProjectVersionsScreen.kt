package git.artdeell.mojo.aerix.compose

import androidx.compose.material3.MaterialTheme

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class AuroraVersionRow(
    val id: String,
    val versionNumber: String,
    val meta: String,
    val versionType: String
)

object AuroraProjectVersionsBridge {
    interface VersionClickListener { fun onClick(versionId: String) }
    interface FilterListener { fun onFilter(filterType: String) }

    private var title by mutableStateOf("Project • Versions")
    private var filter by mutableStateOf("all")
    private var loading by mutableStateOf(true)
    private var errorMsg by mutableStateOf("")
    private var items by mutableStateOf<List<AuroraVersionRow>>(emptyList())

    @JvmStatic
    fun update(newTitle: String, isLoading: Boolean, error: String, list: List<AuroraVersionRow>) {
        title = newTitle
        loading = isLoading
        errorMsg = error
        items = list
    }

    @JvmStatic
    fun bind(
        composeView: ComposeView,
        onBack: Runnable,
        onFilter: FilterListener,
        onVersionClick: VersionClickListener
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraProjectVersionsScreen(
                    title = title,
                    filter = filter,
                    loading = loading,
                    errorMsg = errorMsg,
                    items = items,
                    onBack = { onBack.run() },
                    onFilter = {
                        filter = it
                        onFilter.onFilter(it)
                    },
                    onVersionClick = { onVersionClick.onClick(it) }
                )
            }
        }
    }
}

@Composable
private fun AuroraProjectVersionsScreen(
    title: String,
    filter: String,
    loading: Boolean,
    errorMsg: String,
    items: List<AuroraVersionRow>,
    onBack: () -> Unit,
    onFilter: (String) -> Unit,
    onVersionClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 70.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            LiquidGlassCircleButton(icon = AuroraIcons.Back, contentDescription = "Back", size = 38.dp, onClick = onBack)
            Spacer(Modifier.width(12.dp))
            GlassText(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("all" to "All", "release" to "Release", "beta" to "Beta", "alpha" to "Alpha").forEach { (k, lbl) ->
                LiquidGlassPill(text = lbl, active = filter == k, onClick = { onFilter(k) })
            }
        }

        when {
            loading -> {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AuroraState.preset.accentPrimary, strokeWidth = 2.5.dp, modifier = Modifier.size(30.dp))
                }
            }
            errorMsg.isNotEmpty() -> {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    GlassText(errorMsg, fontSize = 13.sp, color = Color(0xFFFFB2B2))
                }
            }
            items.isEmpty() -> {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    GlassText("No versions match this filter.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(items, key = { it.id }) { v ->
                        val tint = when (v.versionType) {
                            "release" -> Color(0xFF63D492)
                            "beta" -> Color(0xFFF2C14E)
                            else -> Color(0xFFFF7A7A)
                        }
                        LiquidGlassCard(
                            cornerRadius = 18.dp,
                            opacity = (AuroraState.glassOpacity * 0.86f).coerceIn(0.14f, 0.38f),
                            onClick = { onVersionClick(v.id) },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    GlassText(v.versionNumber, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    GlassText(v.meta, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Spacer(Modifier.width(10.dp))
                                LiquidGlassPill(text = v.versionType.uppercase(), accentTint = tint)
                            }
                        }
                    }
                }
            }
        }
    }
}
