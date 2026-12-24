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

val LocalIsDarkTheme = compositionLocalOf { false }

/**
 * Appearance mode following genuine Material Design 3 conventions.
 */
enum class ThemeMode(val id: String, val displayName: String) {
    SYSTEM("system", "Follow System"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromId(id: String?): ThemeMode {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: SYSTEM
        }
    }
}

/**
 * Material Design 3 color palettes for Aerix Plus (Zalith Launcher 2 inspired tonal aesthetics).
 * Legacy enum ids (daybreak, midnight, sakura, forest, pure_black) map gracefully.
 */
enum class AuroraPreset(
    val id: String,
    val displayName: String,
    val swatch: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val isDarkBase: Boolean = false
) {
    DYNAMIC(
        id = "dynamic",
        displayName = "Dynamic (Android 12+)",
        swatch = Color(0xFF4A6591),
        accentPrimary = Color(0xFF4A6591),
        accentSecondary = Color(0xFF5D6A8A)
    ),
    MISTWAVE(
        id = "mistwave",
        displayName = "Mistwave",
        swatch = Color(0xFF3E638E),
        accentPrimary = Color(0xFF3E638E),
        accentSecondary = Color(0xFF535F70)
    ),
    EMBERMIRE(
        id = "embermire",
        displayName = "Embermire",
        swatch = Color(0xFF8B5035),
        accentPrimary = Color(0xFF8B5035),
        accentSecondary = Color(0xFF77574B)
    ),
    VELVET_ROSE(
        id = "velvet_rose",
        displayName = "Velvet Rose",
        swatch = Color(0xFF8E4963),
        accentPrimary = Color(0xFF8E4963),
        accentSecondary = Color(0xFF74565F)
    ),
    GLACIER(
        id = "glacier",
        displayName = "Glacier",
        swatch = Color(0xFF1E6A75),
        accentPrimary = Color(0xFF1E6A75),
        accentSecondary = Color(0xFF4A6267)
    ),
    VERDANT(
        id = "verdant",
        displayName = "Verdant",
        swatch = Color(0xFF3B6940),
        accentPrimary = Color(0xFF3B6940),
        accentSecondary = Color(0xFF526350)
    ),
    URBAN_ASH(
        id = "urban_ash",
        displayName = "Urban Ash",
        swatch = Color(0xFF545F6C),
        accentPrimary = Color(0xFF545F6C),
        accentSecondary = Color(0xFF5C6066)
    );

    companion object {
        fun fromId(id: String?): AuroraPreset {
            return when (id?.lowercase()) {
                "dynamic" -> DYNAMIC
                "mistwave", "daybreak" -> MISTWAVE
                "embermire" -> EMBERMIRE
                "velvet_rose", "sakura" -> VELVET_ROSE
                "glacier" -> GLACIER
                "verdant", "forest" -> VERDANT
                "urban_ash", "midnight", "pure_black" -> URBAN_ASH
                else -> DYNAMIC
            }
        }
    }
}

private fun buildLightScheme(preset: AuroraPreset): ColorScheme = when (preset) {
    AuroraPreset.EMBERMIRE -> lightColorScheme(
        primary = Color(0xFF8B5035),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFDBCB),
        onPrimaryContainer = Color(0xFF351000),
        secondary = Color(0xFF77574B),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFF6DDD2),
        onSecondaryContainer = Color(0xFF2C160E),
        background = Color(0xFFFCF4F0),
        onBackground = Color(0xFF231A16),
        surface = Color(0xFFFCF4F0),
        onSurface = Color(0xFF231A16),
        onSurfaceVariant = Color(0xFF53433E),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF9EFEA),
        surfaceContainer = Color(0xFFF3E8E3),
        surfaceContainerHigh = Color(0xFFEDE2DC),
        surfaceContainerHighest = Color(0xFFE7DBD5),
        outline = Color(0xFF85736C),
        outlineVariant = Color(0xFFD8C2BA)
    )
    AuroraPreset.VELVET_ROSE -> lightColorScheme(
        primary = Color(0xFF8E4963),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFD9E3),
        onPrimaryContainer = Color(0xFF3A071E),
        secondary = Color(0xFF74565F),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFF6DAE2),
        onSecondaryContainer = Color(0xFF2B151D),
        background = Color(0xFFFDF3F6),
        onBackground = Color(0xFF22191C),
        surface = Color(0xFFFDF3F6),
        onSurface = Color(0xFF22191C),
        onSurfaceVariant = Color(0xFF524347),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF9EEF1),
        surfaceContainer = Color(0xFFF3E7EB),
        surfaceContainerHigh = Color(0xFFECE0E4),
        surfaceContainerHighest = Color(0xFFE6DAE0),
        outline = Color(0xFF847277),
        outlineVariant = Color(0xFFD5C2C7)
    )
    AuroraPreset.GLACIER -> lightColorScheme(
        primary = Color(0xFF1E6A75),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFA9EEFA),
        onPrimaryContainer = Color(0xFF002024),
        secondary = Color(0xFF4A6267),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFCDE7ED),
        onSecondaryContainer = Color(0xFF051F23),
        background = Color(0xFFF2F8F9),
        onBackground = Color(0xFF171D1E),
        surface = Color(0xFFF2F8F9),
        onSurface = Color(0xFF171D1E),
        onSurfaceVariant = Color(0xFF3F484A),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFEDF4F5),
        surfaceContainer = Color(0xFFE7EFF0),
        surfaceContainerHigh = Color(0xFFE1E9EA),
        surfaceContainerHighest = Color(0xFFDBE3E4),
        outline = Color(0xFF6F797B),
        outlineVariant = Color(0xFFBFC8CA)
    )
    AuroraPreset.VERDANT -> lightColorScheme(
        primary = Color(0xFF3B6940),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFBCEFBE),
        onPrimaryContainer = Color(0xFF002109),
        secondary = Color(0xFF526350),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFD4E8D0),
        onSecondaryContainer = Color(0xFF101F10),
        background = Color(0xFFF4F8F2),
        onBackground = Color(0xFF181D18),
        surface = Color(0xFFF4F8F2),
        onSurface = Color(0xFF181D18),
        onSurfaceVariant = Color(0xFF424940),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFEEF3EC),
        surfaceContainer = Color(0xFFE8EDE6),
        surfaceContainerHigh = Color(0xFFE2E7E0),
        surfaceContainerHighest = Color(0xFFDCE2DA),
        outline = Color(0xFF727970),
        outlineVariant = Color(0xFFC2C9BE)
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
    else -> lightColorScheme( // MISTWAVE + fallback
        primary = Color(0xFF3E638E),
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
}

