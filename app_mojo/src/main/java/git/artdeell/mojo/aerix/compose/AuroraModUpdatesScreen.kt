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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

data class AuroraModUpdateItem(
    val fileName: String,
    val statusText: String,
    val matched: Boolean
)

object AuroraModUpdatesBridge {
    interface BackupListener { fun onBackup(fileName: String) }

    private var status by mutableStateOf("Auto-backup enabled before updating mods.")
    private var mods by mutableStateOf<List<AuroraModUpdateItem>>(emptyList())

    @JvmStatic
    fun updateStatus(text: String) {
        status = text
    }

    @JvmStatic
    fun updateList(items: List<AuroraModUpdateItem>) {
        mods = items
    }

    @JvmStatic
    fun bind(
        composeView: ComposeView,
        onBack: Runnable,
        onCheckNow: Runnable,
        onRollback: Runnable,
        onBackup: BackupListener
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraModUpdatesScreen(
                    status = status,
                    mods = mods,
                    onBack = { onBack.run() },
                    onCheckNow = { onCheckNow.run() },
                    onRollback = { onRollback.run() },
                    onBackup = { onBackup.onBackup(it) }
                )
            }
        }
    }
}

@Composable
private fun AuroraModUpdatesScreen(
    status: String,
    mods: List<AuroraModUpdateItem>,
    onBack: () -> Unit,
    onCheckNow: () -> Unit,
    onRollback: () -> Unit,
    onBackup: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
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
                GlassText("Mod Updates", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                GlassText(status, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            LiquidGlassPill(text = "Rollback Backup", onClick = onRollback)
            Spacer(Modifier.width(8.dp))
            CoralGlassButton(
                text = "Check Now",
                leadingIcon = AuroraIcons.Refresh,
                height = 40.dp,
                horizontalPadding = 18.dp,
                fontSize = 12.5.sp,
                onClick = onCheckNow
            )
        }

        if (mods.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                GlassText("Scanning installed mods...", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(mods, key = { it.fileName }) { m ->
                    LiquidGlassCard(
                        cornerRadius = 18.dp,
                        opacity = (AuroraState.glassOpacity * 0.84f).coerceIn(0.14f, 0.36f),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                GlassText(
                                    m.fileName,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                GlassText(
                                    m.statusText,
                                    fontSize = 11.sp,
                                    color = if (m.matched) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            LiquidGlassPill(text = "Backup", onClick = { onBackup(m.fileName) })
                        }
                    }
                }
            }
        }
    }
}
