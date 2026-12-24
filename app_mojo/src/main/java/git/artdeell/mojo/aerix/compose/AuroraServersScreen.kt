package git.artdeell.mojo.aerix.compose

import androidx.compose.material3.MaterialTheme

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class AuroraServerItem(
    val id: String,
    val name: String,
    val address: String,
    val port: Int,
    val autoReconnect: Boolean,
    val pinged: Boolean,
    val online: Boolean,
    val latencyMs: Int,
    val playersOnline: Int,
    val playersMax: Int,
    val versionName: String,
    val motd: String,
    val favicon: Bitmap?
)

object AuroraServersBridge {
    interface AddServerListener { fun onAdd(name: String, address: String, port: Int) }
    interface ServerListener { fun onAction(id: String) }
    interface ToggleAutoListener { fun onToggle(id: String, enabled: Boolean) }

    var servers by mutableStateOf<List<AuroraServerItem>>(emptyList())

    @JvmStatic
    fun updateServers(list: List<AuroraServerItem>) {
        servers = list
    }

    @JvmStatic
    fun bind(
        composeView: ComposeView,
        onPingAll: Runnable,
        onAddServer: AddServerListener,
        onJoinServer: ServerListener,
        onRemoveServer: ServerListener,
        onToggleAuto: ToggleAutoListener
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraServersScreen(
                    servers = servers,
                    onPingAll = { onPingAll.run() },
                    onAddServer = { n, a, p -> onAddServer.onAdd(n, a, p) },
                    onJoinServer = { onJoinServer.onAction(it) },
                    onRemoveServer = { onRemoveServer.onAction(it) },
                    onToggleAuto = { id, en -> onToggleAuto.onToggle(id, en) }
                )
            }
        }
    }
}

