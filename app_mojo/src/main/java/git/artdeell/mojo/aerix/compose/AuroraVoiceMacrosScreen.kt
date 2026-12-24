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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

data class AuroraMacroItem(
    val id: String,
    val phrase: String,
    val subtitle: String,
    val enabled: Boolean
)

object AuroraVoiceMacrosBridge {
    interface ToggleListener { fun onToggle(id: String, enabled: Boolean) }
    interface AddListener { fun onAdd(phrase: String, url: String) }

    private var macros by mutableStateOf<List<AuroraMacroItem>>(emptyList())

    @JvmStatic
    fun update(list: List<AuroraMacroItem>) {
        macros = list
    }

    @JvmStatic
    fun bind(
        composeView: ComposeView,
        onBack: Runnable,
        onToggle: ToggleListener,
        onAdd: AddListener
    ) {
        composeView.setContent {
            AuroraMaterialTheme {
                AuroraVoiceMacrosScreen(
                    macros = macros,
                    onBack = { onBack.run() },
                    onToggle = { id, en -> onToggle.onToggle(id, en) },
                    onAdd = { p, u -> onAdd.onAdd(p, u) }
                )
            }
        }
    }
}

@Composable
private fun AuroraVoiceMacrosScreen(
    macros: List<AuroraMacroItem>,
    onBack: () -> Unit,
    onToggle: (String, Boolean) -> Unit,
    onAdd: (String, String) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }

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
                GlassText("Voice Macros", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                GlassText(
                    "Say \"Aerix, <phrase>\" to run shortcuts hands-free",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            CoralGlassButton(
                text = "New Macro",
                leadingIcon = AuroraIcons.Plus,
                height = 42.dp,
                horizontalPadding = 18.dp,
                fontSize = 13.sp,
                onClick = { showAdd = true }
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 260.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(macros, key = { it.id }) { m ->
                LiquidGlassCard(
                    cornerRadius = 20.dp,
                    opacity = (AuroraState.glassOpacity * 0.86f).coerceIn(0.15f, 0.38f),
                    highlightBorder = m.enabled,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            GlassText(
                                "\"Aerix, ${m.phrase}\"",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(2.dp))
                            GlassText(
                                m.subtitle,
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        LiquidGlassSwitch(
                            checked = m.enabled,
                            onCheckedChange = { onToggle(m.id, it) }
                        )
                    }
                }
            }
        }
    }

    if (showAdd) {
        var phrase by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { showAdd = false }) {
            LiquidGlassCard(
                cornerRadius = 24.dp,
                opacity = 0.34f,
                highlightBorder = true,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassText("New Voice Macro", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    GlassField("Trigger phrase (e.g. open youtube)", phrase) { phrase = it }
                    GlassField("URL to open (https://...)", url) { url = it }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        LiquidGlassPill(text = "Cancel", onClick = { showAdd = false })
                        Spacer(Modifier.width(8.dp))
                        CoralGlassButton(
                            text = "Add",
                            height = 38.dp,
                            horizontalPadding = 20.dp,
                            fontSize = 12.5.sp,
                            onClick = {
                                if (phrase.isNotBlank() && url.isNotBlank()) {
                                    onAdd(phrase.trim(), url.trim())
                                    showAdd = false
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassField(placeholder: String, value: String, onValueChange: (String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(shape = RoundedCornerShape(14.dp), opacity = 0.22f)
            .padding(horizontal = 14.dp, vertical = 11.dp)
    ) {
        if (value.isEmpty()) {
            GlassText(placeholder, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
