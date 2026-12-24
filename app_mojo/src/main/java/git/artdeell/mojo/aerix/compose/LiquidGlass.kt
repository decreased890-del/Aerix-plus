package git.artdeell.mojo.aerix.compose

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
 * Clean full-bleed tonal backdrop shown only when user clears the built-in forest wallpaper.
 */
@Composable
fun AuroraHorizonBackdrop(
    preset: AuroraPreset,
    parallaxOffset: Float = 0f,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val baseBrush = Brush.verticalGradient(
        colors = listOf(
            cs.background,
            if (isDark) cs.surfaceContainerLow else cs.surfaceContainer,
            cs.background
        )
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(baseBrush)
    )
}

/**
 * Tactile solid wallpaper-tinted M3 Expressive surface modifier (zero blur lag, zero wireframe clutter).
 */
@Composable
fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(18.dp),
    opacity: Float = AuroraState.glassOpacity,
    tint: Color = Color.Unspecified,
    borderAlpha: Float = 0f,
    highlightBorder: Boolean = false
): Modifier {
    val cs = MaterialTheme.colorScheme
    val alpha = opacity.coerceIn(0.68f, 0.96f)
    val baseColor = when {
        highlightBorder -> cs.primaryContainer.copy(alpha = alpha)
        tint != Color.Unspecified && tint != Color.White -> {
            val blend = if (LocalIsDarkTheme.current) 0.14f else 0.10f
            Color(
                red = cs.surfaceContainer.red * (1f - blend) + tint.red * blend,
                green = cs.surfaceContainer.green * (1f - blend) + tint.green * blend,
                blue = cs.surfaceContainer.blue * (1f - blend) + tint.blue * blend,
                alpha = alpha
            )
        }
        else -> cs.surfaceContainer.copy(alpha = alpha)
    }

    val mod = this
        .clip(shape)
        .background(baseColor, shape)

    return if (highlightBorder) {
        mod.border(width = 1.5.dp, color = cs.primary, shape = shape)
    } else {
        mod
    }
}

/**
 * Tactile Material 3 Expressive Surface card with soft 3D elevation, solid forest-tinted fill,
 * native ink ripples, and zero harsh wireframe borders.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    opacity: Float = AuroraState.glassOpacity,
    tint: Color = Color.Unspecified,
    highlightBorder: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(cornerRadius)
    val cardAlpha = AuroraState.glassOpacity.coerceIn(0.72f, 0.96f)
    val base = when {
        tint != Color.Unspecified && tint != Color.White -> {
            val blend = if (LocalIsDarkTheme.current) 0.14f else 0.10f
            Color(
                red = cs.surfaceContainer.red * (1f - blend) + tint.red * blend,
                green = cs.surfaceContainer.green * (1f - blend) + tint.green * blend,
                blue = cs.surfaceContainer.blue * (1f - blend) + tint.blue * blend,
                alpha = cardAlpha
            )
        }
        else -> cs.surfaceContainer.copy(alpha = cardAlpha)
    }
    val border = if (highlightBorder) BorderStroke(1.5.dp, cs.primary) else null
    val elev = if (highlightBorder) 6.dp else 4.dp

    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = shape,
            color = base,
            contentColor = cs.onSurface,
            border = border,
            shadowElevation = elev,
            modifier = modifier
        ) {
            Box(modifier = Modifier.padding(contentPadding), content = content)
        }
    } else {
        Surface(
            shape = shape,
            color = base,
            contentColor = cs.onSurface,
            border = border,
            shadowElevation = elev,
            modifier = modifier
        ) {
            Box(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

/**
 * Tactile Material 3 Expressive tonal pill with silky spring color animation & ink ripple.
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
    val bgColor by animateColorAsState(
        targetValue = when {
            active -> cs.primary
            accentTint != null -> accentTint.copy(alpha = if (LocalIsDarkTheme.current) 0.24f else 0.16f)
            else -> cs.surfaceContainerHigh
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "m3PillBg"
    )
    val contentColor = when {
        active -> cs.onPrimary
        accentTint != null -> if (LocalIsDarkTheme.current) Color(0xFFFFB2AE) else accentTint
        else -> cs.onSurfaceVariant
    }
    val pillBody: @Composable () -> Unit = {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                color = contentColor,
                fontSize = 12.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = bgColor,
            contentColor = contentColor,
            modifier = modifier
        ) { pillBody() }
    } else {
        Surface(
            shape = CircleShape,
            color = bgColor,
            contentColor = contentColor,
            modifier = modifier
        ) { pillBody() }
    }
}

/**
 * Tactile Material 3 tonal circular IconButton with crisp ripple.
 */
@Composable
fun LiquidGlassCircleButton(
    icon: ImageVector,
    contentDescription: String,
    size: Dp = 38.dp,
    active: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val bg = if (active) cs.primary else cs.surfaceContainerHigh
    val tint = if (active) cs.onPrimary else cs.onSurface
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = bg,
        contentColor = tint,
        shadowElevation = 2.dp,
        modifier = modifier.size(size)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(size * 0.48f)
            )
        }
    }
}

/**
 * Vibrant Material 3 Primary Filled CTA button (Forest Lime `#A8EA42` with crisp dark text!).
 */
@Composable
fun CoralGlassButton(
    text: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    height: Dp = 40.dp,
    horizontalPadding: Dp = 18.dp,
    fontSize: TextUnit = 13.sp,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val bg = if (enabled) cs.primary else cs.onSurface.copy(alpha = 0.12f)
    val fg = if (enabled) cs.onPrimary else cs.onSurface.copy(alpha = 0.38f)

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        color = bg,
        contentColor = fg,
        shadowElevation = if (enabled) 4.dp else 0.dp,
        modifier = modifier.height(height)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = horizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                color = fg,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.25.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/**
 * Clean borderless Material 3 SearchBar field.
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
            .height(38.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(cs.surfaceContainerHigh.copy(alpha = 0.94f))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = AuroraIcons.Search,
            contentDescription = null,
            tint = cs.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    color = cs.onSurfaceVariant,
                    fontSize = 13.sp,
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
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal
                ),
                cursorBrush = SolidColor(cs.primary),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Native Material 3 Switch (vibrant lime track!).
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
 * Native Material 3 Slider (vibrant lime fill!).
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
 * Automatically adapts hardcoded near-white colors to onSurface / onSurfaceVariant across all screens.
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
    val resolvedColor = when {
        color == Color.Unspecified -> cs.onSurface
        color.red > 0.88f && color.green > 0.88f && color.blue > 0.88f -> {
            if (color.alpha < 0.86f) cs.onSurfaceVariant else cs.onSurface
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
