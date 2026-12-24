package git.artdeell.mojo.aerix.compose

import androidx.compose.material3.MaterialTheme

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object AuroraAiSettingsBridge {
    interface SaveListener {
        fun onSave(
            providerMode: String,
            baseUrl: String,
            apiKey: String,
            chatModel: String,
            imageModel: String,
            offlineCrashDoctor: Boolean,
            enableImageGen: Boolean,
            autoSaveImages: Boolean,
            redactTokens: Boolean,
            autoDetectLang: Boolean,
            translateFixes: Boolean,
            voiceProfile: String,
            voiceSpeed: Float,
            voicePitch: Float,
            handsFree: Boolean,
            showCaptions: Boolean,
            bgVoice: Boolean
        )
    }

    private var customActive by mutableStateOf(false)
    private var providerMode by mutableStateOf("byok")
    private var baseUrl by mutableStateOf("https://api.openai.com/v1")
    private var apiKey by mutableStateOf("")
    private var chatModel by mutableStateOf("gpt-4o-mini")
    private var imageModel by mutableStateOf("gpt-image-1")
    private var offlineCrashDoctor by mutableStateOf(true)
    private var enableImageGen by mutableStateOf(true)
    private var autoSaveImages by mutableStateOf(true)
    private var redactTokens by mutableStateOf(true)
    private var storageUsed by mutableStateOf("")
    private var storageDetail by mutableStateOf("")
    private var currentLanguageLabel by mutableStateOf("English (US)")
    private var autoDetectLang by mutableStateOf(true)
    private var translateFixes by mutableStateOf(true)
    private var voiceProfile by mutableStateOf("Atlas")
    private var voiceSpeed by mutableFloatStateOf(1.0f)
    private var voicePitch by mutableFloatStateOf(1.0f)
    private var handsFree by mutableStateOf(true)
    private var showCaptions by mutableStateOf(true)
    private var bgVoice by mutableStateOf(false)

    @JvmStatic
    fun load(
        isCustom: Boolean,
        mode: String,
        url: String,
        key: String,
        cModel: String,
        iModel: String,
        crashDoc: Boolean,
        imgGen: Boolean,
        autoSave: Boolean,
        redact: Boolean,
        usedText: String,
        detailText: String,
        langLabel: String,
        autoLang: Boolean,
        transFix: Boolean,
        vProfile: String,
        vSpeed: Float,
        vPitch: Float,
        hf: Boolean,
        captions: Boolean,
        bgV: Boolean
    ) {
        customActive = isCustom
        providerMode = mode
        baseUrl = url
        apiKey = key
        chatModel = cModel
        imageModel = iModel
        offlineCrashDoctor = crashDoc
        enableImageGen = imgGen
        autoSaveImages = autoSave
        redactTokens = redact
        storageUsed = usedText
        storageDetail = detailText
        currentLanguageLabel = langLabel
        autoDetectLang = autoLang
        translateFixes = transFix
        voiceProfile = vProfile
        voiceSpeed = vSpeed
        voicePitch = vPitch
        handsFree = hf
        showCaptions = captions
        bgVoice = bgV
    }

    @JvmStatic
    fun setLanguageLabel(label: String) {
        currentLanguageLabel = label
    }

    @JvmStatic
    fun setStorage(usedText: String, detailText: String) {
        storageUsed = usedText
        storageDetail = detailText
    }

    @JvmStatic
    fun bind(
        composeView: ComposeView,
        onBack: Runnable,
        onPickLanguage: Runnable,
        onClearHistory: Runnable,
        onTestAi: SaveListener,
        onSave: SaveListener
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                val emit: (SaveListener) -> Unit = { l ->
                    l.onSave(
                        providerMode, baseUrl.trim(), apiKey.trim(), chatModel.trim(), imageModel.trim(),
                        offlineCrashDoctor, enableImageGen, autoSaveImages, redactTokens,
                        autoDetectLang, translateFixes, voiceProfile, voiceSpeed, voicePitch,
                        handsFree, showCaptions, bgVoice
                    )
                }
                AuroraAiSettingsScreen(
                    onBack = { onBack.run() },
                    onPickLanguage = { onPickLanguage.run() },
                    onClearHistory = { onClearHistory.run() },
                    onTestAi = { emit(onTestAi) },
                    onSave = { emit(onSave) }
                )
            }
        }
    }

    @Composable
    private fun AuroraAiSettingsScreen(
        onBack: () -> Unit,
        onPickLanguage: () -> Unit,
        onClearHistory: () -> Unit,
        onTestAi: () -> Unit,
        onSave: () -> Unit
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                LiquidGlassCircleButton(icon = AuroraIcons.Back, contentDescription = "Back", size = 38.dp, onClick = onBack)
                Spacer(Modifier.width(12.dp))
                GlassText("Aerix AI · Language & Voice", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                LiquidGlassPill(text = if (customActive) "Custom API" else "Built-in Free AI", active = !customActive)
            }

            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // LEFT: Provider + Storage
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidGlassCard(cornerRadius = 22.dp, opacity = (AuroraState.glassOpacity * 0.86f).coerceIn(0.14f, 0.38f), contentPadding = PaddingValues(14.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassText("AI PROVIDER", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 0.8.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                LiquidGlassPill(text = "Own API Key", active = providerMode == "byok", modifier = Modifier.weight(1f), onClick = { providerMode = "byok" })
                                LiquidGlassPill(text = "Proxy URL", active = providerMode == "proxy", modifier = Modifier.weight(1f), onClick = { providerMode = "proxy" })
                            }
                            SettingsInput("Base URL", baseUrl) { baseUrl = it }
                            SettingsInput("API Key (device only)", apiKey, secret = true) { apiKey = it }
                            SettingsInput("Chat Model", chatModel) { chatModel = it }
                            SettingsInput("Image Model", imageModel) { imageModel = it }
                            ToggleRow("Offline Crash Doctor", offlineCrashDoctor) { offlineCrashDoctor = it }
                            ToggleRow("Enable Image Generation", enableImageGen) { enableImageGen = it }
                            ToggleRow("Auto-Save to Pictures/AERIX AI/", autoSaveImages) { autoSaveImages = it }
                            ToggleRow("Redact Tokens & Emails", redactTokens) { redactTokens = it }
                        }
                    }
                    LiquidGlassCard(cornerRadius = 22.dp, opacity = (AuroraState.glassOpacity * 0.84f).coerceIn(0.14f, 0.36f), contentPadding = PaddingValues(14.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            GlassText("LOCAL STORAGE", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 0.8.sp)
                            GlassText(storageUsed, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            GlassText(storageDetail, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(2.dp))
                            LiquidGlassPill(text = "Clear Chat History", accentTint = Color(0xFFFF6B6B), onClick = onClearHistory)
                        }
                    }
                }

                // RIGHT: Language + Live Voice
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidGlassCard(cornerRadius = 22.dp, opacity = (AuroraState.glassOpacity * 0.86f).coerceIn(0.14f, 0.38f), contentPadding = PaddingValues(14.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassText("LANGUAGE", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 0.8.sp)
                            Row(
                                modifier = Modifier.fillMaxWidth().liquidGlass(RoundedCornerShape(14.dp), opacity = 0.22f).clickable(onClick = onPickLanguage).padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GlassText(currentLanguageLabel, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                GlassText("Change", fontSize = 11.5.sp, color = AuroraState.preset.accentPrimary)
                            }
                            ToggleRow("Auto-Detect Spoken Language", autoDetectLang) { autoDetectLang = it }
                            ToggleRow("Translate Crash Fixes", translateFixes) { translateFixes = it }
                        }
                    }

                    LiquidGlassCard(cornerRadius = 22.dp, opacity = (AuroraState.glassOpacity * 0.86f).coerceIn(0.14f, 0.38f), contentPadding = PaddingValues(14.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassText("LIVE VOICE PROFILE", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 0.8.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Atlas", "Nova", "Echo", "Sage").forEach { p ->
                                    LiquidGlassPill(text = p, active = voiceProfile == p, modifier = Modifier.weight(1f), onClick = { voiceProfile = p })
                                }
                            }
                            GlassText("Speed: ${"%.1f".format(voiceSpeed)}x", fontSize = 12.sp)
                            LiquidGlassSlider(value = voiceSpeed, valueRange = 0.6f..1.8f, onValueChange = { voiceSpeed = it })
                            GlassText("Pitch: ${"%.1f".format(voicePitch)}x", fontSize = 12.sp)
                            LiquidGlassSlider(value = voicePitch, valueRange = 0.6f..1.6f, onValueChange = { voicePitch = it })
                            ToggleRow("Hands-Free Listening", handsFree) { handsFree = it }
                            ToggleRow("Show Live Captions", showCaptions) { showCaptions = it }
                            ToggleRow("Background Voice In Game", bgVoice) { bgVoice = it }
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LiquidGlassPill(text = "Test AI Connection", modifier = Modifier.height(44.dp), onClick = onTestAi)
                CoralGlassButton(
                    text = "SAVE SETTINGS",
                    height = 44.dp,
                    horizontalPadding = 24.dp,
                    fontSize = 13.5.sp,
                    modifier = Modifier.weight(1f),
                    onClick = onSave
                )
            }
        }
    }
}

@Composable
private fun SettingsInput(label: String, value: String, secret: Boolean = false, onValueChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        GlassText(label, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box(
            modifier = Modifier.fillMaxWidth().liquidGlass(RoundedCornerShape(12.dp), opacity = 0.20f).padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
                textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 12.5.sp, fontWeight = FontWeight.Medium),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        GlassText(label, fontSize = 12.5.sp, modifier = Modifier.weight(1f))
        LiquidGlassSwitch(checked = checked, onCheckedChange = onChange)
    }
}
