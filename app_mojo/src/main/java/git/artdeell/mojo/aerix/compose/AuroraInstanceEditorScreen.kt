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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.window.Dialog

data class AuroraInstanceEditorState(
    val name: String = "",
    val versionId: String = "",
    val controlLayout: String = "",
    val jvmArgs: String = "",
    val runtimeLabel: String = "<Default>",
    val rendererLabel: String = "Global Default",
    val sharedData: Boolean = false,
    val icon: Bitmap? = null
)

object AuroraInstanceEditorBridge {
    interface SaveListener {
        fun onSave(name: String, versionId: String, controlLayout: String, jvmArgs: String, sharedData: Boolean)
    }
    interface ContentListener { fun onPickContent(contentType: String) }

    private var state by mutableStateOf(AuroraInstanceEditorState())

    @JvmStatic
    fun update(newState: AuroraInstanceEditorState) {
        state = newState
    }

    @JvmStatic
    fun setIcon(bmp: Bitmap?) {
        state = state.copy(icon = bmp)
    }

    @JvmStatic
    fun setVersion(ver: String) {
        state = state.copy(versionId = ver)
    }

    @JvmStatic
    fun setControl(ctrl: String) {
        state = state.copy(controlLayout = ctrl)
    }

    @JvmStatic
    fun setRuntimeLabel(lbl: String) {
        state = state.copy(runtimeLabel = lbl)
    }

    @JvmStatic
    fun setRendererLabel(lbl: String) {
        state = state.copy(rendererLabel = lbl)
    }

    @JvmStatic
    fun bind(
        composeView: ComposeView,
        onBack: Runnable,
        onPickIcon: Runnable,
        onPickVersion: Runnable,
        onPickControl: Runnable,
        onPickRuntime: Runnable,
        onPickRenderer: Runnable,
        onAddContent: ContentListener,
        onDelete: Runnable,
        onSave: SaveListener
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraInstanceEditorScreen(
                    state = state,
                    onBack = { onBack.run() },
                    onPickIcon = { onPickIcon.run() },
                    onPickVersion = { onPickVersion.run() },
                    onPickControl = { onPickControl.run() },
                    onPickRuntime = { onPickRuntime.run() },
                    onPickRenderer = { onPickRenderer.run() },
                    onAddContent = { onAddContent.onPickContent(it) },
                    onDelete = { onDelete.run() },
                    onSave = { n, v, c, j, s -> onSave.onSave(n, v, c, j, s) }
                )
            }
        }
    }
}

