package com.practice.quzzy.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun fromName(name: String?): ThemeMode =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: SYSTEM
    }
}

@Immutable
data class QuzzyExtras(
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val heroStart: Color,
    val heroMid: Color,
    val heroEnd: Color,
    val isDark: Boolean
) {
    val heroGradient: Brush
        get() = Brush.linearGradient(listOf(heroStart, heroMid, heroEnd))
}

private val LightQuzzyExtras = QuzzyExtras(
    success = SuccessGreenLight,
    successContainer = SuccessContainerLight,
    warning = WarningAmberLight,
    warningContainer = WarningContainerLight,
    heroStart = Color(0xFF312E81),
    heroMid = Color(0xFF4F46E5),
    heroEnd = Color(0xFF9333EA),
    isDark = false
)

private val DarkQuzzyExtras = QuzzyExtras(
    success = SuccessGreenDark,
    successContainer = SuccessContainerDark,
    warning = WarningAmberDark,
    warningContainer = WarningContainerDark,
    heroStart = Color(0xFF1E1B4B),
    heroMid = Color(0xFF3730A3),
    heroEnd = Color(0xFF6B21A8),
    isDark = true
)

private val LocalQuzzyExtras = staticCompositionLocalOf { LightQuzzyExtras }

val MaterialTheme.quzzyExtras: QuzzyExtras
    @Composable
    @ReadOnlyComposable
    get() = LocalQuzzyExtras.current

private val DarkColorScheme = darkColorScheme(
    primary = Indigo300,
    onPrimary = Color(0xFF0F172A),
    primaryContainer = Color(0xFF282E6B),
    onPrimaryContainer = Indigo100,
    secondary = Violet400,
    onSecondary = Violet900,
    secondaryContainer = Color(0xFF3B1F78),
    onSecondaryContainer = Violet200,
    tertiary = SparkGold,
    onTertiary = SparkAmberDark,
    tertiaryContainer = Color(0xFF5A3706),
    onTertiaryContainer = SparkAmberLight,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF070B16),
    surfaceContainerLow = Color(0xFF0F1629),
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = Color(0xFF1C2742),
    surfaceContainerHighest = Color(0xFF243252),
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = ErrorDark,
    onError = Color(0xFF450A0A),
    errorContainer = ErrorContainerDark,
    onErrorContainer = Color(0xFFFECACA)
)

private val LightColorScheme = lightColorScheme(
    primary = Indigo500,
    onPrimary = Color.White,
    primaryContainer = Indigo100,
    onPrimaryContainer = Color(0xFF1E1B4B),
    secondary = Violet600,
    onSecondary = Color.White,
    secondaryContainer = Violet200,
    onSecondaryContainer = Violet900,
    tertiary = SparkAmber,
    onTertiary = Color.White,
    tertiaryContainer = SparkAmberLight,
    onTertiaryContainer = SparkAmberDark,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF4F6FC),
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = Color(0xFFE9ECF8),
    surfaceContainerHighest = Color(0xFFE1E6F5),
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = ErrorLight,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF7F1D1D)
)

@Composable
fun QuzzyTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
    val extras = if (isDark) DarkQuzzyExtras else LightQuzzyExtras

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark
        }
    }

    CompositionLocalProvider(LocalQuzzyExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
