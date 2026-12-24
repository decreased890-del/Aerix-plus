package git.artdeell.mojo.aerix.compose

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Full-bleed luminous horizon backdrop for Aurora Console.
 * Renders cleanly behind crystal-clear optical Liquid Glass panels.
 * When a user's custom image/live video background is active, stays transparent so the video shines through.
 */
@Composable
fun AuroraHorizonBackdrop(
    preset: AuroraPreset = AuroraState.preset,
    parallaxOffset: Float = 0f,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        if (preset == AuroraPreset.PURE_BLACK) {
            drawRect(color = Color.Black)
            return@Canvas
        }

        // Sky-to-horizon atmospheric gradient
        drawRect(
            brush = Brush.verticalGradient(
                0f to preset.skyTop,
                0.46f to preset.skyMid,
                0.68f to preset.skyHorizon,
                0.73f to preset.waterDeep,
                1f to preset.waterDeep.copy(alpha = 0.96f)
            )
        )

        // Soft sunlit radial halo shifting gently with carousel parallax
        val sunX = w * (0.76f - parallaxOffset * 0.06f).coerceIn(0.15f, 0.90f)
        val sunY = h * 0.62f
        drawCircle(
            brush = Brush.radialGradient(
                0f to preset.sunGlow.copy(alpha = if (preset.isDarkBase) 0.36f else 0.72f),
                0.32f to preset.sunGlow.copy(alpha = if (preset.isDarkBase) 0.14f else 0.28f),
                1f to Color.Transparent,
                center = Offset(sunX, sunY),
                radius = w * 0.44f
            ),
            radius = w * 0.44f,
            center = Offset(sunX, sunY)
        )

        // Secondary dreamy atmospheric cloud bloom on the left
        val cloudX = w * (0.22f + parallaxOffset * 0.04f)
        drawCircle(
            brush = Brush.radialGradient(
                0f to Color.White.copy(alpha = if (preset.isDarkBase) 0.08f else 0.22f),
                1f to Color.Transparent,
                center = Offset(cloudX, h * 0.38f),
                radius = w * 0.36f
            ),
            radius = w * 0.36f,
            center = Offset(cloudX, h * 0.38f)
        )

        // Delicate specular water shimmer lines below horizon
        val waterTop = h * 0.69f
        drawRect(
            brush = Brush.verticalGradient(
                0f to preset.sunGlow.copy(alpha = if (preset.isDarkBase) 0.14f else 0.28f),
                0.35f to preset.skyMid.copy(alpha = 0.16f),
                1f to Color.Black.copy(alpha = if (preset.isDarkBase) 0.30f else 0.14f),
                startY = waterTop,
                endY = h
            ),
            topLeft = Offset(0f, waterTop),
            size = androidx.compose.ui.geometry.Size(w, h - waterTop)
        )

        // Subtle shimmering sun reflection ribbons on water
        val reflectionAlpha = if (preset.isDarkBase) 0.09f else 0.22f
        for (i in 0 until 6) {
            val ry = waterTop + (h - waterTop) * (0.06f + i * 0.14f)
            val rw = w * (0.30f - i * 0.032f).coerceAtLeast(0.08f)
            drawLine(
                brush = Brush.horizontalGradient(
                    0f to Color.Transparent,
                    0.5f to preset.sunGlow.copy(alpha = reflectionAlpha),
                    1f to Color.Transparent,
                    startX = sunX - rw,
                    endX = sunX + rw
                ),
                start = Offset(sunX - rw, ry),
                end = Offset(sunX + rw, ry),
                strokeWidth = (2.5f + i * 0.8f)
            )
        }

        // Whisper-soft distant mountain/island silhouette along horizon for depth
        if (!preset.isDarkBase || preset == AuroraPreset.FOREST) {
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, waterTop + 6f)
                lineTo(w * 0.10f, waterTop - h * 0.035f)
                lineTo(w * 0.24f, waterTop - h * 0.055f)
                lineTo(w * 0.40f, waterTop - h * 0.018f)
                lineTo(w * 0.56f, waterTop - h * 0.048f)
                lineTo(w * 0.72f, waterTop - h * 0.012f)
                lineTo(w * 0.88f, waterTop - h * 0.062f)
                lineTo(w, waterTop - h * 0.025f)
                lineTo(w, waterTop + 6f)
                close()
            }
            drawPath(
                path = path,
                color = preset.waterDeep.copy(alpha = if (preset.isDarkBase) 0.48f else 0.22f)
            )
        }
    }
}

