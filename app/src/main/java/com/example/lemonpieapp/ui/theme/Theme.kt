package com.example.lemonpieapp.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private val LemonPieColors = lightColorScheme(
    primary = Ink,
    onPrimary = Cream,
    secondary = Lemon,
    onSecondary = Ink,
    background = Cream,
    onBackground = Ink,
    surface = Cream,
    onSurface = Ink,
    onSurfaceVariant = SoftInk,
    surfaceContainerHigh = Cream
)

/** La app tiene un solo tema, claro, aunque el teléfono esté en modo oscuro. */
@Composable
fun LemonPieAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LemonPieColors, typography = Typography) {
        CompositionLocalProvider(LocalContentColor provides Ink, content = content)
    }
}
