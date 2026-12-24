package com.example.lemonpieapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

/** El fondo. */
val Paper: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.background

/** El texto y los íconos. */
val Ink: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onBackground

/** Lo que acompaña y no hace falta leer primero. */
val SoftInk: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSurfaceVariant

/** Solo para lo que se toca o está elegido. Nunca en textos: sobre crema no se lee. */
val Lemon: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.secondary

/** Lo escrito sobre el amarillo. */
val LemonInk: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSecondary
