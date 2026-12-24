package git.artdeell.mojo.aerix.compose

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Clean Material Design 3 surface backdrop matching Zalith Launcher 2.
 * Automatically stays transparent when a user sets a custom live video or image wallpaper.
 */
@Composable
fun AuroraHorizonBackdrop(
    preset: AuroraPreset = AuroraState.preset,
    parallaxOffset: Float = 0f,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (AuroraState.hasCustomBackground) Color.Transparent
                else MaterialTheme.colorScheme.background
            )
    )
}

/**
 * Tonal Material 3 container helper. Preserves signature for all existing screens.
 */
@Composable
fun Modifier.m3Surface(
    shape: Shape,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
    highlightBorder: Boolean = false
): Modifier {
    val bg = if (AuroraState.hasCustomBackground) {
        containerColor.copy(alpha = (AuroraState.glassOpacity + 0.56f).coerceIn(0.68f, 0.94f))
    } else {
        containerColor
    }
    return this
        .clip(shape)
        .background(color = bg, shape = shape)
        .border(
            width = if (highlightBorder) 1.5.dp else 0.75.dp,
            color = if (highlightBorder) MaterialTheme.colorScheme.primary else borderColor,
            shape = shape
        )
}

/**
 * Backward-compatible modifier redirecting all legacy glass calls to crisp Material 3 tonal surfaces.
 */
fun Modifier.liquidGlass(
    shape: Shape,
    opacity: Float = AuroraState.glassOpacity,
    tint: Color = Color.Unspecified,
    borderAlpha: Float = 0.55f,
    highlightBorder: Boolean = false
): Modifier {
    // Non-composable overload uses neutral translucent scrim only if called outside @Composable theme.
    val isLight = AuroraState.themeMode == ThemeMode.LIGHT
    val fill = if (isLight) {
        Color(0xFFEDF1F7).copy(alpha = if (AuroraState.hasCustomBackground) 0.84f else 0.96f)
    } else {
        Color(0xFF1F2329).copy(alpha = if (AuroraState.hasCustomBackground) 0.82f else 0.96f)
    }
    val stroke = if (highlightBorder) {
        AuroraState.preset.accentPrimary
    } else if (isLight) {
        Color(0xFFC3C7CF).copy(alpha = 0.65f)
    } else {
        Color(0xFF43474E).copy(alpha = 0.65f)
    }
    return this
        .clip(shape)
        .background(fill, shape)
        .border(if (highlightBorder) 1.5.dp else 0.75.dp, stroke, shape)
}

/**
 * Crisp Material 3 tonal card (surfaceContainerLow / surfaceContainer with subtle hairline border).
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    opacity: Float = AuroraState.glassOpacity,
    tint: Color = Color.Unspecified,
    highlightBorder: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.985f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "m3CardScale"
    )
    val cs = MaterialTheme.colorScheme
    val baseColor = when {
        highlightBorder -> cs.primaryContainer.copy(alpha = 0.48f)
        tint != Color.Unspecified && tint != Color.White -> {
            // Subtle tonal blend only when caller passed a genuine accent tint
            val blend = if (LocalIsDarkTheme.current) 0.16f else 0.12f
            Color(
                red = cs.surfaceContainerLow.red * (1f - blend) + tint.red * blend,
                green = cs.surfaceContainerLow.green * (1f - blend) + tint.green * blend,
                blue = cs.surfaceContainerLow.blue * (1f - blend) + tint.blue * blend,
                alpha = 1f
            )
        }
        else -> cs.surfaceContainerLow
    }
    val clickMod = if (onClick != null) {
        Modifier.clickable(interactionSource = interaction, indication = null, onClick = onClick)
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .scale(scale)
            .m3Surface(
                shape = shape,
                containerColor = baseColor,
                highlightBorder = highlightBorder
            )
            .then(clickMod)
            .padding(contentPadding),
        content = content
    )
}

/**
 * Genuine Material 3 tonal Filter/Action pill (secondaryContainer active, surfaceContainerHigh inactive).
 */