private fun buildDarkScheme(preset: AuroraPreset): ColorScheme = when (preset) {
    AuroraPreset.EMBERMIRE -> darkColorScheme(
        primary = Color(0xFFFFB595),
        onPrimary = Color(0xFF54210B),
        primaryContainer = Color(0xFF6F3820),
        onPrimaryContainer = Color(0xFFFFDBCB),
        secondary = Color(0xFFE7BDB0),
        onSecondary = Color(0xFF442A20),
        secondaryContainer = Color(0xFF5D4035),
        onSecondaryContainer = Color(0xFFFFDBCB),
        background = Color(0xFF181210),
        onBackground = Color(0xFFEDE0DB),
        surface = Color(0xFF181210),
        onSurface = Color(0xFFEDE0DB),
        onSurfaceVariant = Color(0xFFD8C2BA),
        surfaceContainerLowest = Color(0xFF130D0B),
        surfaceContainerLow = Color(0xFF201A17),
        surfaceContainer = Color(0xFF241E1B),
        surfaceContainerHigh = Color(0xFF2F2825),
        surfaceContainerHighest = Color(0xFF3A332F),
        outline = Color(0xFFA08D86),
        outlineVariant = Color(0xFF53433E)
    )
    AuroraPreset.VELVET_ROSE -> darkColorScheme(
        primary = Color(0xFFFFB0CB),
        onPrimary = Color(0xFF561D34),
        primaryContainer = Color(0xFF72324B),
        onPrimaryContainer = Color(0xFFFFD9E3),
        secondary = Color(0xFFE2BDC6),
        onSecondary = Color(0xFF422931),
        secondaryContainer = Color(0xFF5A3F47),
        onSecondaryContainer = Color(0xFFFFD9E3),
        background = Color(0xFF171113),
        onBackground = Color(0xFFECDFE2),
        surface = Color(0xFF171113),
        onSurface = Color(0xFFECDFE2),
        onSurfaceVariant = Color(0xFFD5C2C7),
        surfaceContainerLowest = Color(0xFF120C0E),
        surfaceContainerLow = Color(0xFF20191C),
        surfaceContainer = Color(0xFF241D20),
        surfaceContainerHigh = Color(0xFF2F272A),
        surfaceContainerHighest = Color(0xFF3A3235),
        outline = Color(0xFF9E8C91),
        outlineVariant = Color(0xFF524347)
    )
    AuroraPreset.GLACIER -> darkColorScheme(
        primary = Color(0xFF8CD1DE),
        onPrimary = Color(0xFF00363E),
        primaryContainer = Color(0xFF004F58),
        onPrimaryContainer = Color(0xFFA9EEFA),
        secondary = Color(0xFFB1CBD0),
        onSecondary = Color(0xFF1C3438),
        secondaryContainer = Color(0xFF334B4F),
        onSecondaryContainer = Color(0xFFCDE7ED),
        background = Color(0xFF0E1415),
        onBackground = Color(0xFFDEE3E4),
        surface = Color(0xFF0E1415),
        onSurface = Color(0xFFDEE3E4),
        onSurfaceVariant = Color(0xFFBFC8CA),
        surfaceContainerLowest = Color(0xFF090F10),
        surfaceContainerLow = Color(0xFF171D1E),
        surfaceContainer = Color(0xFF1B2122),
        surfaceContainerHigh = Color(0xFF252B2C),
        surfaceContainerHighest = Color(0xFF303637),
        outline = Color(0xFF899294),
        outlineVariant = Color(0xFF3F484A)
    )
    AuroraPreset.VERDANT -> darkColorScheme(
        primary = Color(0xFFA1D3A3),
        onPrimary = Color(0xFF0B3917),
        primaryContainer = Color(0xFF23502B),
        onPrimaryContainer = Color(0xFFBCEFBE),
        secondary = Color(0xFFB9CCB5),
        onSecondary = Color(0xFF253424),
        secondaryContainer = Color(0xFF3A4B39),
        onSecondaryContainer = Color(0xFFD4E8D0),
        background = Color(0xFF101510),
        onBackground = Color(0xFFE0E4DC),
        surface = Color(0xFF101510),
        onSurface = Color(0xFFE0E4DC),
        onSurfaceVariant = Color(0xFFC2C9BE),
        surfaceContainerLowest = Color(0xFF0B100B),
        surfaceContainerLow = Color(0xFF181D18),
        surfaceContainer = Color(0xFF1C211C),
        surfaceContainerHigh = Color(0xFF272C26),
        surfaceContainerHighest = Color(0xFF313731),
        outline = Color(0xFF8C9389),
        outlineVariant = Color(0xFF424940)
    )
    AuroraPreset.URBAN_ASH -> darkColorScheme(
        primary = Color(0xFFB6C6DC),
        onPrimary = Color(0xFF22303F),
        primaryContainer = Color(0xFF384656),
        onPrimaryContainer = Color(0xFFDCE3ED),
        secondary = Color(0xFFC3C7CE),
        onSecondary = Color(0xFF2C3137),
        secondaryContainer = Color(0xFF43484F),
        onSecondaryContainer = Color(0xFFDFE3E8),
        background = Color(0xFF121316),
        onBackground = Color(0xFFE2E2E6),
        surface = Color(0xFF121316),
        onSurface = Color(0xFFE2E2E6),
        onSurfaceVariant = Color(0xFFC4C7CE),
        surfaceContainerLowest = Color(0xFF0D0E11),
        surfaceContainerLow = Color(0xFF1A1C1F),
        surfaceContainer = Color(0xFF1E2024),
        surfaceContainerHigh = Color(0xFF292B2F),
        surfaceContainerHighest = Color(0xFF34363A),
        outline = Color(0xFF8E9197),
        outlineVariant = Color(0xFF44474D)
    )
    else -> darkColorScheme( // MISTWAVE + fallback
        primary = Color(0xFFA7C8FF),
        onPrimary = Color(0xFF05315F),
        primaryContainer = Color(0xFF244A75),
        onPrimaryContainer = Color(0xFFD5E3FF),
        secondary = Color(0xFFBCC7DC),
        onSecondary = Color(0xFF263141),
        secondaryContainer = Color(0xFF3C4758),
        onSecondaryContainer = Color(0xFFD8E3F6),
        background = Color(0xFF111318),
        onBackground = Color(0xFFE2E2E9),
        surface = Color(0xFF111318),
        onSurface = Color(0xFFE2E2E9),
        onSurfaceVariant = Color(0xFFC3C7CF),
        surfaceContainerLowest = Color(0xFF0C0E13),
        surfaceContainerLow = Color(0xFF191C22),
        surfaceContainer = Color(0xFF1D2026),
        surfaceContainerHigh = Color(0xFF282B31),
        surfaceContainerHighest = Color(0xFF33363C),
        outline = Color(0xFF8D9199),
        outlineVariant = Color(0xFF43474E)
    )
}

