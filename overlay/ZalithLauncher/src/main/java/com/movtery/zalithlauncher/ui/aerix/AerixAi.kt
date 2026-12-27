/*
 * Zalith Launcher 2 — Aerix Launcher plus (liquid glass shell)
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.ui.aerix

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.game.version.installed.Version
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * Aerix AI.
 *
 * There is no server behind this and no bundled key: the default endpoint is the keyless
 * OpenAI-compatible **Pollinations** text API, and the settings page lets anyone point it at their
 * own OpenAI-compatible endpoint with their own key. When nothing can be reached the assistant still
 * answers from a small local rule set ([offlineAnswer]), so the tab is never a dead screen.
 */

data class AerixAiMessage(
    val role: String,
    val text: String,
    val stamp: Long = System.currentTimeMillis()
) {
    val isUser: Boolean get() = role == "user"
}

data class AerixAiChat(
    val title: String,
    val stamp: Long,
    val messages: List<AerixAiMessage>
)

object AerixAi {

    const val DEFAULT_ENDPOINT = "https://text.pollinations.ai/openai"
    const val DEFAULT_MODEL = "openai"

    const val SYSTEM_PROMPT =
        "You are Aerix AI, the assistant built into a Minecraft launcher for Android phones. " +
            "Answer in at most three short sentences, plain text, no markdown headings. " +
            "You may recommend launcher actions such as installing Sodium or Iris, raising RAM in " +
            "Version settings, opening Logs after a crash, or switching the renderer. " +
            "Never invent file paths or version numbers you are not sure about."

    private const val PREFS = "aerix_ai"
    private var store: SharedPreferences? = null

    var loaded by mutableStateOf(false)
        private set
    var endpoint by mutableStateOf(DEFAULT_ENDPOINT)
    var model by mutableStateOf(DEFAULT_MODEL)
    var apiKey by mutableStateOf("")
    var useOfflineFirst by mutableStateOf(false)
    var creativity by mutableFloatStateOf(0.7f)

    val messages = mutableStateListOf<AerixAiMessage>()
    val chats = mutableStateListOf<AerixAiChat>()

    /** Called from every AI screen; loading twice is a no-op. */
    fun attach(context: Context) {
        if (loaded) return
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        store = prefs
        endpoint = prefs.getString("endpoint", DEFAULT_ENDPOINT).orEmpty().ifBlank { DEFAULT_ENDPOINT }
        model = prefs.getString("model", DEFAULT_MODEL).orEmpty().ifBlank { DEFAULT_MODEL }
        apiKey = prefs.getString("apiKey", "").orEmpty()
        useOfflineFirst = prefs.getBoolean("offlineFirst", false)
        creativity = prefs.getFloat("creativity", 0.7f)
        messages.clear()
        messages.addAll(decodeMessages(prefs.getString("messages", null)))
        chats.clear()
        chats.addAll(decodeChats(prefs.getString("chats", null)))
        loaded = true
    }

    fun persist() {
        val prefs = store ?: return
        prefs.edit()
            .putString("endpoint", endpoint)
            .putString("model", model)
            .putString("apiKey", apiKey)
            .putBoolean("offlineFirst", useOfflineFirst)
            .putFloat("creativity", creativity)
            .putString("messages", encodeMessages(messages))
            .putString("chats", encodeChats(chats))
            .apply()
    }

    /** Archives the current conversation and starts a fresh one. */
    fun startNewChat() {
        if (messages.isNotEmpty()) {
            val title = messages.firstOrNull { it.isUser }?.text?.take(48)?.ifBlank { null }
                ?: "Conversation"
            chats.add(0, AerixAiChat(title, System.currentTimeMillis(), messages.toList()))
            while (chats.size > 12) chats.removeAt(chats.lastIndex)
            messages.clear()
            persist()
        }
    }

    fun openChat(chat: AerixAiChat) {
        if (messages.isNotEmpty()) {
            val title = messages.firstOrNull { it.isUser }?.text?.take(48)?.ifBlank { null }
                ?: "Conversation"
            chats.add(0, AerixAiChat(title, System.currentTimeMillis(), messages.toList()))
        }
        chats.remove(chat)
        messages.clear()
        messages.addAll(chat.messages)
        persist()
    }

