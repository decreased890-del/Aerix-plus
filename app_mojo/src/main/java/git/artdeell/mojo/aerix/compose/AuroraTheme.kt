package git.artdeell.mojo.aerix.compose

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import git.artdeell.mojo.aerix.AerixStore

/**
 * Atmosphere presets for the AURORA CONSOLE Liquid Glass design system.
 */
enum class AuroraPreset(
    val id: String,
    val displayName: String,
    val skyTop: Color,
    val skyMid: Color,
    val skyHorizon: Color,
    val waterDeep: Color,
    val sunGlow: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val onGlassPrimary: Color,
    val onGlassSecondary: Color,
    val isDarkBase: Boolean
) {
    DAYBREAK(
        id = "daybreak",
        displayName = "Daybreak Aurora",
        skyTop = Color(0xFF3A8FB7),
        skyMid = Color(0xFF7CC4D4),
        skyHorizon = Color(0xFFFFD8B5),
        waterDeep = Color(0xFF1F6E82),
        sunGlow = Color(0xFFFFE6BE),
        accentPrimary = Color(0xFFF39376),
        accentSecondary = Color(0xFF4DCBD0),
        onGlassPrimary = Color(0xFFFFFFFF),
        onGlassSecondary = Color(0xE6F2FAFC),
        isDarkBase = false
    ),
    MIDNIGHT(
        id = "midnight",
        displayName = "Midnight Indigo",
        skyTop = Color(0xFF0A0F28),
        skyMid = Color(0xFF1C2758),
        skyHorizon = Color(0xFF564B8A),
        waterDeep = Color(0xFF090D20),
        sunGlow = Color(0xFF8B7AE6),
        accentPrimary = Color(0xFFA794FF),
        accentSecondary = Color(0xFF5BD2FF),
        onGlassPrimary = Color(0xFFFFFFFF),
        onGlassSecondary = Color(0xD6E4E8FF),
        isDarkBase = true
    ),
    SAKURA(
        id = "sakura",
        displayName = "Sakura Dusk",
        skyTop = Color(0xFF5A5B9F),
        skyMid = Color(0xFFD68BB8),
        skyHorizon = Color(0xFFFFD6C4),
        waterDeep = Color(0xFF4F3E6E),
        sunGlow = Color(0xFFFFE2C8),
        accentPrimary = Color(0xFFFF8DAA),
        accentSecondary = Color(0xFFFFC17C),
        onGlassPrimary = Color(0xFFFFFFFF),
        onGlassSecondary = Color(0xE6FFF2F6),
        isDarkBase = false
    ),
    FOREST(
        id = "forest",
        displayName = "Forest Mist",
        skyTop = Color(0xFF1E3B3A),
        skyMid = Color(0xFF3E7068),
        skyHorizon = Color(0xFFC5E1C8),
        waterDeep = Color(0xFF162C2B),
        sunGlow = Color(0xFFE0F2D8),
        accentPrimary = Color(0xFF5CD4A4),
        accentSecondary = Color(0xFFA8E07B),
        onGlassPrimary = Color(0xFFFFFFFF),
        onGlassSecondary = Color(0xE6EEF8F1),
        isDarkBase = true
    ),
    PURE_BLACK(
        id = "pure_black",
        displayName = "Pure Black",
        skyTop = Color(0xFF000000),
        skyMid = Color(0xFF030305),
        skyHorizon = Color(0xFF0A0B10),
        waterDeep = Color(0xFF000000),
        sunGlow = Color(0xFF1A1E2A),
        accentPrimary = Color(0xFFF39376),
        accentSecondary = Color(0xFF6DD4DF),
        onGlassPrimary = Color(0xFFFFFFFF),
        onGlassSecondary = Color(0xCCF0F2F7),
        isDarkBase = true
    );

    companion object {
        fun fromId(id: String?): AuroraPreset {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: DAYBREAK
        }
    }
}

/**
 * Process-wide observable Aurora Console theme state synchronized with AerixStore.
 */
object AuroraState {
    var preset by mutableStateOf(AuroraPreset.DAYBREAK)
    var glassOpacity by mutableFloatStateOf(0.28f)
    var parallaxCarousel by mutableStateOf(true)
    var hasCustomBackground by mutableStateOf(false)
    var bgIsVideo by mutableStateOf(false)
    var showSkinOnHome by mutableStateOf(false)
    var activeNavTab by mutableStateOf("play")
    var accountName by mutableStateOf("Player")

    @JvmStatic
    fun syncFromStore(context: Context) {
        val ts = AerixStore.loadTheme(context)
        preset = AuroraPreset.fromId(ts.auroraPreset)
        glassOpacity = ts.glassOpacity.coerceIn(0.08f, 0.65f)
        parallaxCarousel = ts.parallaxCarousel
        bgIsVideo = ts.bgIsVideo
        showSkinOnHome = ts.showSkinOnHome
        hasCustomBackground = AerixStore.hasCustomBackground(context)
    }

    @JvmStatic
    fun persist(context: Context) {
        val ts = AerixStore.loadTheme(context)
        ts.auroraPreset = preset.id
        ts.glassOpacity = glassOpacity.coerceIn(0.08f, 0.65f)
        ts.parallaxCarousel = parallaxCarousel
        ts.showSkinOnHome = showSkinOnHome
        AerixStore.saveTheme(context, ts)
    }

    @JvmStatic
    fun setTab(tab: String) {
        activeNavTab = tab
    }

    @JvmStatic
    fun setCustomBgActive(active: Boolean) {
        hasCustomBackground = active
    }

    @JvmStatic
    fun updateAccountName(name: String?) {
        accountName = if (!name.isNullOrBlank()) name else "Player"
    }

    /** Returns an optical glass tint ARGB color for legacy Java/XML screens. */
    @JvmStatic
    fun legacyGlassCardColor(): Int {
        val alpha = (glassOpacity.coerceIn(0.10f, 0.65f) * 255f).toInt()
        return if (hasCustomBackground || preset.isDarkBase) {
            android.graphics.Color.argb(alpha, 16, 20, 30)
        } else {
            android.graphics.Color.argb((alpha * 0.88f).toInt().coerceAtLeast(36), 22, 58, 76)
        }
    }

    @JvmStatic
    fun legacyGlassStrokeColor(): Int {
        return android.graphics.Color.argb(128, 255, 255, 255)
    }

    @JvmStatic
    fun legacyAccentColor(): Int {
        val c = preset.accentPrimary
        return android.graphics.Color.argb(
            255,
            (c.red * 255).toInt(),
            (c.green * 255).toInt(),
            (c.blue * 255).toInt()
        )
    }
}

private val AuroraTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        letterSpacing = 0.2.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        letterSpacing = 0.25.sp
    )
)

@Composable
fun AuroraMaterialTheme(content: @Composable () -> Unit) {
    val p = AuroraState.preset
    val scheme = darkColorScheme(
        primary = p.accentPrimary,
        secondary = p.accentSecondary,
        background = Color.Transparent,
        surface = Color(0x33FFFFFF),
        onPrimary = Color.White,
        onSecondary = Color(0xFF0A1D24),
        onBackground = p.onGlassPrimary,
        onSurface = p.onGlassPrimary
    )
    MaterialTheme(
        colorScheme = scheme,
        typography = AuroraTypography,
        content = content
    )
}
