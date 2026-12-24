package git.artdeell.mojo.aerix.compose

import android.content.Context
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import git.artdeell.mojo.aerix.AerixStore

val LocalIsDarkTheme = compositionLocalOf { true }

/**
 * Appearance mode following genuine Material Design 3 conventions.
 */
enum class ThemeMode(val id: String, val displayName: String) {
    SYSTEM("system", "Follow System"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromId(id: String?): ThemeMode {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: DARK
        }
    }
}

/**
 * Material 3 Expressive color palettes for AERIX.
 * Default is DYNAMIC_LIME — forest-tinted olive tonal surfaces with vibrant lime-green accent.
 */
enum class AuroraPreset(
    val id: String,
    val displayName: String,
    val swatch: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val isDarkBase: Boolean = true
) {
    LIME(
        id = "lime",
        displayName = "Forest Lime",
        swatch = Color(0xFFA8EA42),
        accentPrimary = Color(0xFFA8EA42),
        accentSecondary = Color(0xFF83B834)
    ),
    DYNAMIC(
        id = "dynamic",
        displayName = "System Dynamic",
        swatch = Color(0xFF6B9AE8),
        accentPrimary = Color(0xFF6B9AE8),
        accentSecondary = Color(0xFF5D6A8A)
    ),
    EMBERMIRE(
        id = "embermire",
        displayName = "Amber",
        swatch = Color(0xFFF5B13D),
        accentPrimary = Color(0xFFF5B13D),
        accentSecondary = Color(0xFFB3822E)
    ),
    VELVET_ROSE(
        id = "velvet_rose",
        displayName = "Rose",
        swatch = Color(0xFFE06B8E),
        accentPrimary = Color(0xFFE06B8E),
        accentSecondary = Color(0xFF9F4B66)
    ),
    GLACIER(
        id = "glacier",
        displayName = "Teal",
        swatch = Color(0xFF28B5A7),
        accentPrimary = Color(0xFF28B5A7),
        accentSecondary = Color(0xFF1F7C73)
    ),
    MISTWAVE(
        id = "mistwave",
        displayName = "Cobalt",
        swatch = Color(0xFF6BA6FF),
        accentPrimary = Color(0xFF6BA6FF),
        accentSecondary = Color(0xFF496A9B)
    ),
    URBAN_ASH(
        id = "urban_ash",
        displayName = "Slate",
        swatch = Color(0xFF8A94A3),
        accentPrimary = Color(0xFF8A94A3),
        accentSecondary = Color(0xFF5E6673)
    );

    companion object {
        fun fromId(id: String?): AuroraPreset {
            return when (id?.lowercase()) {
                "lime", "verdant", "forest" -> LIME
                "dynamic" -> DYNAMIC
                "mistwave", "daybreak" -> MISTWAVE
                "embermire" -> EMBERMIRE
                "velvet_rose", "sakura" -> VELVET_ROSE
                "glacier" -> GLACIER
                "urban_ash", "midnight", "pure_black" -> URBAN_ASH
                else -> LIME
            }
        }
    }
}

