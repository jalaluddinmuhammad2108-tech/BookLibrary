package com.example.booklibrary.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Warna "surfaceContainer..." diisi eksplisit supaya kartu, dialog, dan bottom bar
// tidak memakai warna bawaan Material yang bernuansa ungu.
private val LightColors = lightColorScheme(
    primary = Navy,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9E8F3),
    onPrimaryContainer = Color(0xFF0A2A40),
    secondary = Color(0xFF3F6E8C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3EEF6),
    onSecondaryContainer = Color(0xFF0F2B3D),
    tertiary = Color(0xFFB26A00),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFF0D6),
    onTertiaryContainer = Color(0xFF4A2C00),
    error = Color(0xFFC0392B),
    onError = Color.White,
    errorContainer = Color(0xFFFBE4E1),
    onErrorContainer = Color(0xFF5C1209),
    background = Color(0xFFF4F7FA),
    onBackground = Color(0xFF14202A),
    surface = Color.White,
    onSurface = Color(0xFF14202A),
    surfaceVariant = Color(0xFFE8EEF4),
    onSurfaceVariant = Color(0xFF53606C),
    outline = Color(0xFFB8C4D0),
    outlineVariant = Color(0xFFDCE4EC),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF7F9FB),
    surfaceContainer = Color(0xFFF0F4F8),
    surfaceContainerHigh = Color(0xFFEAF0F5),
    surfaceContainerHighest = Color(0xFFE4EBF2)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8FC1E3),
    onPrimary = Color(0xFF06283D),
    primaryContainer = Color(0xFF1B4B6B),
    onPrimaryContainer = Color(0xFFD2E6F5),
    secondary = Color(0xFFA9C7DC),
    onSecondary = Color(0xFF123347),
    secondaryContainer = Color(0xFF2A4A5E),
    onSecondaryContainer = Color(0xFFD7EAF7),
    tertiary = Color(0xFFF0B968),
    onTertiary = Color(0xFF402500),
    tertiaryContainer = Color(0xFF5A3A00),
    onTertiaryContainer = Color(0xFFFFE2B3),
    error = Color(0xFFFF8F84),
    onError = Color(0xFF540C05),
    errorContainer = Color(0xFF7A1F16),
    onErrorContainer = Color(0xFFFFDAD5),
    background = Color(0xFF0E151B),
    onBackground = Color(0xFFE2E8EE),
    surface = Color(0xFF131C23),
    onSurface = Color(0xFFE2E8EE),
    surfaceVariant = Color(0xFF2A3640),
    onSurfaceVariant = Color(0xFFB4C0CB),
    outline = Color(0xFF7E8B97),
    outlineVariant = Color(0xFF3A4753),
    surfaceContainerLowest = Color(0xFF0A1015),
    surfaceContainerLow = Color(0xFF111A21),
    surfaceContainer = Color(0xFF16212A),
    surfaceContainerHigh = Color(0xFF1C2832),
    surfaceContainerHighest = Color(0xFF23303B)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BookLibraryTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}