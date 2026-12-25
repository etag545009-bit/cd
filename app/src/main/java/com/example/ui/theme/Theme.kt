package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = CropGreenPrimary,
    secondary = CropGreenSecondary,
    tertiary = CropGreenAccent,
    background = CropBackground,
    surface = CropSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = CropTextPrimary,
    onSurface = CropTextPrimary,
    surfaceVariant = CropGreenLight,
    onSurfaceVariant = CropGreenDark,
    outline = CropCardBorder,
    error = CropError
)

@Composable
fun CropDoctorTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