@Composable
fun AuroraServersScreen(
    servers: List<AuroraServerItem>,
    onPingAll: () -> Unit,
    onAddServer: (String, String, Int) -> Unit,
    onJoinServer: (String) -> Unit,
    onRemoveServer: (String) -> Unit,
    onToggleAuto: (String, Boolean) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedId by remember { mutableStateOf<String?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val filtered = remember(servers, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) servers
        else servers.filter { it.name.lowercase().contains(q) || it.address.lowercase().contains(q) }
    }
    val selected = filtered.firstOrNull { it.id == selectedId } ?: filtered.firstOrNull()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 12.dp, start = 16.dp, end = 16.dp, bottom = 70.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassSearchBar(
                    query = query,
                    placeholder = "Search servers...",
                    onQueryChange = { query = it },
                    modifier = Modifier.width(260.dp)
                )
                CoralGlassButton(
                    text = "Add Server",
                    leadingIcon = AuroraIcons.Plus,
                    height = 42.dp,
                    horizontalPadding = 18.dp,
                    fontSize = 13.sp,
                    onClick = { showAddDialog = true }
                )
                LiquidGlassPill(
                    text = "Ping All",
                    icon = AuroraIcons.Refresh,
                    onClick = onPingAll
                )
                Spacer(modifier = Modifier.weight(1f))
                LiquidGlassPill(text = "${servers.count { it.online }} online")
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    LiquidGlassCard(cornerRadius = 24.dp, contentPadding = PaddingValues(28.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            GlassText(text = "No servers saved yet", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                            CoralGlassButton(text = "ADD SERVER", leadingIcon = AuroraIcons.Plus, height = 42.dp, onClick = { showAddDialog = true })
                        }
                    }
                }
            } else {
                Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Left glass list
                    LiquidGlassCard(
                        cornerRadius = 24.dp,
                        contentPadding = PaddingValues(10.dp),
                        modifier = Modifier
                            .weight(1.25f)
                            .fillMaxHeight()
                    ) {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(filtered, key = { it.id }) { srv ->
                                val isSel = selected?.id == srv.id
                                val rowShape = RoundedCornerShape(16.dp)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(rowShape)
                                        .background(
                                            if (isSel) MaterialTheme.colorScheme.secondaryContainer
                                            else MaterialTheme.colorScheme.surfaceContainerHigh,
                                            rowShape
                                        )
                                        .border(
                                            width = if (isSel) 1.5.dp else 0.dp,
                                            color = if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent,
                                            shape = rowShape
                                        )
                                        .clickable { selectedId = srv.id }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (srv.favicon != null) {
                                            Image(
                                                bitmap = srv.favicon.asImageBitmap(),
                                                contentDescription = srv.name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            GlassText(text = srv.name.take(1).uppercase(), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        GlassText(text = srv.name, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                        GlassText(
                                            text = if (!srv.pinged) "Pinging..." else if (srv.online) srv.motd.ifBlank { srv.address } else "Offline • ${srv.address}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    val pingColor = when {
                                        !srv.pinged -> MaterialTheme.colorScheme.outlineVariant
                                        !srv.online -> Color(0xFFFF6E6E)
                                        srv.latencyMs < 150 -> Color(0xFF47DF94)
                                        else -> Color(0xFFF5B851)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(pingColor.copy(alpha = 0.42f))
                                            
                                            .padding(horizontal = 9.dp, vertical = 4.dp)
                                    ) {
                                        GlassText(
                                            text = if (!srv.pinged) "..." else if (srv.online) "${srv.latencyMs} ms" else "Off",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Right selected server detail glass panel
                    if (selected != null) {
                        LiquidGlassCard(
                            cornerRadius = 24.dp,
                            contentPadding = PaddingValues(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(RoundedCornerShape(18.dp))
                                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                                ,
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (selected.favicon != null) {
                                                Image(
                                                    bitmap = selected.favicon.asImageBitmap(),
                                                    contentDescription = selected.name,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            } else {
                                                GlassText(text = selected.name.take(1).uppercase(), fontSize = 26.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(14.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            GlassText(text = selected.name, fontSize = 21.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                            GlassText(
                                                text = if (selected.port > 0 && selected.port != 25565) "${selected.address}:${selected.port}" else selected.address,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        LiquidGlassCircleButton(
                                            icon = AuroraIcons.Trash,
                                            contentDescription = "Remove Server",
                                            size = 38.dp,
                                            onClick = { onRemoveServer(selected.id) }
                                        )
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        val statusLabel = if (!selected.pinged) "Checking" else if (selected.online) "Online" else "Offline"
                                        val statusColor = if (selected.online) Color(0xFF47DF94) else Color(0xFFFF7A7A)
                                        LiquidGlassPill(text = statusLabel, accentTint = statusColor)
                                        if (selected.online && selected.versionName.isNotBlank()) {
                                            LiquidGlassPill(text = selected.versionName)
                                        }
                                    }

                                    LiquidGlassCard(
                                        cornerRadius = 16.dp,
                                        opacity = 0.16f,
                                        contentPadding = PaddingValues(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        GlassText(
                                            text = if (selected.online) selected.motd.ifBlank { "Ready to connect." } else "Server unreachable. Tap Ping All to retry.",
                                            fontSize = 12.5.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 3
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            GlassText(text = "Players Online", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            GlassText(
                                                text = if (selected.online) "${selected.playersOnline} / ${selected.playersMax}" else "—",
                                                fontSize = 19.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            GlassText(text = "Ping", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            GlassText(
                                                text = if (selected.online) "${selected.latencyMs} ms" else "—",
                                                fontSize = 19.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (selected.online) Color(0xFF6EF5B0) else Color.White
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        GlassText(text = "Auto-Reconnect", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                        LiquidGlassSwitch(
                                            checked = selected.autoReconnect,
                                            onCheckedChange = { onToggleAuto(selected.id, it) }
                                        )
                                    }
                                }

                                CoralGlassButton(
                                    text = "JOIN SERVER",
                                    trailingIcon = AuroraIcons.Play,
                                    height = 48.dp,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { onJoinServer(selected.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            AuroraAddServerDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { n, a, p ->
                    showAddDialog = false
                    onAddServer(n, a, p)
                }
            )
        }
    }
}

@Composable
private fun AuroraAddServerDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var portStr by remember { mutableStateOf("25565") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.42f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassCard(
            cornerRadius = 26.dp,
            opacity = 0.34f,
            highlightBorder = true,
            onClick = {},
            contentPadding = PaddingValues(22.dp),
            modifier = Modifier.width(420.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassText(text = "Add Server", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                GlassInputBox(value = name, placeholder = "Server Name (e.g. Hypixel)") { name = it }
                GlassInputBox(value = address, placeholder = "Address (e.g. mc.hypixel.net)") { address = it }
                GlassInputBox(value = portStr, placeholder = "Port (default 25565)") { portStr = it }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    LiquidGlassPill(text = "Cancel", onClick = onDismiss)
                    Spacer(modifier = Modifier.width(10.dp))
                    CoralGlassButton(
                        text = "SAVE",
                        height = 40.dp,
                        fontSize = 12.5.sp,
                        onClick = {
                            val cleanAddr = address.trim()
                            if (cleanAddr.isNotEmpty()) {
                                val port = portStr.trim().toIntOrNull() ?: 25565
                                onAdd(name.trim().ifEmpty { cleanAddr }, cleanAddr, port)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassInputBox(value: String, placeholder: String, onValueChange: (String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .liquidGlass(shape = CircleShape, opacity = 0.22f)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        if (value.isEmpty()) {
            GlassText(text = placeholder, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Medium),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
