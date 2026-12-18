package com.deenora.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.deenora.app.data.ThemeMode

private val LightColors = lightColorScheme(
    primary = Palette.Emerald700,
    onPrimary = Palette.Ivory,
    primaryContainer = Palette.Emerald100,
    onPrimaryContainer = Palette.Emerald900,
    secondary = Palette.Gold700,
    onSecondary = Color.White,
    secondaryContainer = Palette.Gold100,
    onSecondaryContainer = Color(0xFF3D2C06),
    tertiary = Palette.Emerald500,
    onTertiary = Color.White,
    tertiaryContainer = Palette.Emerald50,
    onTertiaryContainer = Palette.Emerald900,
    background = Palette.Ivory,
    onBackground = Palette.Charcoal,
    surface = Palette.Ivory,
    onSurface = Palette.Charcoal,
    surfaceVariant = Palette.IvoryDim,
    onSurfaceVariant = Palette.Slate,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFFFCF6),
    surfaceContainer = Palette.IvoryDim,
    surfaceContainerHigh = Color(0xFFEFE7D6),
    surfaceContainerHighest = Palette.Sand,
    outline = Palette.SandDeep,
    outlineVariant = Color(0xFFE6DCC6),
    error = Palette.Error,
    inverseSurface = Palette.Charcoal,
    inverseOnSurface = Palette.Ivory,
    inversePrimary = Palette.Emerald300,
    scrim = Color.Black,
)

private val DarkColors = darkColorScheme(
    primary = Palette.Emerald300,
    onPrimary = Palette.Emerald950,
    primaryContainer = Palette.Emerald800,
    onPrimaryContainer = Palette.Emerald100,
    secondary = Palette.Gold300,
    onSecondary = Color(0xFF3A2A05),
    secondaryContainer = Color(0xFF4A3913),
    onSecondaryContainer = Palette.Gold100,
    tertiary = Palette.Emerald200,
    onTertiary = Palette.Emerald950,
    tertiaryContainer = Palette.NightSurface3,
    onTertiaryContainer = Palette.Emerald100,
    background = Palette.Night,
    onBackground = Color(0xFFE6E1D6),
    surface = Palette.Night,
    onSurface = Color(0xFFE6E1D6),
    surfaceVariant = Palette.NightSurface2,
    onSurfaceVariant = Color(0xFFB3B9B4),
    surfaceContainerLowest = Color(0xFF080D0C),
    surfaceContainerLow = Palette.NightSurface,
    surfaceContainer = Palette.NightSurface2,
    surfaceContainerHigh = Palette.NightSurface3,
    surfaceContainerHighest = Color(0xFF263530),
    outline = Palette.NightLine,
    outlineVariant = Color(0xFF223029),
    error = Palette.ErrorDark,
    inverseSurface = Palette.Ivory,
    inverseOnSurface = Palette.Charcoal,
    inversePrimary = Palette.Emerald700,
    scrim = Color.Black,
)

/** Extra brand tokens Material doesn't model. */
@Immutable
data class DeenoraExtras(
    val isDark: Boolean,
    val gold: Color,
    val goldSoft: Color,
    val heroBrush: Brush,
    val heroContent: Color,
    val heroMuted: Color,
    val pattern: Color,
    val cardStroke: Color,
    val success: Color,
)

val LocalExtras = staticCompositionLocalOf {
    DeenoraExtras(
        isDark = false, gold = Palette.Gold500, goldSoft = Palette.Gold100,
        heroBrush = Brush.linearGradient(listOf(Palette.Emerald900, Palette.Emerald700)),
        heroContent = Palette.Ivory, heroMuted = Palette.Emerald200, pattern = Palette.Gold400,
        cardStroke = Palette.Sand, success = Palette.Emerald600,
    )
}

val LocalIsUrdu = staticCompositionLocalOf { false }

private val DeenoraShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp),
)

@Composable
fun DeenoraTheme(mode: ThemeMode = ThemeMode.SYSTEM, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val urdu = LocalConfiguration.current.locales[0]?.language == "ur"
    val colors: ColorScheme = if (dark) DarkColors else LightColors
    val extras = if (dark) {
        DeenoraExtras(
            isDark = true, gold = Palette.Gold300, goldSoft = Color(0xFF2E2614),
            heroBrush = Brush.linearGradient(listOf(Color(0xFF0B2A21), Color(0xFF103B2E), Color(0xFF0B2A21))),
            heroContent = Color(0xFFF1EBDD), heroMuted = Palette.Emerald200, pattern = Palette.Gold300,
            cardStroke = Palette.NightLine, success = Palette.Emerald300,
        )
    } else {
        DeenoraExtras(
            isDark = false, gold = Palette.Gold500, goldSoft = Palette.Gold100,
            heroBrush = Brush.linearGradient(listOf(Palette.Emerald900, Palette.Emerald700, Palette.Emerald800)),
            heroContent = Palette.Ivory, heroMuted = Palette.Emerald200, pattern = Palette.Gold400,
            cardStroke = Color(0xFFEADFC8), success = Palette.Emerald600,
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }

    CompositionLocalProvider(LocalExtras provides extras, LocalIsUrdu provides urdu) {
        MaterialTheme(
            colorScheme = colors,
            typography = deenoraTypography(urdu),
            shapes = DeenoraShapes,
            content = content,
        )
    }
}

object Deenora {
    val extras: DeenoraExtras
        @Composable get() = LocalExtras.current
}
