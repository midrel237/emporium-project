package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val EmporiumLightColorScheme = lightColorScheme(
    primary = DeepDuckBlue,
    onPrimary = PureWhite,
    primaryContainer = IceBlue,
    onPrimaryContainer = DeepDuckBlue,
    secondary = SteelBlue,
    onSecondary = PureWhite,
    secondaryContainer = LightCeladonBlue,
    onSecondaryContainer = DeepDuckBlue,
    tertiary = LightCeladonBlue,
    onTertiary = DeepDuckBlue,
    tertiaryContainer = IceBlue,
    onTertiaryContainer = DeepDuckBlue,
    background = PaleGreyishAqua,
    onBackground = PrimaryText,
    surface = PureWhite,
    onSurface = PrimaryText,
    surfaceVariant = IceBlue,
    onSurfaceVariant = SecondaryText,
    outline = BorderColor,
    outlineVariant = BorderColor,
    error = ErrorRed,
    onError = PureWhite
)

private val EmporiumDarkColorScheme = darkColorScheme(
    primary = LightCeladonBlue,
    onPrimary = DeepDuckBlue,
    primaryContainer = DeepDuckBlue,
    onPrimaryContainer = IceBlue,
    secondary = SteelBlue,
    onSecondary = PureWhite,
    secondaryContainer = DarkCardSurface,
    onSecondaryContainer = LightCeladonBlue,
    tertiary = IceBlue,
    onTertiary = DeepDuckBlue,
    background = DarkDeepDuck,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkCardSurface,
    onSurfaceVariant = DarkTextSecondary,
    outline = SteelBlue,
    error = ErrorRed,
    onError = PureWhite
)

@Composable
fun EmporiumTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) EmporiumDarkColorScheme else EmporiumLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = EmporiumTypography,
        content = content
    )
}