private fun buildLightScheme(preset: AuroraPreset): ColorScheme = when (preset) {
    AuroraPreset.EMBERMIRE -> lightColorScheme(
        primary = Color(0xFFB87400),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFE5B8),
        onPrimaryContainer = Color(0xFF331D00),
        secondary = Color(0xFF7B5D32),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFF8E7CB),
        onSecondaryContainer = Color(0xFF2E1F09),
        background = Color(0xFFFAF6EE),
        onBackground = Color(0xFF221D14),
        surface = Color(0xFFFAF6EE),
        onSurface = Color(0xFF221D14),
        onSurfaceVariant = Color(0xFF564D3E),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF5EFE4),
        surfaceContainer = Color(0xFFEEE6D8),
        surfaceContainerHigh = Color(0xFFE7DEC9),
        surfaceContainerHighest = Color(0xFFDFD5BE),
        outline = Color(0xFF847864),
        outlineVariant = Color(0xFFD5C9B4)
    )
    AuroraPreset.VELVET_ROSE -> lightColorScheme(
        primary = Color(0xFF9C3D5D),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFD8E4),
        onPrimaryContainer = Color(0xFF3B071C),
        secondary = Color(0xFF765560),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFF7DAE3),
        onSecondaryContainer = Color(0xFF2C151D),
        background = Color(0xFFFDF3F6),
        onBackground = Color(0xFF22191C),
        surface = Color(0xFFFDF3F6),
        onSurface = Color(0xFF22191C),
        onSurfaceVariant = Color(0xFF534248),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF8ECF0),
        surfaceContainer = Color(0xFFF2E5EA),
        surfaceContainerHigh = Color(0xFFEBDEE3),
        surfaceContainerHighest = Color(0xFFE4D6DC),
        outline = Color(0xFF857278),
        outlineVariant = Color(0xFFD5C2C8)
    )
    AuroraPreset.GLACIER -> lightColorScheme(
        primary = Color(0xFF0E766E),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFB3F0E9),
        onPrimaryContainer = Color(0xFF00211D),
        secondary = Color(0xFF456662),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFCDE9E5),
        onSecondaryContainer = Color(0xFF04201D),
        background = Color(0xFFF1F8F7),
        onBackground = Color(0xFF161E1D),
        surface = Color(0xFFF1F8F7),
        onSurface = Color(0xFF161E1D),
        onSurfaceVariant = Color(0xFF3E4B49),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFEBF3F2),
        surfaceContainer = Color(0xFFE4EDEC),
        surfaceContainerHigh = Color(0xFFDDE7E5),
        surfaceContainerHighest = Color(0xFFD6E0DE),
        outline = Color(0xFF6E7B79),
        outlineVariant = Color(0xFFBDC9C7)
    )
    AuroraPreset.MISTWAVE -> lightColorScheme(
        primary = Color(0xFF2D5D9F),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD5E3FF),
        onPrimaryContainer = Color(0xFF001C3A),
        secondary = Color(0xFF545F70),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFD8E3F6),
        onSecondaryContainer = Color(0xFF111C2B),
        background = Color(0xFFF3F6FA),
        onBackground = Color(0xFF191C20),
        surface = Color(0xFFF3F6FA),
        onSurface = Color(0xFF191C20),
        onSurfaceVariant = Color(0xFF43474E),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFEDF1F7),
        surfaceContainer = Color(0xFFE7ECF3),
        surfaceContainerHigh = Color(0xFFE1E6EE),
        surfaceContainerHighest = Color(0xFFDBE0E8),
        outline = Color(0xFF74777F),
        outlineVariant = Color(0xFFC3C7CF)
    )
    AuroraPreset.URBAN_ASH -> lightColorScheme(
        primary = Color(0xFF4B5663),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFDCE3ED),
        onPrimaryContainer = Color(0xFF101B26),
        secondary = Color(0xFF585E66),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFDFE3E8),
        onSecondaryContainer = Color(0xFF181C22),
        background = Color(0xFFF5F6F8),
        onBackground = Color(0xFF1A1C1F),
        surface = Color(0xFFF5F6F8),
        onSurface = Color(0xFF1A1C1F),
        onSurfaceVariant = Color(0xFF44474D),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFEFF1F4),
        surfaceContainer = Color(0xFFE9ECEF),
        surfaceContainerHigh = Color(0xFFE3E6EA),
        surfaceContainerHighest = Color(0xFFDDE0E4),
        outline = Color(0xFF74777D),
        outlineVariant = Color(0xFFC4C7CE)
    )
    else -> lightColorScheme( // LIME (default sage-cream daylight palette!)
        primary = Color(0xFF76C21A),
        onPrimary = Color(0xFF122104),
        primaryContainer = Color(0xFFD7F5A6),
        onPrimaryContainer = Color(0xFF182906),
        secondary = Color(0xFF4F6637),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFDCECC4),
        onSecondaryContainer = Color(0xFF1A280C),
        background = Color(0xFFF1F6EA),
        onBackground = Color(0xFF1A2214),
        surface = Color(0xFFF1F6EA),
        onSurface = Color(0xFF1A2214),
        onSurfaceVariant = Color(0xFF4B5741),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFEEF4E6),
        surfaceContainer = Color(0xFFE6EEDD),
        surfaceContainerHigh = Color(0xFFDEE7D3),
        surfaceContainerHighest = Color(0xFFD6E0C9),
        outline = Color(0xFF727E66),
        outlineVariant = Color(0xFFC2CEB5)
    )
}