/**
 * Process-wide observable Material 3 theme state synchronized with AerixStore.
 */
object AuroraState {
    var preset by mutableStateOf(AuroraPreset.DYNAMIC)
    var themeMode by mutableStateOf(ThemeMode.SYSTEM)
    var glassOpacity by mutableFloatStateOf(0.28f)
    var parallaxCarousel by mutableStateOf(true)
    var hasCustomBackground by mutableStateOf(false)
    var bgIsVideo by mutableStateOf(false)
    var showSkinOnHome by mutableStateOf(false)
    var activeNavTab by mutableStateOf("play")
    var screenTitle by mutableStateOf("Aerix Plus")
    var canGoBack by mutableStateOf(false)
    var accountName by mutableStateOf("Player")

    @JvmStatic
    fun syncFromStore(context: Context) {
        val ts = AerixStore.loadTheme(context)
        preset = AuroraPreset.fromId(ts.auroraPreset)
        themeMode = ThemeMode.fromId(ts.themeMode)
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
        ts.themeMode = themeMode.id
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
            android.graphics.Color.argb(235, 237, 241, 247)
        } else {
            android.graphics.Color.argb(225, 29, 32, 38)
        }
    }

    @JvmStatic
    fun legacyGlassStrokeColor(): Int {
        return if (themeMode == ThemeMode.LIGHT) {
            android.graphics.Color.argb(90, 116, 119, 127)
        } else {
            android.graphics.Color.argb(90, 141, 145, 153)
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
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.25).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 27.sp,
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
        fontSize = 11.5.sp,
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