    fun clearEverything() {
        messages.clear()
        chats.clear()
        persist()
    }

    /** Local answers so a dead network still gives something useful. */
    fun offlineAnswer(prompt: String): String {
        val text = prompt.lowercase()
        fun has(vararg words: String) = words.any { text.contains(it) }
        return when {
            has("fps", "lag", "slow", "stutter") ->
                "Install Sodium (and Iris if you want shaders) from Mods, then lower the render " +
                    "distance to 8 chunks in Version settings. That is usually worth 2-3x the FPS " +
                    "on a phone."
            has("crash", "crashed", "stopped", "exit code") ->
                "Open Logs and look at the last ERROR line before the crash. OutOfMemoryError means " +
                    "the RAM allocation is too small — raise it in Version settings; anything else " +
                    "usually names the mod that failed."
            has("ram", "memory", "heap", "outofmemory") ->
                "Open Version settings, Allocated RAM, and give the instance 4-6 GB on a phone with " +
                    "8 GB total. Leave at least 2 GB for Android itself."
            has("shader", "iris", "optifine") ->
                "Shaders need Iris (with Sodium) on Fabric. Start with a light pack like Photon and " +
                    "keep shadows on medium — 4K shader packs will not run well on mobile GPUs."
            has("install", "mod", "mods", "addon") ->
                "Open Mods, search the name and tap Install. Every mod is matched to the instance " +
                    "loader and game version, so keep Fabric mods with a Fabric instance."
            has("world", "save", "backup", "export") ->
                "Worlds live under Files → .minecraft/saves. Use Export instance in Version settings " +
                    "to bundle the world, mods and settings into a single zip."
            has("storage", "space", "full") ->
                "Open Storage to see the breakdown, then empty the trash and clear the wallpaper " +
                    "cache. Instance libraries are usually the biggest item."
            has("server", "multiplayer", "lan") ->
                "Multiplayer has a Join field for any address. For a server on your own Wi-Fi use the " +
                    "host's local IP and port, and make sure both devices are on the same network."
            has("wallpaper", "background", "theme", "glass") ->
                "Backgrounds lets you pick a theme colour or a wallpaper, and Wallpapers pulls live " +
                    "ones from the sites. Glass blur follows whatever is set there."
            else ->
                "I could not reach the AI service just now. Try again in a moment, or open AI " +
                    "settings and check the endpoint — the local help still works offline."
        }
    }

    /* ------------------------------ storage helpers ------------------------------ */

    private fun encodeMessages(list: List<AerixAiMessage>): String {
        val array = JSONArray()
        list.forEach { message ->
            array.put(
                JSONObject()
                    .put("r", message.role)
                    .put("t", message.text)
                    .put("s", message.stamp)
            )
        }
        return array.toString()
    }

    private fun decodeMessages(raw: String?): List<AerixAiMessage> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val item = array.optJSONObject(index) ?: return@mapNotNull null
                val text = item.optString("t")
                if (text.isBlank()) return@mapNotNull null
                AerixAiMessage(item.optString("r", "assistant"), text, item.optLong("s"))
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeChats(list: List<AerixAiChat>): String {
        val array = JSONArray()
        list.forEach { chat ->
            array.put(
                JSONObject()
                    .put("title", chat.title)
                    .put("stamp", chat.stamp)
                    .put("messages", JSONArray(encodeMessages(chat.messages)))
            )
        }
        return array.toString()
    }

    private fun decodeChats(raw: String?): List<AerixAiChat> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val item = array.optJSONObject(index) ?: return@mapNotNull null
                val chatMessages = decodeMessages(item.optJSONArray("messages")?.toString())
                if (chatMessages.isEmpty()) return@mapNotNull null
                AerixAiChat(item.optString("title", "Conversation"), item.optLong("stamp"), chatMessages)
            }
        }.getOrDefault(emptyList())
    }
}

/** Thin OpenAI-compatible client: JSON in, text out, no SDK and no bundled credentials. */
object AerixAiClient {

    suspend fun reply(history: List<AerixAiMessage>): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            if (AerixAi.useOfflineFirst) error("Offline mode is on")
            val endpoint = AerixAi.endpoint.trim()
            if (endpoint.isBlank()) error("No endpoint configured")