private fun buildDarkScheme(preset: AuroraPreset): ColorScheme = when (preset) {
    AuroraPreset.EMBERMIRE -> darkColorScheme(
        primary = Color(0xFFF5B848),
        onPrimary = Color(0xFF2B1800),
        primaryContainer = Color(0xFF5A3908),
        onPrimaryContainer = Color(0xFFFFE5B8),
        secondary = Color(0xFFE2C38F),
        onSecondary = Color(0xFF3E2C0B),
        secondaryContainer = Color(0xFF4B3818),
        onSecondaryContainer = Color(0xFFFFE5B8),
        background = Color(0xFF16130E),
        onBackground = Color(0xFFEDE6DA),
        surface = Color(0xFF16130E),
        onSurface = Color(0xFFEDE6DA),
        onSurfaceVariant = Color(0xFFC6BBA8),
        surfaceContainerLowest = Color(0xFF110E0A),
        surfaceContainerLow = Color(0xFF1A1610),
        surfaceContainer = Color(0xFF211C15),
        surfaceContainerHigh = Color(0xFF2D261D),
        surfaceContainerHighest = Color(0xFF383026),
        outline = Color(0xFF8C816E),
        outlineVariant = Color(0xFF433A2C)
    )
    AuroraPreset.VELVET_ROSE -> darkColorScheme(
        primary = Color(0xFFFF96B6),
        onPrimary = Color(0xFF450F24),
        primaryContainer = Color(0xFF6B2842),
        onPrimaryContainer = Color(0xFFFFD8E4),
        secondary = Color(0xFFE4BAC7),
        onSecondary = Color(0xFF422731),
        secondaryContainer = Color(0xFF52333F),
        onSecondaryContainer = Color(0xFFFFD8E4),
        background = Color(0xFF171113),
        onBackground = Color(0xFFECDFE2),
        surface = Color(0xFF171113),
        onSurface = Color(0xFFECDFE2),
        onSurfaceVariant = Color(0xFFC8B6BC),
        surfaceContainerLowest = Color(0xFF120C0E),
        surfaceContainerLow = Color(0xFF1E1719),
        surfaceContainer = Color(0xFF231B1E),
        surfaceContainerHigh = Color(0xFF2F2529),
        surfaceContainerHighest = Color(0xFF3B3034),
        outline = Color(0xFF8F7D83),
        outlineVariant = Color(0xFF483A3F)
    )
    AuroraPreset.GLACIER -> darkColorScheme(
        primary = Color(0xFF5EEAD4),
        onPrimary = Color(0xFF00322C),
        primaryContainer = Color(0xFF145049),
        onPrimaryContainer = Color(0xFFB3F0E9),
        secondary = Color(0xFFAAD2CD),
        onSecondary = Color(0xFF173532),
        secondaryContainer = Color(0xFF254541),
        onSecondaryContainer = Color(0xFFCDE9E5),
        background = Color(0xFF0E1413),
        onBackground = Color(0xFFDDE5E4),
        surface = Color(0xFF0E1413),
        onSurface = Color(0xFFDDE5E4),
        onSurfaceVariant = Color(0xFFB0C0BD),
        surfaceContainerLowest = Color(0xFF0A0F0E),
        surfaceContainerLow = Color(0xFF141B1A),
        surfaceContainer = Color(0xFF192120),
        surfaceContainerHigh = Color(0xFF232C2B),
        surfaceContainerHighest = Color(0xFF2D3736),
        outline = Color(0xFF7B8B89),
        outlineVariant = Color(0xFF364240)
    )
    AuroraPreset.MISTWAVE -> darkColorScheme(
        primary = Color(0xFFA7C8FF),
        onPrimary = Color(0xFF05315F),
        primaryContainer = Color(0xFF244A75),
        onPrimaryContainer = Color(0xFFD5E3FF),
        secondary = Color(0xFFBCC7DC),
        onSecondary = Color(0xFF263141),
        secondaryContainer = Color(0xFF36455A),
        onSecondaryContainer = Color(0xFFD8E3F6),
        background = Color(0xFF111318),
        onBackground = Color(0xFFE2E2E9),
        surface = Color(0xFF111318),
        onSurface = Color(0xFFE2E2E9),
        onSurfaceVariant = Color(0xFFB8C0CE),
        surfaceContainerLowest = Color(0xFF0C0E13),
        surfaceContainerLow = Color(0xFF181B22),
        surfaceContainer = Color(0xFF1D2027),
        surfaceContainerHigh = Color(0xFF272B33),
        surfaceContainerHighest = Color(0xFF32363F),
        outline = Color(0xFF838994),
        outlineVariant = Color(0xFF3B414C)
    )
    AuroraPreset.URBAN_ASH -> darkColorScheme(
        primary = Color(0xFFB6C6DC),
        onPrimary = Color(0xFF22303F),
        primaryContainer = Color(0xFF384656),
        onPrimaryContainer = Color(0xFFDCE3ED),
        secondary = Color(0xFFC3C7CE),
        onSecondary = Color(0xFF2C3137),
        secondaryContainer = Color(0xFF40464E),
        onSecondaryContainer = Color(0xFFDFE3E8),
        background = Color(0xFF121316),
        onBackground = Color(0xFFE2E2E6),
        surface = Color(0xFF121316),
        onSurface = Color(0xFFE2E2E6),
        onSurfaceVariant = Color(0xFFB8BDC5),
        surfaceContainerLowest = Color(0xFF0D0E11),
        surfaceContainerLow = Color(0xFF191B1F),
        surfaceContainer = Color(0xFF1E2025),
        surfaceContainerHigh = Color(0xFF282B31),
        surfaceContainerHighest = Color(0xFF33363D),
        outline = Color(0xFF858991),
        outlineVariant = Color(0xFF3E424A)
    )
    else -> darkColorScheme( // LIME — SIGNATURE AERIX FOREST-LIME M3 EXPRESSIVE PALETTE!
        primary = Color(0xFFA8EA42),
        onPrimary = Color(0xFF142107),
        primaryContainer = Color(0xFF334D14),
        onPrimaryContainer = Color(0xFFD9F7A6),
        secondary = Color(0xFFC1D4A5),
        onSecondary = Color(0xFF263514),
        secondaryContainer = Color(0xFF2B3820),
        onSecondaryContainer = Color(0xFFDFECC8),
        background = Color(0xFF111610),
        onBackground = Color(0xFFECF2E6),
        surface = Color(0xFF151A13),
        onSurface = Color(0xFFECF2E6),
        onSurfaceVariant = Color(0xFFA9B4A1),
        surfaceContainerLowest = Color(0xFF0E120C),
        surfaceContainerLow = Color(0xFF161C14),
        surfaceContainer = Color(0xFF192017),
        surfaceContainerHigh = Color(0xFF232B20),
        surfaceContainerHighest = Color(0xFF2D3729),
        outline = Color(0xFF7D8A75),
        outlineVariant = Color(0xFF343F2F)
    )
}

