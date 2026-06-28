package com.example.servd.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// SERVD is dark-only by design. No dynamic color, no light scheme.
private val ServdColorScheme = darkColorScheme(
    primary = ServdGold,
    onPrimary = Color.Black,
    secondary = ServdGold,
    background = ServdDark,
    onBackground = Color.White,
    surface = ServdCard,
    onSurface = Color.White,
)

@Composable
fun ServdTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ServdColorScheme,
        typography = Typography,
        content = content
    )
}