@Composable
private fun AuroraInstanceEditorScreen(
    state: AuroraInstanceEditorState,
    onBack: () -> Unit,
    onPickIcon: () -> Unit,
    onPickVersion: () -> Unit,
    onPickControl: () -> Unit,
    onPickRuntime: () -> Unit,
    onPickRenderer: () -> Unit,
    onAddContent: (String) -> Unit,
    onDelete: () -> Unit,
    onSave: (String, String, String, String, Boolean) -> Unit
) {
    var name by remember(state.name) { mutableStateOf(state.name) }
    var jvmArgs by remember(state.jvmArgs) { mutableStateOf(state.jvmArgs) }
    var sharedData by remember(state.sharedData) { mutableStateOf(state.sharedData) }
    var showAddModal by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            LiquidGlassCircleButton(icon = AuroraIcons.Back, contentDescription = "Back", size = 38.dp, onClick = onBack)
            Spacer(Modifier.width(12.dp))
            GlassText("Instance Editor", fontSize = 21.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            LiquidGlassPill(text = "Add Content", icon = AuroraIcons.Plus, onClick = { showAddModal = true })
            Spacer(Modifier.width(8.dp))
            LiquidGlassPill(text = "Delete", accentTint = Color(0xFFFF6B6B), onClick = onDelete)
            Spacer(Modifier.width(8.dp))
            CoralGlassButton(
                text = "SAVE",
                height = 40.dp,
                horizontalPadding = 22.dp,
                fontSize = 13.sp,
                onClick = { onSave(name.trim(), state.versionId, state.controlLayout, jvmArgs.trim(), sharedData) }
            )
        }

        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Identity card
            LiquidGlassCard(cornerRadius = 22.dp, opacity = (AuroraState.glassOpacity * 0.88f).coerceIn(0.15f, 0.40f), contentPadding = PaddingValues(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                            .clickable(onClick = onPickIcon),
                        contentAlignment = Alignment.Center
                    ) {
                        if (state.icon != null) {
                            Image(bitmap = state.icon.asImageBitmap(), contentDescription = "Instance Icon", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        } else {
                            GlassText("ICON", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        GlassText("INSTANCE NAME", fontSize = 10.5.sp, color = Color.White.copy(alpha = 0.72f))
                        Box(
                            modifier = Modifier.fillMaxWidth().liquidGlass(RoundedCornerShape(14.dp), opacity = 0.22f).padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            BasicTextField(
                                value = name,
                                onValueChange = { name = it },
                                singleLine = true,
                                textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        GlassText("Tap icon to crop & customize cover artwork", fontSize = 10.5.sp, color = Color.White.copy(alpha = 0.68f))
                    }
                }
            }

            // Pickers grid
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                EditorPickerCard("GAME VERSION", state.versionId.ifBlank { "Select version" }, "Change", Modifier.weight(1f), onPickVersion)
                EditorPickerCard("CONTROL LAYOUT", state.controlLayout.ifBlank { "Global default" }, "Browse", Modifier.weight(1f), onPickControl)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                EditorPickerCard("JAVA RUNTIME", state.runtimeLabel, "Switch", Modifier.weight(1f), onPickRuntime)
                EditorPickerCard("RENDERER", state.rendererLabel, "Switch", Modifier.weight(1f), onPickRenderer)
            }

            // JVM Args & Shared Data
            LiquidGlassCard(cornerRadius = 22.dp, opacity = (AuroraState.glassOpacity * 0.84f).coerceIn(0.14f, 0.36f), contentPadding = PaddingValues(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassText("JVM ARGUMENTS", fontSize = 10.5.sp, color = Color.White.copy(alpha = 0.72f))
                    Box(
                        modifier = Modifier.fillMaxWidth().liquidGlass(RoundedCornerShape(14.dp), opacity = 0.20f).padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        if (jvmArgs.isEmpty()) {
                            GlassText("Optional custom Java flags...", fontSize = 12.5.sp, color = Color.White.copy(alpha = 0.60f))
                        }
                        BasicTextField(
                            value = jvmArgs,
                            onValueChange = { jvmArgs = it },
                            singleLine = true,
                            textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 12.5.sp, fontWeight = FontWeight.Medium),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            GlassText("Use Shared Game Data", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                            GlassText(
                                if (sharedData) "Shares worlds, options & mods across instances" else "Isolated instance folder (recommended)",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                        }
                        LiquidGlassSwitch(checked = sharedData, onCheckedChange = { sharedData = it })
                    }
                }
            }
        }
    }

    if (showAddModal) {
        Dialog(onDismissRequest = { showAddModal = false }) {
            LiquidGlassCard(
                cornerRadius = 26.dp,
                opacity = 0.34f,
                highlightBorder = true,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GlassText("Add Content to Instance", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        LiquidGlassPill(text = "Close", onClick = { showAddModal = false })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ContentTile("Shader", "Lighting & visuals", Modifier.weight(1f)) { showAddModal = false; onAddContent("shader") }
                        ContentTile("Mod", "Gameplay & FPS", Modifier.weight(1f)) { showAddModal = false; onAddContent("mod") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ContentTile("Resource Pack", "Textures & audio", Modifier.weight(1f)) { showAddModal = false; onAddContent("resourcepack") }
                        ContentTile("World", "Maps & saves", Modifier.weight(1f)) { showAddModal = false; onAddContent("world") }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorPickerCard(label: String, value: String, action: String, modifier: Modifier, onClick: () -> Unit) {
    LiquidGlassCard(
        cornerRadius = 20.dp,
        opacity = (AuroraState.glassOpacity * 0.84f).coerceIn(0.14f, 0.36f),
        onClick = onClick,
        modifier = modifier,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                GlassText(label, fontSize = 10.sp, color = Color.White.copy(alpha = 0.70f), letterSpacing = 0.7.sp)
                Spacer(Modifier.height(2.dp))
                GlassText(value, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(8.dp))
            LiquidGlassPill(text = action, onClick = onClick)
        }
    }
}

@Composable
private fun ContentTile(title: String, subtitle: String, modifier: Modifier, onClick: () -> Unit) {
    LiquidGlassCard(
        cornerRadius = 18.dp,
        opacity = 0.24f,
        onClick = onClick,
        modifier = modifier,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            GlassText(title, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
            GlassText(subtitle, fontSize = 11.sp, color = Color.White.copy(alpha = 0.74f))
        }
    }
}
