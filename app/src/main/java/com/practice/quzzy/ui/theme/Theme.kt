package com.practice.quzzy.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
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
    val ringStart: Color,
    val ringEnd: Color,
    val cardBorder: Color,
    val isDark: Boolean
) {
    val heroGradient: Brush
        get() = Brush.linearGradient(listOf(heroStart, heroMid, heroEnd))
}

private val DefaultExtras = QuzzyExtras(
    success = SuccessGreenLight,
    successContainer = SuccessContainerLight,
    warning = WarningAmberLight,
    warningContainer = WarningContainerLight,
    heroStart = Color(0xFF141B29),
    heroMid = Color(0xFF1E2B42),
    heroEnd = Color(0xFF2B4C7E),
    ringStart = Color(0xFF93C5FD),
    ringEnd = Color(0xFFE2E8F0),
    cardBorder = LightOutlineVariant,
    isDark = false
)

private val LocalQuzzyExtras = staticCompositionLocalOf { DefaultExtras }

val MaterialTheme.quzzyExtras: QuzzyExtras
    @Composable
    @ReadOnlyComposable
    get() = LocalQuzzyExtras.current

val QuzzyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

private val DarkColorScheme = darkColorScheme(
    primary = BrandPrimaryDark,
    onPrimary = Color(0xFF0B0E14),
    primaryContainer = BrandPrimaryContainerDark,
    onPrimaryContainer = lerp(BrandPrimaryDark, Color.White, 0.72f),
    secondary = BrandSecondaryDark,
    onSecondary = Color(0xFF0B0E14),
    secondaryContainer = BrandSecondaryContainerDark,
    onSecondaryContainer = lerp(BrandSecondaryDark, Color.White, 0.7f),
    tertiary = lerp(BrandPrimaryDark, Color(0xFFE2E8F0), 0.35f),
    onTertiary = Color(0xFF0B0E14),
    tertiaryContainer = DarkSurfaceVariant,
    onTertiaryContainer = DarkOnSurface,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF080A0F),
    surfaceContainerLow = Color(0xFF10151F),
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = Color(0xFF1C2331),
    surfaceContainerHighest = Color(0xFF242C3D),
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = ErrorDark,
    onError = Color(0xFF3B0E10),
    errorContainer = ErrorContainerDark,
    onErrorContainer = Color(0xFFFECACA)
)

private val LightColorScheme = lightColorScheme(
    primary = BrandPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = BrandPrimaryContainerLight,
    onPrimaryContainer = lerp(BrandPrimaryLight, Color.Black, 0.45f),
    secondary = BrandSecondaryLight,
    onSecondary = Color.White,
    secondaryContainer = BrandSecondaryContainerLight,
    onSecondaryContainer = lerp(BrandSecondaryLight, Color.Black, 0.45f),
    tertiary = lerp(BrandPrimaryLight, Color(0xFF334155), 0.35f),
    onTertiary = Color.White,
    tertiaryContainer = LightSurfaceVariant,
    onTertiaryContainer = LightOnSurface,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color.White,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = ErrorLight,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF7F1D1D)
)

private fun buildExtras(colorScheme: ColorScheme, isDark: Boolean): QuzzyExtras {
    val heroBase = if (isDark) Color(0xFF111622) else Color(0xFF161D2B)
    val heroMid = lerp(heroBase, colorScheme.primary, if (isDark) 0.22f else 0.38f)
    val heroEnd = lerp(heroBase, colorScheme.primary, if (isDark) 0.42f else 0.72f)
    val ringStart = if (isDark) colorScheme.primary else lerp(colorScheme.primary, Color.White, 0.55f)
    val ringEnd = lerp(ringStart, Color.White, 0.42f)

    return QuzzyExtras(
        success = if (isDark) SuccessGreenDark else SuccessGreenLight,
        successContainer = if (isDark) SuccessContainerDark else SuccessContainerLight,
        warning = if (isDark) WarningAmberDark else WarningAmberLight,
        warningContainer = if (isDark) WarningContainerDark else WarningContainerLight,
        heroStart = heroBase,
        heroMid = heroMid,
        heroEnd = heroEnd,
        ringStart = ringStart,
        ringEnd = ringEnd,
        cardBorder = colorScheme.outlineVariant,
        isDark = isDark
    )
}

@Composable
fun QuzzyTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColorEnabled: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val context = LocalContext.current
    val useDynamic = dynamicColorEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colorScheme = when {
        useDynamic && isDark -> dynamicDarkColorScheme(context)
        useDynamic && !isDark -> dynamicLightColorScheme(context)
        isDark -> DarkColorScheme
        else -> LightColorScheme
    }
    val extras = buildExtras(colorScheme, isDark)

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
            shapes = QuzzyShapes,
            content = content
        )
    }
}