            val payload = JSONObject()
            payload.put("model", AerixAi.model.trim().ifBlank { AerixAi.DEFAULT_MODEL })
            payload.put("temperature", AerixAi.creativity.coerceIn(0f, 1.4f))
            val chat = JSONArray()
            chat.put(JSONObject().put("role", "system").put("content", AerixAi.SYSTEM_PROMPT))
            history.takeLast(12).forEach { message ->
                chat.put(
                    JSONObject()
                        .put("role", if (message.isUser) "user" else "assistant")
                        .put("content", message.text)
                )
            }
            payload.put("messages", chat)

            val target = if (endpoint.contains("pollinations", true) &&
                !endpoint.contains("referrer=", true)
            ) {
                val separator = if (endpoint.contains('?')) '&' else '?'
                "$endpoint${separator}referrer=aerixplus"
            } else {
                endpoint
            }

            val connection = URL(target).openConnection() as HttpURLConnection
            try {
                connection.requestMethod = "POST"
                connection.connectTimeout = 20_000
                connection.readTimeout = 60_000
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.setRequestProperty("Accept", "application/json")
                val key = AerixAi.apiKey.trim()
                if (key.isNotEmpty()) {
                    connection.setRequestProperty("Authorization", "Bearer $key")
                }
                connection.outputStream.use { it.write(payload.toString().toByteArray()) }

                val code = connection.responseCode
                val body = (if (code in 200..299) connection.inputStream else connection.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code !in 200..299) {
                    val hint = when (code) {
                        401, 403 -> "that endpoint wants an API key — add one in AI settings"
                        429 -> "the free endpoint is busy, retry in a moment"
                        in 500..599 -> "the AI service is having trouble"
                        else -> "HTTP $code"
                    }
                    error(hint)
                }
                parseReply(body)
            } finally {
                connection.disconnect()
            }
        }
    }

    private fun parseReply(body: String): String {
        val trimmed = body.trim()
        if (trimmed.isEmpty()) error("Empty reply")
        val json = runCatching { JSONObject(trimmed) }.getOrNull()
        if (json != null) {
            val choices = json.optJSONArray("choices")
            if (choices != null && choices.length() > 0) {
                val first = choices.optJSONObject(0)
                val message = first?.optJSONObject("message")
                val content = message?.optString("content")
                if (!content.isNullOrBlank()) return content.trim()
                val text = first?.optString("text")
                if (!text.isNullOrBlank()) return text.trim()
            }
            val direct = json.optString("content")
            if (direct.isNotBlank()) return direct.trim()
            val error = json.optString("error")
            if (error.isNotBlank()) error(error.take(160))
            error("The AI service sent something unexpected")
        }
        // Some gateways answer with plain text instead of JSON.
        return trimmed.takeIf { !it.startsWith("<") } ?: error("The AI service sent a web page")
    }
}

/* ------------------------------ screens ------------------------------ */

