package com.example.lemonpieapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val Cream = Color(0xFFFFFCF3)
private val Brown = Color(0xFF2E2118)
private val SoftBrown = Color(0xFF74675A)
private val Yellow = Color(0xFFFFD84D)

private val Night = Color(0xFF1B1511)
private val RaisedNight = Color(0xFF2B231C)
private val Milk = Color(0xFFF5ECDD)
private val SoftMilk = Color(0xFFB0A292)

/** Un poco más bajo, porque en el descanso llena la pantalla. */
private val NightYellow = Color(0xFFF0C740)

internal val LightColors = lightColorScheme(
    primary = Brown,
    onPrimary = Cream,
    secondary = Yellow,
    onSecondary = Brown,
    background = Cream,
    onBackground = Brown,
    surface = Cream,
    onSurface = Brown,
    onSurfaceVariant = SoftBrown,
    surfaceContainerHigh = Cream
)

internal val DarkColors = darkColorScheme(
    primary = Milk,
    onPrimary = Night,
    secondary = NightYellow,
    onSecondary = Brown,
    background = Night,
    onBackground = Milk,
    surface = Night,
    onSurface = Milk,
    onSurfaceVariant = SoftMilk,
    surfaceContainerHigh = RaisedNight
)

/** Claro u oscuro, según cómo esté el teléfono. */
@Composable
fun LemonPieAppTheme(content: @Composable () -> Unit) =
    Colors(if (isSystemInDarkTheme()) DarkColors else LightColors, content)

/** Para lo que va sobre un fondo amarillo: ahí el texto es siempre oscuro. */
@Composable
fun OnLemon(content: @Composable () -> Unit) =
    Colors(MaterialTheme.colorScheme.copy(background = Lemon, onBackground = LemonInk), content)

@Composable
private fun Colors(scheme: ColorScheme, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = Typography) {
        CompositionLocalProvider(LocalContentColor provides Ink, content = content)
    }
}
