package com.example.lemonpieapp

import androidx.compose.ui.graphics.toArgb
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import com.example.lemonpieapp.ui.theme.DarkColors
import com.example.lemonpieapp.ui.theme.LightColors
import org.junit.Assert.assertEquals
import org.junit.Test
import org.robolectric.annotation.Config

/** Lo que cambia con el modo oscuro del teléfono. */
class NightFlowTest : AppTest() {

    private fun icons() = compose.activity.run { WindowCompat.getInsetsController(window, window.decorView) }

    private fun waitForDarkIcons(areDark: Boolean) = compose.waitUntil(5_000) {
        icons().isAppearanceLightStatusBars == areDark && icons().isAppearanceLightNavigationBars == areDark
    }

    @Test
    @Config(qualifiers = "+night")
    fun `en oscuro los iconos del sistema son claros`() = waitForDarkIcons(false)

    @Test
    fun `en claro los iconos del sistema son oscuros`() = waitForDarkIcons(true)

    @Test
    fun `la app se abre en claro con el mismo fondo que muestra el sistema`() =
        assertEquals(LightColors.background.toArgb(), ContextCompat.getColor(compose.activity, R.color.background))

    @Test
    @Config(qualifiers = "+night")
    fun `la app se abre en oscuro con el mismo fondo que muestra el sistema`() =
        assertEquals(DarkColors.background.toArgb(), ContextCompat.getColor(compose.activity, R.color.background))
}
