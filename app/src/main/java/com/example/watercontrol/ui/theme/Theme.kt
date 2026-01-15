package com.example.watercontrol.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val WaterPrimary = Color(0xFF2196F3)
private val WaterPrimaryDark = Color(0xFF1565C0)
private val WaterLight = Color(0xFFE3F2FD)
private val WaterAccent = Color(0xFF03DAC5)

private val DarkColorScheme = darkColorScheme(
    primary = WaterPrimary,
    primaryContainer = WaterLight,
    onPrimary = Color.White,
    secondary = WaterAccent,
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    onSurface = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = WaterPrimary,
    primaryContainer = WaterLight,
    onPrimary = Color.White,
    secondary = WaterAccent,
    background = Color.White,
    surface = Color.White,
    onSurface = Color.Black
)

@Composable
fun WaterControlTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}