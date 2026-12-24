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

    private fun startResting() {
        waitFor("¿Qué entrenas hoy?")
        tap("Empuje")
        waitFor("Empezar")
        tap("Empezar")
        waitFor("Primera vez: elige con qué peso empezar.")
        tap("Empezar con 20\u00A0kg")
        waitForLabel("Podía hacer 1 más. Anotar serie")
        tapLabel("Podía hacer 1 más. Anotar serie")
        waitFor("Saltar")
    }

    @Test
    @Config(qualifiers = "+night")
    fun `en oscuro los iconos del sistema son claros salvo sobre el amarillo`() {
        waitForDarkIcons(false)
        startResting()
        waitForDarkIcons(true)
        tap("Saltar")
        waitForDarkIcons(false)
    }

    @Test
    fun `en claro los iconos del sistema son siempre oscuros`() {
        waitForDarkIcons(true)
        startResting()
        waitForDarkIcons(true)
        tap("Saltar")
        waitFor("Saltar", times = 0)
        waitForDarkIcons(true)
    }

    @Test
    fun `la app se abre en claro con el mismo fondo que muestra el sistema`() =
        assertEquals(LightColors.background.toArgb(), ContextCompat.getColor(compose.activity, R.color.background))

    @Test
    @Config(qualifiers = "+night")
    fun `la app se abre en oscuro con el mismo fondo que muestra el sistema`() =
        assertEquals(DarkColors.background.toArgb(), ContextCompat.getColor(compose.activity, R.color.background))
}
