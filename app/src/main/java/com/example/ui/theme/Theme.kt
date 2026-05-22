package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = CyberGreen,
    secondary = CyberCyan,
    tertiary = CyberAmber,
    background = MidnightSlate,
    surface = CarbonGrey,
    surfaceVariant = SteelGlass,
    onPrimary = Color(0xFF021B0A),
    onSecondary = Color(0xFF001E24),
    onBackground = ArcticWhite,
    onSurface = ArcticWhite,
    onSurfaceVariant = DimText,
    error = CoralRed
)

// Ensure consistent pro gamer dark presentation regardless of device system settings
private val LightColorScheme = DarkColorScheme 

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false, // Set to false to maintain beautiful corporate theme
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
