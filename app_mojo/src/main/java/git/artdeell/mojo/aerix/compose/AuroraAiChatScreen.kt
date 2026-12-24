package git.artdeell.mojo.aerix.compose

import androidx.compose.material3.MaterialTheme

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

data class AuroraAiThreadItem(
    val id: String,
    val title: String,
    val count: Int,
    val active: Boolean
)

data class AuroraAiMsgItem(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val attachmentName: String? = null,
    val imagePath: String? = null,
    val diagnosisCause: String? = null,
    val diagnosisConfidence: String? = null,
    val diagnosisAction: String? = null,
    val showDiscordFallback: Boolean = false
)

object AuroraAiChatBridge {
    interface TextListener { fun onText(text: String) }
    interface IdListener { fun onId(id: String) }

    private var threads by mutableStateOf<List<AuroraAiThreadItem>>(emptyList())
    private var messages by mutableStateOf<List<AuroraAiMsgItem>>(emptyList())
    private var activeTitle by mutableStateOf("Aerix AI")
    private var imageMode by mutableStateOf(false)
    private var storageLabel by mutableStateOf("")

    @JvmStatic
    fun update(
        newThreads: List<AuroraAiThreadItem>,
        newMessages: List<AuroraAiMsgItem>,
        title: String,
        imgMode: Boolean,
        storageText: String
    ) {
        threads = newThreads
        messages = newMessages
        activeTitle = title
        imageMode = imgMode
        storageLabel = storageText
    }

    @JvmStatic
    fun bind(
        composeView: ComposeView,
        onNewChat: Runnable,
        onSelectThread: IdListener,
        onDeleteThread: IdListener,
        onSend: TextListener,
        onToggleImageMode: Runnable,
        onAnalyzeLog: Runnable,
        onPickFile: Runnable,
        onOpenVoice: Runnable,
        onOpenMacros: Runnable,
        onOpenSettings: Runnable,
        onOpenDiscord: Runnable,
        onCopyText: TextListener
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraAiChatScreen(
                    threads = threads,
                    messages = messages,
                    activeTitle = activeTitle,
                    imageMode = imageMode,
                    storageLabel = storageLabel,
                    onNewChat = { onNewChat.run() },
                    onSelectThread = { onSelectThread.onId(it) },
                    onDeleteThread = { onDeleteThread.onId(it) },
                    onSend = { onSend.onText(it) },
                    onToggleImageMode = { onToggleImageMode.run() },
                    onAnalyzeLog = { onAnalyzeLog.run() },
                    onPickFile = { onPickFile.run() },
                    onOpenVoice = { onOpenVoice.run() },
                    onOpenMacros = { onOpenMacros.run() },
                    onOpenSettings = { onOpenSettings.run() },
                    onOpenDiscord = { onOpenDiscord.run() },
                    onCopyText = { onCopyText.onText(it) }
                )
            }
        }
    }
}

