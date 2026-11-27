package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class CalculatorKeyPalette(
    val numberContainer: Color,
    val numberContent: Color,
    val functionContainer: Color,
    val functionContent: Color,
    val operatorContainer: Color,
    val operatorContent: Color,
    val equalsContainer: Color,
    val equalsContent: Color,
    val clearContainer: Color,
    val clearContent: Color,
    val scientificContainer: Color,
    val scientificContent: Color,
    val scientificActiveContainer: Color,
    val scientificActiveContent: Color,
    val displayGlow: Color
)

private val LightKeyPalette = CalculatorKeyPalette(
    numberContainer = CeramicKeyNumber,
    numberContent = CeramicInkPrimary,
    functionContainer = CeramicKeyFunction,
    functionContent = CeramicInkPrimary,
    operatorContainer = CeramicKeyOperator,
    operatorContent = CeramicOnKeyOperator,
    equalsContainer = SignalVermilionLight,
    equalsContent = Color.White,
    clearContainer = CeramicInkPrimary,
    clearContent = CeramicBackground,
    scientificContainer = CeramicSurface,
    scientificContent = CeramicInkSecondary,
    scientificActiveContainer = CobaltContainerLight,
    scientificActiveContent = CobaltAccentLight,
    displayGlow = SignalVermilionLight.copy(alpha = 0.08f)
)

private val DarkKeyPalette = CalculatorKeyPalette(
    numberContainer = ObsidianKeyNumber,
    numberContent = ObsidianInkPrimary,
    functionContainer = ObsidianKeyFunction,
    functionContent = ObsidianInkPrimary,
    operatorContainer = ObsidianKeyOperator,
    operatorContent = ObsidianOnKeyOperator,
    equalsContainer = SignalOrangeDark,
    equalsContent = Color.White,
    clearContainer = ObsidianInkPrimary,
    clearContent = ObsidianBackground,
    scientificContainer = ObsidianSurface,
    scientificContent = ObsidianInkSecondary,
    scientificActiveContainer = CobaltContainerDark,
    scientificActiveContent = CobaltAccentDark,
    displayGlow = SignalOrangeDark.copy(alpha = 0.12f)
)

val LocalCalculatorKeyPalette = staticCompositionLocalOf { LightKeyPalette }

private val DarkColorScheme = darkColorScheme(
    primary = SignalOrangeDark,
    onPrimary = Color.White,
    primaryContainer = ObsidianKeyOperator,
    onPrimaryContainer = ObsidianOnKeyOperator,
    secondary = ObsidianInkPrimary,
    onSecondary = ObsidianBackground,
    secondaryContainer = ObsidianKeyFunction,
    onSecondaryContainer = ObsidianInkPrimary,
    tertiary = CobaltAccentDark,
    onTertiary = ObsidianBackground,
    tertiaryContainer = CobaltContainerDark,
    onTertiaryContainer = CobaltAccentDark,
    background = ObsidianBackground,
    onBackground = ObsidianInkPrimary,
    surface = ObsidianSurface,
    onSurface = ObsidianInkPrimary,
    surfaceVariant = ObsidianKeyNumber,
    onSurfaceVariant = ObsidianInkSecondary,
    outline = OutlineDark,
    outlineVariant = OutlineDark.copy(alpha = 0.5f),
    error = ErrorDark,
    onError = ObsidianBackground
)

private val LightColorScheme = lightColorScheme(
    primary = SignalVermilionLight,
    onPrimary = Color.White,
    primaryContainer = CeramicKeyOperator,
    onPrimaryContainer = CeramicOnKeyOperator,
    secondary = CeramicInkPrimary,
    onSecondary = CeramicBackground,
    secondaryContainer = CeramicKeyFunction,
    onSecondaryContainer = CeramicInkPrimary,
    tertiary = CobaltAccentLight,
    onTertiary = Color.White,
    tertiaryContainer = CobaltContainerLight,
    onTertiaryContainer = CobaltAccentLight,
    background = CeramicBackground,
    onBackground = CeramicInkPrimary,
    surface = CeramicSurface,
    onSurface = CeramicInkPrimary,
    surfaceVariant = CeramicKeyNumber,
    onSurfaceVariant = CeramicInkSecondary,
    outline = OutlineLight,
    outlineVariant = OutlineLight.copy(alpha = 0.6f),
    error = ErrorLight,
    onError = Color.White
)

@Composable
fun KalkulatorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val keyPalette = if (darkTheme) DarkKeyPalette else LightKeyPalette

    CompositionLocalProvider(LocalCalculatorKeyPalette provides keyPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CalculatorTypography,
            content = content
        )
    }
}
