package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = BillBuxGreenPrimary,
    onPrimary = Color.White,
    primaryContainer = BillBuxGreenContainer,
    onPrimaryContainer = BillBuxOnGreenContainer,
    secondary = BillBuxTealSecondary,
    onSecondary = Color.White,
    secondaryContainer = BillBuxTealContainer,
    onSecondaryContainer = BillBuxOnTealContainer,
    tertiary = BillBuxGoldTertiary,
    onTertiary = Color.White,
    tertiaryContainer = BillBuxGoldContainer,
    onTertiaryContainer = BillBuxOnGoldContainer,
    background = BillBuxBackground,
    onBackground = BillBuxOnBackground,
    surface = BillBuxSurface,
    onSurface = BillBuxOnSurface,
    surfaceVariant = BillBuxSurfaceVariant,
    onSurfaceVariant = BillBuxOnSurfaceVariant,
    outline = BillBuxOutline,
    outlineVariant = Color(0xFFCBD5E1)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF34D399),
    onPrimary = Color(0xFF064E3B),
    primaryContainer = Color(0xFF065F46),
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = Color(0xFF5EEAD4),
    onSecondary = Color(0xFF134E4A),
    secondaryContainer = Color(0xFF115E59),
    onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF78350F),
    background = Color(0xFF0F172A),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF1E293B),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF334155),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF475569)
)

@Composable
fun BillBuxTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