@Composable
private fun AuroraAiChatScreen(
    threads: List<AuroraAiThreadItem>,
    messages: List<AuroraAiMsgItem>,
    activeTitle: String,
    imageMode: Boolean,
    storageLabel: String,
    onNewChat: () -> Unit,
    onSelectThread: (String) -> Unit,
    onDeleteThread: (String) -> Unit,
    onSend: (String) -> Unit,
    onToggleImageMode: () -> Unit,
    onAnalyzeLog: () -> Unit,
    onPickFile: () -> Unit,
    onOpenVoice: () -> Unit,
    onOpenMacros: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDiscord: () -> Unit,
    onCopyText: (String) -> Unit
) {
    var sidebarOpen by remember { mutableStateOf(true) }
    var threadFilter by remember { mutableStateOf("") }
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    val filteredThreads = remember(threads, threadFilter) {
        if (threadFilter.isBlank()) threads
        else threads.filter { it.title.contains(threadFilter.trim(), ignoreCase = true) }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Collapsible Liquid Glass Thread Sidebar
        AnimatedVisibility(visible = sidebarOpen) {
            LiquidGlassCard(
                cornerRadius = 24.dp,
                opacity = (AuroraState.glassOpacity * 0.88f).coerceIn(0.15f, 0.40f),
                modifier = Modifier.width(214.dp).fillMaxHeight(),
                contentPadding = PaddingValues(12.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        CoralGlassButton(
                            text = "New Chat",
                            leadingIcon = AuroraIcons.Plus,
                            height = 38.dp,
                            horizontalPadding = 14.dp,
                            fontSize = 12.5.sp,
                            modifier = Modifier.weight(1f),
                            onClick = onNewChat
                        )
                        Spacer(Modifier.width(6.dp))
                        LiquidGlassCircleButton(
                            icon = AuroraIcons.Back,
                            contentDescription = "Collapse",
                            size = 34.dp,
                            onClick = { sidebarOpen = false }
                        )
                    }

                    LiquidGlassSearchBar(
                        query = threadFilter,
                        placeholder = "Search chats",
                        onQueryChange = { threadFilter = it },
                        modifier = Modifier.fillMaxWidth()
                    )

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filteredThreads, key = { it.id }) { t ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidGlass(
                                        shape = RoundedCornerShape(14.dp),
                                        opacity = if (t.active) 0.34f else 0.14f,
                                        highlightBorder = t.active
                                    )
                                    .clickable { onSelectThread(t.id) }
                                    .padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    GlassText(
                                        text = t.title,
                                        fontSize = 12.sp,
                                        fontWeight = if (t.active) FontWeight.SemiBold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    GlassText(
                                        text = "${t.count} msgs",
                                        fontSize = 10.sp,
                                        color = Color.White.copy(alpha = 0.65f)
                                    )
                                }
                                LiquidGlassCircleButton(
                                    icon = AuroraIcons.Trash,
                                    contentDescription = "Delete chat",
                                    size = 26.dp,
                                    onClick = { onDeleteThread(t.id) }
                                )
                            }
                        }
                    }

                    if (storageLabel.isNotBlank()) {
                        GlassText(
                            text = storageLabel,
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.68f),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Main Liquid Glass Chat Surface
        LiquidGlassCard(
            cornerRadius = 24.dp,
            opacity = (AuroraState.glassOpacity * 0.84f).coerceIn(0.14f, 0.38f),
            modifier = Modifier.weight(1f).fillMaxHeight(),
            contentPadding = PaddingValues(14.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!sidebarOpen) {
                        LiquidGlassPill(text = "Chats", onClick = { sidebarOpen = true })
                    }
                    GlassText(
                        text = activeTitle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassPill(text = "Voice", icon = AuroraIcons.Mic, onClick = onOpenVoice)
                    LiquidGlassPill(text = "Macros", onClick = onOpenMacros)
                    LiquidGlassPill(text = "Discord", onClick = onOpenDiscord)
                    LiquidGlassCircleButton(
                        icon = AuroraIcons.Settings,
                        contentDescription = "AI Settings",
                        size = 36.dp,
                        onClick = onOpenSettings
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Message stream
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    if (messages.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    GlassText("Aerix AI Ready", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(4.dp))
                                    GlassText(
                                        "Ask anything, analyze a crash log, or generate Minecraft artwork.",
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.78f)
                                    )
                                }
                            }
                        }
                    }
                    items(messages, key = { it.id }) { msg ->
                        AiBubble(msg = msg, onCopy = { onCopyText(msg.text) }, onOpenDiscord = onOpenDiscord)
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Quick tool pills
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LiquidGlassPill(
                        text = if (imageMode) "Image: ON" else "Image",
                        icon = AuroraIcons.Image,
                        active = imageMode,
                        onClick = onToggleImageMode
                    )
                    LiquidGlassPill(text = "Crash Doctor", icon = AuroraIcons.Sparkle, onClick = onAnalyzeLog)
                    LiquidGlassPill(text = "Upload Log", onClick = onPickFile)
                }

                // Composer bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(shape = CircleShape, opacity = 0.24f, highlightBorder = true)
                        .padding(start = 16.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (draft.isEmpty()) {
                            GlassText(
                                text = if (imageMode) "Describe an image to generate..." else "Ask Aerix AI or paste a crash log...",
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.68f)
                            )
                        }
                        BasicTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            singleLine = true,
                            textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Medium),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    CoralGlassButton(
                        text = "Send",
                        height = 38.dp,
                        horizontalPadding = 18.dp,
                        fontSize = 12.5.sp,
                        onClick = {
                            val t = draft.trim()
                            if (t.isNotEmpty()) {
                                draft = ""
                                onSend(t)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AiBubble(msg: AuroraAiMsgItem, onCopy: () -> Unit, onOpenDiscord: () -> Unit) {
    val bmp = remember(msg.imagePath) {
        if (!msg.imagePath.isNullOrBlank() && File(msg.imagePath).isFile) {
            try { BitmapFactory.decodeFile(msg.imagePath) } catch (_: Exception) { null }
        } else null
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
    ) {
        val bubbleBg = if (msg.isUser) {
            Brush.linearGradient(
                listOf(
                    AuroraState.preset.accentPrimary.copy(alpha = 0.56f),
                    Color(0xFFFFC178).copy(alpha = 0.42f)
                )
            )
        } else {
            Brush.linearGradient(
                listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.12f))
            )
        }
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(bubbleBg)
                .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                .clickable { onCopy() }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (!msg.diagnosisCause.isNullOrBlank()) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LiquidGlassPill(text = "CRASH DOCTOR")
                    if (!msg.diagnosisConfidence.isNullOrBlank()) {
                        LiquidGlassPill(text = msg.diagnosisConfidence)
                    }
                }
                GlassText(msg.diagnosisCause, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
            }
            if (!msg.attachmentName.isNullOrBlank()) {
                GlassText("Attached: ${msg.attachmentName}", fontSize = 10.5.sp, color = Color.White.copy(alpha = 0.74f))
            }
            if (msg.text.isNotBlank()) {
                GlassText(msg.text, fontSize = 12.5.sp, color = Color.White.copy(alpha = 0.96f))
            }
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "Generated image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }
            if (msg.showDiscordFallback) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(shape = RoundedCornerShape(12.dp), opacity = 0.26f)
                        .clickable { onOpenDiscord() }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        GlassText("Need human help? Join Aerix Discord", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        GlassText("discord.gg/cNhGmbjBzX", fontSize = 10.5.sp, color = Color(0xFFB5C0FF))
                    }
                    LiquidGlassPill(text = "Open", onClick = onOpenDiscord)
                }
            }
        }
    }
}
