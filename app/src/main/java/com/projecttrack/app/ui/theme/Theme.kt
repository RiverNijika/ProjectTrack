package com.projecttrack.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.projecttrack.app.data.preferences.AppTheme

/**
 * 原型中的细粒度颜色令牌。Material 的 ColorScheme 覆盖通用语义，
 * 这里补充纸张、分隔线、弱化文字等需要跨页面一致的颜色。
 */
@Immutable
data class TrackPalette(
    val paper: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val surfaceSunken: Color,
    val ink: Color,
    val inkSecondary: Color,
    val muted: Color,
    val faint: Color,
    val line: Color,
    val lineStrong: Color,
    val accent: Color,
    val accentDeep: Color,
    val accentSoft: Color,
    val accentLine: Color,
    val onAccent: Color,
    val danger: Color,
    val isDark: Boolean,
) {
    /** 与项目识别色叠加后的浅底色，用于图标块。 */
    fun projectIconSurface(color: Color): Color =
        color.copy(alpha = if (isDark) 0.24f else 0.12f)
}

private val GreenLightPalette = TrackPalette(
    paper = Color(0xFFF3F0E7),
    surface = Color(0xFFFFFDF7),
    surfaceAlt = Color(0xFFF7F3E9),
    surfaceSunken = Color(0xFFE8E3D6),
    ink = Color(0xFF1B231F),
    inkSecondary = Color(0xFF45514A),
    muted = Color(0xFF66716A),
    faint = Color(0xFF7D867F),
    line = Color(0xFFE3DDCF),
    lineStrong = Color(0xFFD3CBBA),
    accent = Color(0xFF1E5A47),
    accentDeep = Color(0xFF123C30),
    accentSoft = Color(0xFFE5EEE7),
    accentLine = Color(0xFFBCD1C3),
    onAccent = Color(0xFFFBF8EF),
    danger = Color(0xFFA6483D),
    isDark = false,
)

private val BlueLightPalette = TrackPalette(
    paper = Color(0xFFF1F3F8),
    surface = Color(0xFFFFFFFF),
    surfaceAlt = Color(0xFFF5F7FB),
    surfaceSunken = Color(0xFFE6EAF2),
    ink = Color(0xFF151B27),
    inkSecondary = Color(0xFF3F4A5D),
    muted = Color(0xFF667085),
    faint = Color(0xFF7A8497),
    line = Color(0xFFE0E5EE),
    lineStrong = Color(0xFFCDD5E2),
    accent = Color(0xFF2A4BC4),
    accentDeep = Color(0xFF193184),
    accentSoft = Color(0xFFE8ECFB),
    accentLine = Color(0xFFC2CDF2),
    onAccent = Color(0xFFFBFBFF),
    danger = Color(0xFFA84545),
    isDark = false,
)

private val MonoLightPalette = TrackPalette(
    paper = Color(0xFFF3F1EC),
    surface = Color(0xFFFFFFFF),
    surfaceAlt = Color(0xFFF7F5F1),
    surfaceSunken = Color(0xFFE5E1D8),
    ink = Color(0xFF1A1A19),
    inkSecondary = Color(0xFF484742),
    muted = Color(0xFF696862),
    faint = Color(0xFF7D7C76),
    line = Color(0xFFE2DED5),
    lineStrong = Color(0xFFCEC9BD),
    accent = Color(0xFF1F1F1E),
    accentDeep = Color(0xFF0C0C0C),
    accentSoft = Color(0xFFEAE7E0),
    accentLine = Color(0xFFCFC9BD),
    onAccent = Color(0xFFFAF8F2),
    danger = Color(0xFFA0453C),
    isDark = false,
)

private val GreenDarkPalette = TrackPalette(
    paper = Color(0xFF101612),
    surface = Color(0xFF19211C),
    surfaceAlt = Color(0xFF1F2922),
    surfaceSunken = Color(0xFF2A342D),
    ink = Color(0xFFE5ECE6),
    inkSecondary = Color(0xFFC2CEC5),
    muted = Color(0xFF9BA79E),
    faint = Color(0xFF89968C),
    line = Color(0xFF303B34),
    lineStrong = Color(0xFF425046),
    accent = Color(0xFF9AD8BF),
    accentDeep = Color(0xFFB9E8D2),
    accentSoft = Color(0xFF20382D),
    accentLine = Color(0xFF3C5D4B),
    onAccent = Color(0xFF082019),
    danger = Color(0xFFFFB4AB),
    isDark = true,
)

