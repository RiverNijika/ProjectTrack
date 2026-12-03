package com.projecttrack.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.projecttrack.app.data.preferences.AppTheme

private val GreenLight = lightColorScheme(
    primary = Color(0xFF1F6F5C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFA7F2D9),
    onPrimaryContainer = Color(0xFF002117),
    secondary = Color(0xFF4B635B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCDE8DE),
    onSecondaryContainer = Color(0xFF072018),
    tertiary = Color(0xFF436179),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFC8E6FF),
    onTertiaryContainer = Color(0xFF001E30),
    background = Color(0xFFF6FBF8),
    onBackground = Color(0xFF171D1A),
    surface = Color(0xFFF6FBF8),
    onSurface = Color(0xFF171D1A),
    surfaceVariant = Color(0xFFDBE5E0),
    onSurfaceVariant = Color(0xFF3F4945),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
)

private val GreenDark = darkColorScheme(
    primary = Color(0xFF8AD5BC),
    onPrimary = Color(0xFF00382B),
    primaryContainer = Color(0xFF005140),
    onPrimaryContainer = Color(0xFFA7F2D9),
    secondary = Color(0xFFB1CCC2),
    onSecondary = Color(0xFF1D352E),
    secondaryContainer = Color(0xFF344C44),
    onSecondaryContainer = Color(0xFFCDE8DE),
    tertiary = Color(0xFFABCAE4),
    onTertiary = Color(0xFF113349),
    tertiaryContainer = Color(0xFF2A4A61),
    onTertiaryContainer = Color(0xFFC8E6FF),
    background = Color(0xFF0F1513),
    onBackground = Color(0xFFDEE4E0),
    surface = Color(0xFF0F1513),
    onSurface = Color(0xFFDEE4E0),
    surfaceVariant = Color(0xFF3F4945),
    onSurfaceVariant = Color(0xFFBFC9C4),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

private val BlueLight = lightColorScheme(
    primary = Color(0xFF155E9B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD3E4FF),
    onPrimaryContainer = Color(0xFF001D34),
    secondary = Color(0xFF526070),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD6E4F7),
    onSecondaryContainer = Color(0xFF0F1D2A),
    tertiary = Color(0xFF00696E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF9DF0F5),
    onTertiaryContainer = Color(0xFF002021),
    background = Color(0xFFF8FAFF),
    onBackground = Color(0xFF191C20),
    surface = Color(0xFFF8FAFF),
    onSurface = Color(0xFF191C20),
    surfaceVariant = Color(0xFFDFE2EB),
    onSurfaceVariant = Color(0xFF43474E),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
)

private val BlueDark = darkColorScheme(
    primary = Color(0xFFA3C9FF),
    onPrimary = Color(0xFF00325A),
    primaryContainer = Color(0xFF00497D),
    onPrimaryContainer = Color(0xFFD3E4FF),
    secondary = Color(0xFFBAC8DA),
    onSecondary = Color(0xFF243241),
    secondaryContainer = Color(0xFF3A4858),
    onSecondaryContainer = Color(0xFFD6E4F7),
    tertiary = Color(0xFF81D4D9),
    onTertiary = Color(0xFF003739),
    tertiaryContainer = Color(0xFF004F53),
    onTertiaryContainer = Color(0xFF9DF0F5),
    background = Color(0xFF111418),
    onBackground = Color(0xFFE2E2E6),
    surface = Color(0xFF111418),
    onSurface = Color(0xFFE2E2E6),
    surfaceVariant = Color(0xFF43474E),
    onSurfaceVariant = Color(0xFFC3C6CF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

private val MonoLight = lightColorScheme(
    primary = Color(0xFF1B1B1D),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE3E2E6),
    onPrimaryContainer = Color(0xFF1B1B1D),
    secondary = Color(0xFF5D5D62),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE4E2E7),
    onSecondaryContainer = Color(0xFF1B1B1D),
    tertiary = Color(0xFF44474D),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE0E2E8),
    onTertiaryContainer = Color(0xFF191C20),
    background = Color(0xFFFBF8FF),
    onBackground = Color(0xFF1B1B1D),
    surface = Color(0xFFFBF8FF),
    onSurface = Color(0xFF1B1B1D),
    surfaceVariant = Color(0xFFE3E2E6),
    onSurfaceVariant = Color(0xFF46464B),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
)

private val MonoDark = darkColorScheme(
    primary = Color(0xFFC7C6CA),
    onPrimary = Color(0xFF303033),
    primaryContainer = Color(0xFF46464A),
    onPrimaryContainer = Color(0xFFE3E2E6),
    secondary = Color(0xFFC7C6CA),
    onSecondary = Color(0xFF303033),
    secondaryContainer = Color(0xFF46464A),
    onSecondaryContainer = Color(0xFFE4E2E7),
    tertiary = Color(0xFFC4C6CD),
    onTertiary = Color(0xFF2E3135),
    tertiaryContainer = Color(0xFF44474D),
    onTertiaryContainer = Color(0xFFE0E2E8),
    background = Color(0xFF131316),
    onBackground = Color(0xFFE5E1E6),
    surface = Color(0xFF131316),
    onSurface = Color(0xFFE5E1E6),
    surfaceVariant = Color(0xFF46464B),
    onSurfaceVariant = Color(0xFFC7C6CA),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

/** 应用级主题；不读取 Android 动态取色，主题选择不会被壁纸颜色覆盖。 */
@Composable
fun ProjectTrackTheme(
    theme: AppTheme = AppTheme.DEFAULT,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = when (theme) {
        AppTheme.MONOCHROME -> if (darkTheme) MonoDark else MonoLight
        AppTheme.BLUE_WHITE -> if (darkTheme) BlueDark else BlueLight
        AppTheme.GREEN_WHITE -> if (darkTheme) GreenDark else GreenLight
    }
    MaterialTheme(colorScheme = colors, content = content)
}