@Composable
fun AerixAiPage(
    version: Version?,
    actions: AerixActions,
    onNavigate: (AerixRoute) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalAerixPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var input by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { AerixAi.attach(context) }
    LaunchedEffect(AerixAi.messages.size) {
        if (AerixAi.messages.isNotEmpty()) {
            runCatching { listState.animateScrollToItem(AerixAi.messages.lastIndex) }
        }
    }

    fun submit(raw: String) {
        val prompt = raw.trim()
        if (prompt.isEmpty() || sending) return
        input = ""
        notice = null
        AerixAi.messages.add(AerixAiMessage("user", prompt))
        AerixAi.persist()
        sending = true
        scope.launch {
            val result = AerixAiClient.reply(AerixAi.messages.toList())
            val reply = result.getOrNull() ?: AerixAi.offlineAnswer(prompt)
            result.exceptionOrNull()?.let { failure ->
                notice = "Local answer · ${failure.message?.take(70) ?: "no connection"}"
            }
            AerixAi.messages.add(AerixAiMessage("assistant", reply))
            AerixAi.persist()
            sending = false
        }
    }

    AerixFrame(
        version = version,
        title = "Aerix AI",
        onBack = onBack,
        selected = AerixRoute.AI,
        onSelectTab = onNavigate,
        playLabel = "Play",
        playEnabled = false,
        onPlay = {},
        showPlay = false,
        topTrailing = {
            GlassCapsule(text = "History", onClick = { onNavigate(AerixRoute.AI_HISTORY) })
            Spacer(Modifier.width(8.dp))
            GlassCapsule(text = "Settings", onClick = { onNavigate(AerixRoute.AI_SETTINGS) })
        }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (AerixAi.messages.isEmpty()) {
                EmptyAiState(
                    modifier = Modifier.weight(1f),
                    onPick = { suggestion -> submit(suggestion) }
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(AerixAi.messages) { message -> AiBubble(message) }
                    if (sending) {
                        item { TypingBubble() }
                    }
                }
            }

            notice?.let { line ->
                Text(
                    text = line,
                    color = palette.primaryAlt,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 6.dp, start = 6.dp, end = 6.dp)
                )
            }

            Spacer(Modifier.height(8.dp))
            AiInputBar(
                value = input,
                onValueChange = { input = it },
                sending = sending,
                onSend = { submit(input) },
                onNewChat = {
                    AerixAi.startNewChat()
                    notice = "Started a new chat"
                }
            )
        }
    }
}

@Composable
private fun AiBubble(message: AerixAiMessage) {
    val palette = LocalAerixPalette.current
    val isUser = message.isUser
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(palette.primary.copy(alpha = 0.85f), palette.primaryAlt.copy(alpha = 0.55f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "✦", color = palette.onPrimary, fontSize = 12.sp)
            }
            Spacer(Modifier.width(8.dp))
        }
        val shape = RoundedCornerShape(18.dp)
        Box(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .then(
                    if (isUser) {
                        Modifier
                            .clip(shape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        palette.primary.copy(alpha = 0.80f),
                                        palette.primaryAlt.copy(alpha = 0.55f)
                                    )
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    } else {
                        Modifier
                            .clip(shape)
                            .background(Color.White.copy(alpha = 0.10f))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    }
                )
        ) {
            Text(
                text = message.text,
                color = if (isUser) palette.onPrimary else palette.text,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
private fun TypingBubble() {
    val palette = LocalAerixPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        CircularProgressIndicator(
            modifier = Modifier.size(14.dp),
            strokeWidth = 2.dp,
            color = palette.primary
        )
        Spacer(Modifier.width(8.dp))
        Text(text = "Aerix AI is thinking…", color = palette.textMuted, fontSize = 10.sp)
    }
}

@Composable
private fun EmptyAiState(modifier: Modifier = Modifier, onPick: (String) -> Unit) {
    val palette = LocalAerixPalette.current
    val suggestions = listOf("Boost my FPS", "Why did it crash?", "How much RAM?", "Install Sodium")
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        listOf(palette.primary.copy(alpha = 0.85f), palette.primaryAlt.copy(alpha = 0.5f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "✦", color = palette.onPrimary, fontSize = 24.sp)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Ask about performance, crashes or mods",
            color = palette.text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Free endpoint by default · your own key in AI settings",
            color = palette.textMuted,
            fontSize = 10.sp
        )
        Spacer(Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            suggestions.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { suggestion ->
                        GlassChip(text = suggestion, onClick = { onPick(suggestion) })
                    }
                }
            }
        }
    }
}

