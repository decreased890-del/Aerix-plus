package git.artdeell.mojo.aerix.compose

import androidx.compose.material3.MaterialTheme

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class AuroraCleanTargetItem(
    val id: String,
    val label: String,
    val sizeLabel: String,
    val selected: Boolean
)

object AuroraStorageCleanerBridge {
    interface ToggleListener { fun onToggle(id: String, selected: Boolean) }

    private var targets by mutableStateOf<List<AuroraCleanTargetItem>>(emptyList())
    private var totalLabel by mutableStateOf("Scanning storage...")
    private var selectedLabel by mutableStateOf("Selected: 0 B")

    @JvmStatic
    fun update(newTargets: List<AuroraCleanTargetItem>, total: String, selected: String) {
        targets = newTargets
        totalLabel = total
        selectedLabel = selected
    }

    @JvmStatic
    fun bind(
        composeView: ComposeView,
        onBack: Runnable,
        onRescan: Runnable,
        onToggle: ToggleListener,
        onClean: Runnable
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraStorageCleanerScreen(
                    targets = targets,
                    totalLabel = totalLabel,
                    selectedLabel = selectedLabel,
                    onBack = { onBack.run() },
                    onRescan = { onRescan.run() },
                    onToggle = { id, sel -> onToggle.onToggle(id, sel) },
                    onClean = { onClean.run() }
                )
            }
        }
    }
}

@Composable
private fun AuroraStorageCleanerScreen(
    targets: List<AuroraCleanTargetItem>,
    totalLabel: String,
    selectedLabel: String,
    onBack: () -> Unit,
    onRescan: () -> Unit,
    onToggle: (String, Boolean) -> Unit,
    onClean: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 70.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            LiquidGlassCircleButton(
                icon = AuroraIcons.Back,
                contentDescription = "Back",
                size = 40.dp,
                onClick = onBack
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                GlassText("Storage Cleaner", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                GlassText(totalLabel, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            LiquidGlassPill(text = "Rescan", icon = AuroraIcons.Refresh, onClick = onRescan)
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(targets, key = { it.id }) { t ->
                LiquidGlassCard(
                    cornerRadius = 18.dp,
                    opacity = (AuroraState.glassOpacity * 0.84f).coerceIn(0.14f, 0.36f),
                    highlightBorder = t.selected,
                    onClick = { onToggle(t.id, !t.selected) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = t.selected,
                            onCheckedChange = { onToggle(t.id, it) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = AuroraState.preset.accentPrimary,
                                uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                checkmarkColor = Color.White
                            )
                        )
                        Spacer(Modifier.width(6.dp))
                        GlassText(
                            t.label,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        LiquidGlassPill(text = t.sizeLabel)
                    }
                }
            }
        }

        LiquidGlassCard(
            cornerRadius = 22.dp,
            opacity = (AuroraState.glassOpacity * 0.94f).coerceIn(0.18f, 0.44f),
            highlightBorder = true,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                GlassText(selectedLabel, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                CoralGlassButton(
                    text = "CLEAN NOW",
                    leadingIcon = AuroraIcons.Trash,
                    height = 42.dp,
                    horizontalPadding = 22.dp,
                    fontSize = 13.sp,
                    onClick = onClean
                )
            }
        }
    }
}
