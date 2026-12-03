package com.test.nbackgame.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ClinicalDarkColorScheme = darkColorScheme(
    primary = CogPrimaryBlue,
    onPrimary = CogTextPrimary,
    secondary = CogLightBlue,
    onSecondary = CogBackground,
    tertiary = CogWarningAmber,
    background = CogBackground,
    onBackground = CogTextPrimary,
    surface = CogSurface,
    onSurface = CogTextPrimary,
    surfaceVariant = CogSurfaceVariant,
    onSurfaceVariant = CogTextSecondary,
    outline = CogBorder,
    error = CogDangerRed,
    onError = CogTextPrimary
)

@Composable
fun NBackGameTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ClinicalDarkColorScheme,
        typography = Typography,
        content = content
    )
}
