package com.romero.cedicard.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CediColorScheme = lightColorScheme(
    primary = CediRed,
    onPrimary = Color.White,
    background = CediBackground,
    onBackground = CediText,
    surface = CediSurface,
    onSurface = CediText,
    surfaceVariant = CediSurfaceVariant,
    onSurfaceVariant = CediTextSecondary,
    outline = CediOutline,
    error = CediRed,
    errorContainer = CediErrorContainer,
    onErrorContainer = CediRedDark
)

@Composable
fun CedicardTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CediColorScheme,
        typography = Typography,
        content = content
    )
}