@Composable
fun LiquidGlassPill(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    active: Boolean = false,
    accentTint: Color? = null,
    onClick: (() -> Unit)? = null
) {
    val cs = MaterialTheme.colorScheme
    val shape = CircleShape
    val bgColor by animateColorAsState(
        targetValue = when {
            active -> cs.secondaryContainer
            accentTint != null -> accentTint.copy(alpha = if (LocalIsDarkTheme.current) 0.24f else 0.16f)
            else -> cs.surfaceContainerHigh
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "m3PillBg"
    )
    val contentColor = when {
        active -> cs.onSecondaryContainer
        else -> cs.onSurfaceVariant
    }
    val borderColor = when {
        active -> cs.primary.copy(alpha = 0.55f)
        else -> cs.outlineVariant.copy(alpha = 0.50f)
    }
    val clickMod = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }
    Row(
        modifier = modifier
            .clip(shape)
            .background(bgColor, shape)
            .border(if (active) 1.dp else 0.75.dp, borderColor, shape)
            .then(clickMod)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            color = contentColor,
            fontSize = 12.5.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Clean Material 3 tonal circular IconButton.
 */
@Composable
fun LiquidGlassCircleButton(
    icon: ImageVector,
    contentDescription: String,
    size: Dp = 40.dp,
    active: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val bg = if (active) cs.secondaryContainer else cs.surfaceContainerHigh
    val tint = if (active) cs.onSecondaryContainer else cs.onSurface
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bg, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(size * 0.50f)
        )
    }
}

/**
 * Authentic Material 3 Primary Filled CTA Button (e.g. Launch Game, Install New, Save).
 */
@Composable
fun CoralGlassButton(
    text: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    height: Dp = 48.dp,
    horizontalPadding: Dp = 24.dp,
    fontSize: TextUnit = 14.5.sp,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "m3BtnScale"
    )
    val bg = if (enabled) cs.primary else cs.onSurface.copy(alpha = 0.12f)
    val fg = if (enabled) cs.onPrimary else cs.onSurface.copy(alpha = 0.38f)
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = modifier
            .height(height)
            .scale(scale)
            .clip(shape)
            .background(bg, shape)
            .clickable(enabled = enabled, interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = horizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            color = fg,
            fontSize = fontSize,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.2.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Clean Material 3 SearchBar field (surfaceContainerHighest).
 */
@Composable
fun LiquidGlassSearchBar(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(cs.surfaceContainerHighest, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = AuroraIcons.Search,
            contentDescription = null,
            tint = cs.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    color = cs.onSurfaceVariant,
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = cs.onSurface,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Normal
                ),
                cursorBrush = SolidColor(cs.primary),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Native Material 3 Switch.
 */
@Composable
fun LiquidGlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = cs.onPrimary,
            checkedTrackColor = cs.primary,
            uncheckedThumbColor = cs.outline,
            uncheckedTrackColor = cs.surfaceContainerHighest,
            uncheckedBorderColor = cs.outline
        ),
        modifier = modifier
    )
}

/**
 * Native Material 3 Slider.
 */
@Composable
fun LiquidGlassSlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        onValueChangeFinished = onValueChangeFinished,
        colors = SliderDefaults.colors(
            thumbColor = cs.primary,
            activeTrackColor = cs.primary,
            inactiveTrackColor = cs.surfaceContainerHighest
        ),
        modifier = modifier
    )
}

/**
 * Clean, shadow-free Material 3 text component.
 * Automatically adapts hardcoded white colors to onSurface in Light Mode so legacy inner screens stay readable.
 */
@Composable
fun GlassText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = 14.sp,
    fontWeight: FontWeight = FontWeight.Normal,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Ellipsis
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val resolvedColor = when {
        color == Color.Unspecified -> cs.onSurface
        !isDark && color.red > 0.88f && color.green > 0.88f && color.blue > 0.88f -> {
            if (color.alpha < 0.86f) {
                cs.onSurfaceVariant.copy(alpha = (color.alpha + 0.14f).coerceAtMost(1f))
            } else {
                cs.onSurface
            }
        }
        else -> color
    }
    Text(
        text = text,
        modifier = modifier,
        color = resolvedColor,
        fontSize = fontSize,
        fontWeight = fontWeight,
        letterSpacing = letterSpacing,
        maxLines = maxLines,
        overflow = overflow
    )
}