/**
 * Process-wide observable Material 3 Expressive theme state synchronized with AerixStore.
 */
object AuroraState {
    var preset by mutableStateOf(AuroraPreset.LIME)
    var themeMode by mutableStateOf(ThemeMode.DARK)
    var glassOpacity by mutableFloatStateOf(0.84f)
    var parallaxCarousel by mutableStateOf(true)
    var hasCustomBackground by mutableStateOf(true)
    var bgIsVideo by mutableStateOf(false)
    var showSkinOnHome by mutableStateOf(false)
    var activeNavTab by mutableStateOf("play")
    var screenTitle by mutableStateOf("AERIX")
    var canGoBack by mutableStateOf(false)
    var accountName by mutableStateOf("Player")

    @JvmStatic
    fun syncFromStore(context: Context) {
        val ts = AerixStore.loadTheme(context)
        preset = if (ts.auroraPreset.isNullOrBlank()) {
            AuroraPreset.LIME
        } else {
            AuroraPreset.fromId(ts.auroraPreset)
        }
        themeMode = if (ts.themeMode.isNullOrBlank()) ThemeMode.DARK else ThemeMode.fromId(ts.themeMode)
        glassOpacity = ts.glassOpacity.coerceIn(0.45f, 0.98f)
        parallaxCarousel = ts.parallaxCarousel
        bgIsVideo = ts.bgIsVideo
        showSkinOnHome = ts.showSkinOnHome
        // Built-in default wallpaper is applied in LauncherActivity
        hasCustomBackground = true
    }

