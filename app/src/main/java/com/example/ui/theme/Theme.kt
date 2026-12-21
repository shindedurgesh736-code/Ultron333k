package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val UltronDarkColorScheme = darkColorScheme(
    primary = UltronRedPrimary,
    onPrimary = UltronTextPrimary,
    primaryContainer = UltronCrimsonDark,
    onPrimaryContainer = UltronRedBright,
    secondary = UltronRedBright,
    onSecondary = UltronTextPrimary,
    background = UltronBlack,
    onBackground = UltronTextPrimary,
    surface = UltronSurface,
    onSurface = UltronTextPrimary,
    surfaceVariant = UltronSurfaceVariant,
    onSurfaceVariant = UltronTextSecondary,
    outline = UltronCardBorder
)

@Composable
fun UltronTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = UltronDarkColorScheme,
        typography = Typography,
        content = content
    )
}
