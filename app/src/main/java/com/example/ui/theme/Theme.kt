package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.preferences.AppThemeMode

@Immutable
data class AmExtendedColors(
    val background: Color = AmBackground,
    val card: Color = AmCard,
    val secondarySurface: Color = AmSecondary,
    val primaryAccent: Color = AmPrimaryAccent,
    val primaryAccentLight: Color = AmPrimaryAccentLight,
    val primaryText: Color = AmPrimaryText,
    val secondaryText: Color = AmSecondaryText,
    val mutedText: Color = AmMutedText,
    val border: Color = AmBorder,
    val logoSurface: Color = AmLogoSurface,
    val iconContainer: Color = AmIconContainer,
    val iconContainerBorder: Color = AmIconContainerBorder,
    val isDark: Boolean = true
)

val LocalAmColors = staticCompositionLocalOf { AmExtendedColors() }

private val DarkPremiumColors = AmExtendedColors()

private val DeepObsidianColors = AmExtendedColors(
    background = AmObsidianBackground,
    card = AmObsidianCard,
    secondarySurface = Color(0xFF181820),
    border = Color(0xFF24242D),
    logoSurface = Color(0xFF100E1B)
)

private val LightContrastColors = AmExtendedColors(
    background = AmLightBackground,
    card = AmLightCard,
    secondarySurface = AmLightSecondary,
    primaryAccent = AmPrimaryAccent,
    primaryAccentLight = AmPrimaryAccentLight,
    primaryText = AmLightText,
    secondaryText = AmLightSecondaryText,
    mutedText = Color(0xFF838391),
    border = AmLightBorder,
    logoSurface = Color(0xFF161423),
    iconContainer = Color(0xFFEDE9FE),
    iconContainerBorder = Color(0xFFD5CCFC),
    isDark = false
)

private val AmShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AmGeneratorTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK_PREMIUM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val amColors = when (themeMode) {
        AppThemeMode.DARK_PREMIUM -> DarkPremiumColors
        AppThemeMode.AMOLED_DEEP -> DeepObsidianColors
        AppThemeMode.SYSTEM -> if (systemDark) DarkPremiumColors else LightContrastColors
    }

    val materialColorScheme = if (amColors.isDark) {
        darkColorScheme(
            primary = amColors.primaryAccent,
            onPrimary = AmPrimaryText,
            secondary = amColors.secondarySurface,
            onSecondary = amColors.primaryText,
            background = amColors.background,
            onBackground = amColors.primaryText,
            surface = amColors.card,
            onSurface = amColors.primaryText,
            surfaceVariant = amColors.secondarySurface,
            onSurfaceVariant = amColors.secondaryText,
            outline = amColors.border,
            error = StatusFailed,
            onError = AmPrimaryText
        )
    } else {
        lightColorScheme(
            primary = amColors.primaryAccent,
            onPrimary = Color.White,
            secondary = amColors.secondarySurface,
            onSecondary = amColors.primaryText,
            background = amColors.background,
            onBackground = amColors.primaryText,
            surface = amColors.card,
            onSurface = amColors.primaryText,
            surfaceVariant = amColors.secondarySurface,
            onSurfaceVariant = amColors.secondaryText,
            outline = amColors.border,
            error = StatusFailed,
            onError = Color.White
        )
    }

    CompositionLocalProvider(LocalAmColors provides amColors) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = AmTypography,
            shapes = AmShapes,
            content = content
        )
    }
}