/**
 * Optical crystal-clear Liquid Glass surface modifier (zero opaque milky white fill!).
 */
fun Modifier.liquidGlass(
    shape: Shape,
    opacity: Float = AuroraState.glassOpacity,
    tint: Color = Color.White,
    borderAlpha: Float = 0.68f,
    highlightBorder: Boolean = false
): Modifier {
    val safeAlpha = opacity.coerceIn(0.06f, 0.65f)
    val fillBrush = Brush.linearGradient(
        0f to tint.copy(alpha = (safeAlpha * 1.12f).coerceAtMost(0.70f)),
        0.52f to tint.copy(alpha = (safeAlpha * 0.62f).coerceAtMost(0.42f)),
        1f to tint.copy(alpha = (safeAlpha * 0.82f).coerceAtMost(0.54f))
    )
    val rimBrush = if (highlightBorder) {
        Brush.linearGradient(
            0f to Color.White.copy(alpha = 0.96f),
            0.45f to Color.White.copy(alpha = 0.48f),
            1f to AuroraState.preset.accentSecondary.copy(alpha = 0.88f)
        )
    } else {
        Brush.linearGradient(
            0f to Color.White.copy(alpha = borderAlpha),
            0.5f to Color.White.copy(alpha = borderAlpha * 0.34f),
            1f to Color.White.copy(alpha = borderAlpha * 0.72f)
        )
    }
    return this
        .clip(shape)
        .background(brush = fillBrush, shape = shape)
        .border(width = if (highlightBorder) 1.5.dp else 1.dp, brush = rimBrush, shape = shape)
        .drawBehind {
            // Subtle inner top sheen line mimicking curved glass lens refraction
            drawLine(
                brush = Brush.horizontalGradient(
                    0f to Color.Transparent,
                    0.5f to Color.White.copy(alpha = 0.42f),
                    1f to Color.Transparent
                ),
                start = Offset(size.width * 0.12f, 1.5f),
                end = Offset(size.width * 0.88f, 1.5f),
                strokeWidth = 1.6f
            )
        }
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    opacity: Float = AuroraState.glassOpacity * 0.85f,
    tint: Color = Color.White,
    highlightBorder: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.975f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "glassCardScale"
    )
    val clickMod = if (onClick != null) {
        Modifier.clickable(interactionSource = interaction, indication = null, onClick = onClick)
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .scale(scale)
            .liquidGlass(
                shape = shape,
                opacity = opacity,
                tint = tint,
                highlightBorder = highlightBorder
            )
            .then(clickMod)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun LiquidGlassPill(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    active: Boolean = false,
    accentTint: Color? = null,
    onClick: (() -> Unit)? = null
) {
    val shape = CircleShape
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.95f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "glassPillScale"
    )
    val baseTint = accentTint ?: Color.White
    val opacity = when {
        active -> (AuroraState.glassOpacity * 1.45f).coerceIn(0.28f, 0.56f)
        accentTint != null -> (AuroraState.glassOpacity * 1.25f).coerceIn(0.24f, 0.48f)
        else -> (AuroraState.glassOpacity * 0.78f).coerceIn(0.14f, 0.36f)
    }
    val clickMod = if (onClick != null) {
        Modifier.clickable(interactionSource = interaction, indication = null, onClick = onClick)
    } else {
        Modifier
    }
    Row(
        modifier = modifier
            .scale(scale)
            .liquidGlass(
                shape = shape,
                opacity = opacity,
                tint = baseTint,
                highlightBorder = active
            )
            .then(clickMod)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        GlassText(
            text = text,
            fontSize = 12.5.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
fun LiquidGlassCircleButton(
    icon: ImageVector,
    contentDescription: String,
    size: Dp = 42.dp,
    active: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "glassCircleScale"
    )
    Box(
        modifier = modifier
            .size(size)
            .scale(scale)
            .liquidGlass(
                shape = CircleShape,
                opacity = if (active) 0.44f else (AuroraState.glassOpacity * 0.95f).coerceIn(0.16f, 0.42f),
                highlightBorder = active
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(size * 0.48f)
        )
    }
}

/**
 * Iconic glossy warm coral-gold Liquid Glass primary CTA (PLAY, INSTALL, + New Instance, SAVE).
 */
@Composable
fun CoralGlassButton(
    text: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    height: Dp = 50.dp,
    horizontalPadding: Dp = 28.dp,
    fontSize: TextUnit = 15.sp,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.95f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "coralBtnScale"
    )
    val accent = AuroraState.preset.accentPrimary
    val warmEnd = Color(0xFFFFC178)
    val bgBrush = Brush.linearGradient(
        0f to accent.copy(alpha = if (enabled) 0.88f else 0.38f),
        0.55f to accent.copy(alpha = if (enabled) 0.72f else 0.30f),
        1f to warmEnd.copy(alpha = if (enabled) 0.85f else 0.35f)
    )
    val rimBrush = Brush.linearGradient(
        0f to Color.White.copy(alpha = 0.92f),
        0.45f to Color.White.copy(alpha = 0.45f),
        1f to warmEnd.copy(alpha = 0.92f)
    )
    Row(
        modifier = modifier
            .height(height)
            .scale(scale)
            .clip(CircleShape)
            .background(bgBrush, CircleShape)
            .border(1.3.dp, rimBrush, CircleShape)
            .drawBehind {
                // Glossy top capsule reflection arc
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0f to Color.White.copy(alpha = 0.34f),
                        1f to Color.Transparent
                    ),
                    topLeft = Offset(size.width * 0.08f, 2f),
                    size = androidx.compose.ui.geometry.Size(size.width * 0.84f, size.height * 0.42f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height * 0.3f)
                )
            }
            .clickable(enabled = enabled, interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = horizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        GlassText(
            text = text,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
            maxLines = 1
        )
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun LiquidGlassSearchBar(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(42.dp)
            .liquidGlass(
                shape = CircleShape,
                opacity = (AuroraState.glassOpacity * 0.82f).coerceIn(0.14f, 0.38f)
            )
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = AuroraIcons.Search,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.size(17.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                GlassText(
                    text = placeholder,
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.35f),
                        offset = Offset(0f, 1f),
                        blurRadius = 4f
                    )
                ),
                cursorBrush = SolidColor(Color.White),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun LiquidGlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) AuroraState.preset.accentSecondary.copy(alpha = 0.78f)
        else Color.White.copy(alpha = 0.22f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "switchTrack"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "switchThumb"
    )
    Box(
        modifier = modifier
            .width(48.dp)
            .height(26.dp)
            .clip(CircleShape)
            .background(trackColor, CircleShape)
            .border(1.dp, Color.White.copy(alpha = 0.72f), CircleShape)
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(22.dp)
                .clip(CircleShape)
                .background(Color.White, CircleShape)
                .drawBehind {
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.14f),
                        style = Stroke(width = 1f)
                    )
                }
        )
    }
}

@Composable
fun LiquidGlassSlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        onValueChangeFinished = onValueChangeFinished,
        colors = SliderDefaults.colors(
            thumbColor = Color.White,
            activeTrackColor = AuroraState.preset.accentPrimary,
            inactiveTrackColor = Color.White.copy(alpha = 0.26f)
        ),
        modifier = modifier
    )
}

@Composable
fun GlassText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    fontSize: TextUnit = 14.sp,
    fontWeight: FontWeight = FontWeight.Normal,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Ellipsis
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        letterSpacing = letterSpacing,
        maxLines = maxLines,
        overflow = overflow,
        style = TextStyle(
            shadow = Shadow(
                color = Color.Black.copy(alpha = 0.34f),
                offset = Offset(0f, 1.5f),
                blurRadius = 6f
            )
        )
    )
}
