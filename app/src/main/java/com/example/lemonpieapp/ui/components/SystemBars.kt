package com.example.lemonpieapp.ui.components

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Oscurece los íconos del sistema mientras tienen el amarillo detrás: los de arriba, los de abajo
 * o los dos. En modo claro ya son oscuros.
 */
@Composable
fun SystemIconsOnLemon(top: Boolean, bottom: Boolean) {
    val isLight = !isSystemInDarkTheme()
    val view = LocalView.current
    val window = (LocalContext.current as? Activity)?.window ?: return
    DisposableEffect(window, isLight, top, bottom) {
        val icons = WindowCompat.getInsetsController(window, view)
        icons.isAppearanceLightStatusBars = isLight || top
        icons.isAppearanceLightNavigationBars = isLight || bottom
        onDispose {
            icons.isAppearanceLightStatusBars = isLight
            icons.isAppearanceLightNavigationBars = isLight
        }
    }
}
