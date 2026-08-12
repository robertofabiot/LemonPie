package com.example.lemonpieapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LemonPieDarkColorScheme = darkColorScheme(
    primary = LemonLime,
    onPrimary = MidnightViolet,
    background = MidnightViolet,
    onBackground = Color.White,
    surface = SlateGrey,
    onSurface = Color.White,
    error = Brandy,
    onError = Color.White
)

@Composable
fun LemonPieAppTheme(
    content: @Composable () -> Unit
) {
    // Forzamos el esquema oscuro para cuidar la vista a primera hora de la mañana
    val colorScheme = LemonPieDarkColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography, // Mantiene la tipografía Roboto por defecto de Compose
        content = content
    )
}