@Composable
private fun AiInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    sending: Boolean,
    onSend: () -> Unit,
    onNewChat: () -> Unit
) {
    val palette = LocalAerixPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlassPanel(
            modifier = Modifier.weight(1f).height(52.dp),
            shape = RoundedCornerShape(50)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(start = 16.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(text = "Ask Aerix AI…", color = palette.textMuted, fontSize = 12.sp)
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        textStyle = TextStyle(color = palette.text, fontSize = 12.sp),
                        cursorBrush = SolidColor(palette.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    palette.primary.copy(alpha = 0.95f),
                                    palette.primaryAlt.copy(alpha = 0.80f)
                                )
                            )
                        )
                        .aerixClickable(enabled = !sending, onClick = onSend),
                    contentAlignment = Alignment.Center
                ) {
                    if (sending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = palette.onPrimary
                        )
                    } else {
                        PlayGlyph(size = 14.dp, color = palette.onPrimary)
                    }
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.12f))
                .aerixClickable(onClick = onNewChat),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "+", color = palette.text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AerixAiSettingsPage(
    version: Version?,
    actions: AerixActions,
    onNavigate: (AerixRoute) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalAerixPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var testing by remember { mutableStateOf(false) }
    var showKey by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { AerixAi.attach(context) }

    AerixFrame(
        version = version,
        title = "AI settings",
        onBack = onBack,
        selected = AerixRoute.AI,
        onSelectTab = onNavigate,
        playLabel = "Play",
        playEnabled = false,
        onPlay = {},
        showPlay = false
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SectionCaption("MODEL")
            AiField(
                label = "Endpoint",
                value = AerixAi.endpoint,
                onValueChange = { AerixAi.endpoint = it },
                hint = "Any OpenAI-compatible /chat/completions URL"
            )
            AiField(
                label = "Model",
                value = AerixAi.model,
                onValueChange = { AerixAi.model = it },
                hint = "openai · mistral · gpt-4o-mini · llama"
            )
            AiField(
                label = "API key",
                value = AerixAi.apiKey,
                onValueChange = { AerixAi.apiKey = it },
                hint = "Optional — the default endpoint needs none",
                masked = !showKey,
                trailing = {
                    GlassChip(
                        text = if (showKey) "Hide" else "Show",
                        onClick = { showKey = !showKey }
                    )
                }
            )

            Spacer(Modifier.height(4.dp))
            SectionCaption("BEHAVIOUR")
            GlassRow(
                title = "Answer offline first",
                caption = "Skip the network and use the built-in tips",
                trailing = {
                    Spacer(Modifier.weight(1f))
                    ToggleSwitch(checked = AerixAi.useOfflineFirst) {
                        AerixAi.useOfflineFirst = it
                        AerixAi.persist()
                    }
                }
            )
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Creativity",
                            color = palette.text,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = String.format("%.1f", AerixAi.creativity),
                            color = palette.primaryAlt,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    AiSlider(
                        value = AerixAi.creativity,
                        onValueChange = {
                            AerixAi.creativity = it
                            AerixAi.persist()
                        }
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassCapsule(
                    text = if (testing) "Testing…" else "Test connection",
                    primary = true,
                    enabled = !testing,
                    onClick = {
                        testing = true
                        status = null
                        scope.launch {
                            val result = AerixAiClient.reply(
                                listOf(AerixAiMessage("user", "Reply with the single word: ready"))
                            )
                            status = result.fold(
                                onSuccess = { "Reachable · ${it.take(60)}" },
                                onFailure = { "Failed · ${it.message?.take(80)}" }
                            )
                            testing = false
                        }
                    }
                )
                GlassCapsule(
                    text = "Save",
                    onClick = {
                        AerixAi.persist()
                        actions.notify("AI settings saved")
                        status = "Saved"
                    }
                )
            }

            status?.let { line ->
                Text(text = line, color = palette.textMuted, fontSize = 10.sp, maxLines = 2)
            }

            Spacer(Modifier.height(8.dp))
            GlassRow(
                title = "Clear chats and current conversation",
                caption = "Keeps the endpoint, model and key",
                trailing = {
                    Spacer(Modifier.weight(1f))
                    GlassChip(
                        text = "Clear",
                        onClick = {
                            AerixAi.clearEverything()
                            status = "History cleared"
                        }
                    )
                }
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Aerix AI talks to whatever endpoint is set above. The default is the free, " +
                    "keyless Pollinations text API; nothing is stored outside this device except " +
                    "the messages you send to that endpoint.",
                color = palette.textMuted,
                fontSize = 9.sp,
                lineHeight = 13.sp
            )
        }
    }
}