    @JvmStatic
    fun persist(context: Context) {
        val ts = AerixStore.loadTheme(context)
        ts.auroraPreset = preset.id
        ts.themeMode = themeMode.id
        ts.glassOpacity = glassOpacity.coerceIn(0.45f, 0.98f)
        ts.parallaxCarousel = parallaxCarousel
        ts.showSkinOnHome = showSkinOnHome
        AerixStore.saveTheme(context, ts)
    }

    @JvmStatic
    fun setTab(tab: String) {
        activeNavTab = tab
    }

    @JvmStatic
    fun updateTopBarMeta(title: String, showBack: Boolean) {
        screenTitle = title
        canGoBack = showBack
    }

    @JvmStatic
    fun setCustomBgActive(active: Boolean) {
        hasCustomBackground = active
    }

    @JvmStatic
    fun updateAccountName(name: String?) {
        accountName = if (!name.isNullOrBlank()) name else "Player"
    }

    /** Adaptive tonal surface color for remaining legacy Java/XML views. */
    @JvmStatic
    fun legacyGlassCardColor(): Int {
        return if (themeMode == ThemeMode.LIGHT) {
            android.graphics.Color.argb(238, 241, 246, 234)
        } else {
            android.graphics.Color.argb(232, 24, 31, 22)
        }
    }

    @JvmStatic
    fun legacyGlassStrokeColor(): Int {
        return if (themeMode == ThemeMode.LIGHT) {
            android.graphics.Color.argb(85, 114, 126, 102)
        } else {
            android.graphics.Color.argb(85, 125, 138, 117)
        }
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

private val AerixM3Typography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.15).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 13.5.sp,
        lineHeight = 18.sp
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
        fontSize = 13.5.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        letterSpacing = 0.2.sp
    )
)

@Composable
fun AuroraMaterialTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val useDark = when (AuroraState.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> systemDark
    }
    val useDynamic = AuroraState.preset == AuroraPreset.DYNAMIC && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val scheme = when {
        useDynamic && useDark -> dynamicDarkColorScheme(context)
        useDynamic && !useDark -> dynamicLightColorScheme(context)
        useDark -> buildDarkScheme(AuroraState.preset)
        else -> buildLightScheme(AuroraState.preset)
    }

    CompositionLocalProvider(LocalIsDarkTheme provides useDark) {
        MaterialTheme(
            colorScheme = scheme,
            typography = AerixM3Typography,
            content = content
        )
    }
}