private val BlueDarkPalette = TrackPalette(
    paper = Color(0xFF0F1219),
    surface = Color(0xFF171B23),
    surfaceAlt = Color(0xFF1D222C),
    surfaceSunken = Color(0xFF272D38),
    ink = Color(0xFFE4E8F2),
    inkSecondary = Color(0xFFC0C8D8),
    muted = Color(0xFF98A2B5),
    faint = Color(0xFF8A94A8),
    line = Color(0xFF2C3340),
    lineStrong = Color(0xFF3F4858),
    accent = Color(0xFFAFC2FF),
    accentDeep = Color(0xFFD0DAFF),
    accentSoft = Color(0xFF222D4B),
    accentLine = Color(0xFF3E4E7F),
    onAccent = Color(0xFF0A163A),
    danger = Color(0xFFFFB4AB),
    isDark = true,
)

private val MonoDarkPalette = TrackPalette(
    paper = Color(0xFF131312),
    surface = Color(0xFF1C1C1A),
    surfaceAlt = Color(0xFF23231F),
    surfaceSunken = Color(0xFF2D2D28),
    ink = Color(0xFFEDEBE4),
    inkSecondary = Color(0xFFCBC8BF),
    muted = Color(0xFFA3A097),
    faint = Color(0xFF918E85),
    line = Color(0xFF34332D),
    lineStrong = Color(0xFF49473F),
    accent = Color(0xFFD8D4C9),
    accentDeep = Color(0xFFF1EEE4),
    accentSoft = Color(0xFF2E2D28),
    accentLine = Color(0xFF505047),
    onAccent = Color(0xFF1A1A18),
    danger = Color(0xFFFFB4AB),
    isDark = true,
)

val LocalTrackPalette = staticCompositionLocalOf { GreenLightPalette }

/** 主题选择页需要同时展示三个主题的预览，不依赖当前主题。 */
fun appThemePalette(theme: AppTheme, darkTheme: Boolean = false): TrackPalette = when (theme) {
    AppTheme.MONOCHROME -> if (darkTheme) MonoDarkPalette else MonoLightPalette
    AppTheme.BLUE_WHITE -> if (darkTheme) BlueDarkPalette else BlueLightPalette
    AppTheme.GREEN_WHITE -> if (darkTheme) GreenDarkPalette else GreenLightPalette
}

private fun TrackPalette.toColorScheme(dark: Boolean) = if (dark) {
    darkColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = accentSoft,
        onPrimaryContainer = accentDeep,
        secondary = inkSecondary,
        onSecondary = paper,
        secondaryContainer = surfaceSunken,
        onSecondaryContainer = ink,
        tertiary = accent,
        onTertiary = onAccent,
        tertiaryContainer = accentSoft,
        onTertiaryContainer = accentDeep,
        background = paper,
        onBackground = ink,
        surface = surface,
        onSurface = ink,
        surfaceVariant = surfaceAlt,
        onSurfaceVariant = muted,
        error = danger,
        onError = Color(0xFF3A0906),
        outline = lineStrong,
        outlineVariant = line,
        scrim = Color.Black,
        inverseSurface = ink,
        inverseOnSurface = paper,
        inversePrimary = accentDeep,
    )
} else {
    lightColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = accentSoft,
        onPrimaryContainer = accentDeep,
        secondary = inkSecondary,
        onSecondary = surface,
        secondaryContainer = surfaceSunken,
        onSecondaryContainer = ink,
        tertiary = accent,
        onTertiary = onAccent,
        tertiaryContainer = accentSoft,
        onTertiaryContainer = accentDeep,
        background = paper,
        onBackground = ink,
        surface = surface,
        onSurface = ink,
        surfaceVariant = surfaceAlt,
        onSurfaceVariant = muted,
        error = danger,
        onError = Color.White,
        outline = lineStrong,
        outlineVariant = line,
        scrim = Color.Black,
        inverseSurface = ink,
        inverseOnSurface = paper,
        inversePrimary = accentDeep,
    )
}

private val AppTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.6).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 27.sp,
        lineHeight = 33.sp,
        letterSpacing = (-0.4).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 23.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 23.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 19.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 10.5.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.3.sp,
    ),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(22.dp),
)

/** 应用级主题；不读取 Android 动态取色，主题选择不会被壁纸颜色覆盖。 */
@Composable
fun ProjectTrackTheme(
    theme: AppTheme = AppTheme.DEFAULT,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = when (theme) {
        AppTheme.MONOCHROME -> if (darkTheme) MonoDarkPalette else MonoLightPalette
        AppTheme.BLUE_WHITE -> if (darkTheme) BlueDarkPalette else BlueLightPalette
        AppTheme.GREEN_WHITE -> if (darkTheme) GreenDarkPalette else GreenLightPalette
    }
    androidx.compose.runtime.CompositionLocalProvider(
        LocalTrackPalette provides palette,
    ) {
        MaterialTheme(
            colorScheme = palette.toColorScheme(darkTheme),
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}

@Composable
fun trackPalette(): TrackPalette = LocalTrackPalette.current