@Composable
fun AerixAiHistoryPage(
    version: Version?,
    actions: AerixActions,
    onNavigate: (AerixRoute) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalAerixPalette.current
    val context = LocalContext.current

    LaunchedEffect(Unit) { AerixAi.attach(context) }

    AerixFrame(
        version = version,
        title = "AI history",
        onBack = onBack,
        selected = AerixRoute.AI,
        onSelectTab = onNavigate,
        playLabel = "Play",
        playEnabled = false,
        onPlay = {},
        showPlay = false,
        topTrailing = {
            GlassCapsule(text = "New chat", onClick = {
                AerixAi.startNewChat()
                onNavigate(AerixRoute.AI)
            })
        }
    ) {
        if (AerixAi.chats.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "No saved conversations yet", color = palette.text, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Chats are archived when you tap + in the AI tab",
                    color = palette.textMuted,
                    fontSize = 10.sp
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AerixAi.chats) { chat ->
                    GlassRow(
                        title = chat.title,
                        caption = "${chat.messages.size} messages · ${stampText(chat.stamp)}",
                        onClick = {
                            AerixAi.openChat(chat)
                            onNavigate(AerixRoute.AI)
                        },
                        trailing = {
                            Spacer(Modifier.weight(1f))
                            GlassChip(
                                text = "Delete",
                                onClick = {
                                    AerixAi.chats.remove(chat)
                                    AerixAi.persist()
                                    actions.notify("Conversation deleted")
                                }
                            )
                        }
                    )
                }
            }
        }
    }
}

/* ------------------------------ small pieces ------------------------------ */

@Composable
private fun SectionCaption(text: String) {
    Text(
        text = text,
        color = LocalAerixPalette.current.textMuted,
        fontSize = 9.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 6.dp, top = 2.dp)
    )
}

@Composable
private fun AiField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    hint: String? = null,
    masked: Boolean = false,
    trailing: (@Composable () -> Unit)? = null
) {
    val palette = LocalAerixPalette.current
    GlassPanel(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(text = label, color = palette.textMuted, fontSize = 9.sp)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty() && hint != null) {
                        Text(text = hint, color = palette.textMuted.copy(alpha = 0.7f), fontSize = 11.sp)
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        textStyle = TextStyle(color = palette.text, fontSize = 11.sp),
                        cursorBrush = SolidColor(palette.primary),
                        visualTransformation = if (masked) {
                            PasswordVisualTransformation()
                        } else {
                            VisualTransformation.None
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                trailing?.let {
                    Spacer(Modifier.width(8.dp))
                    it()
                }
            }
        }
    }
}

@Composable
private fun AiSlider(value: Float, onValueChange: (Float) -> Unit) {
    val palette = LocalAerixPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(20.dp)
            .aerixClickable(onClick = {})
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .align(Alignment.Center)
                .clip(RoundedCornerShape(2.dp))
                .background(Color.White.copy(alpha = 0.18f))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(value.coerceIn(0f, 1f))
                .height(4.dp)
                .align(Alignment.CenterStart)
                .clip(RoundedCornerShape(2.dp))
                .background(
                    Brush.horizontalGradient(listOf(palette.primary, palette.primaryAlt))
                )
        )
        // Tap/drag targets: five even stops, simple and reliable without extra imports.
        Row(modifier = Modifier.fillMaxWidth().height(20.dp)) {
            (0..4).forEach { step ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(20.dp)
                        .aerixClickable(onClick = { onValueChange(step / 4f) })
                )
            }
        }
    }
}

@Composable
private fun ToggleSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    val palette = LocalAerixPalette.current
    Box(
        modifier = Modifier
            .width(44.dp)
            .height(24.dp)
            .clip(RoundedCornerShape(50))
            .background(
                if (checked) {
                    Brush.horizontalGradient(listOf(palette.primary, palette.primaryAlt))
                } else {
                    Brush.horizontalGradient(
                        listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.16f))
                    )
                }
            )
            .aerixClickable(onClick = { onChange(!checked) })
    ) {
        Box(
            modifier = Modifier
                .padding(3.dp)
                .size(18.dp)
                .align(if (checked) Alignment.CenterEnd else Alignment.CenterStart)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

private fun stampText(stamp: Long): String {
    val delta = System.currentTimeMillis() - stamp
    val minutes = delta / 60_000L
    return when {
        minutes < 1 -> "just now"
        minutes < 60 -> "${minutes}m ago"
        minutes < 60 * 24 -> "${minutes / 60}h ago"
        else -> "${minutes / (60 * 24)}d ago"
    }
}
