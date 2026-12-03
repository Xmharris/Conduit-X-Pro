package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Minimal Precision Dark Color Scheme (Deep Zinc / Obsidian with crisp Amber accents)
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFF59E0B),           // Electric Amber
    onPrimary = Color(0xFF09090B),
    primaryContainer = Color(0xFF271F0C),
    onPrimaryContainer = Color(0xFFFDE68A),
    secondary = Color(0xFF38BDF8),         // Precision Sky Blue
    onSecondary = Color(0xFF09090B),
    secondaryContainer = Color(0xFF0C243B),
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = Color(0xFF34D399),          // Precision Emerald
    onTertiary = Color(0xFF064E3B),
    background = Color(0xFF09090B),        // Minimal Zinc 950
    onBackground = Color(0xFFFAFAFA),
    surface = Color(0xFF141418),          // Minimal Zinc 900
    onSurface = Color(0xFFFAFAFA),
    surfaceVariant = Color(0xFF1F1F24),
    onSurfaceVariant = Color(0xFFA1A1AA),
    outline = Color(0xFF2E2E36),
    outlineVariant = Color(0xFF1F1F24),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A)
)

// Minimal Precision Light Color Scheme (Ultra-clean architectural white with warm amber accents)
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFFD97706),           // Warm Amber
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFEF3C7),
    onPrimaryContainer = Color(0xFF78350F),
    secondary = Color(0xFF0284C7),         // Blueprint Sky
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0369A1),
    tertiary = Color(0xFF059669),          // Emerald
    onTertiary = Color.White,
    background = Color(0xFFFAFAFA),        // Minimal Clean Off-White
    onBackground = Color(0xFF09090B),
    surface = Color(0xFFFFFFFF),          // Pure White
    onSurface = Color(0xFF09090B),
    surfaceVariant = Color(0xFFF4F4F5),   // Zinc 100
    onSurfaceVariant = Color(0xFF52525B),  // Zinc 600
    outline = Color(0xFFE4E4E7),           // Zinc 200
    outlineVariant = Color(0xFFF4F4F5),
    error = Color(0xFFDC2626),
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
