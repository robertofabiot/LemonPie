package com.example.lemonpieapp

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Recorre la app real, con su base de datos y Hilt, desde una instalación limpia.
 * No abre diálogos con campos de texto: en Robolectric nunca terminan de dibujarse.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AppFlowTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private fun count(text: String) = compose.onAllNodesWithText(text).fetchSemanticsNodes().size

    private fun waitFor(text: String, times: Int = 1) = compose.waitUntil(5_000) { count(text) == times }

    @Test
    fun `una instalacion limpia muestra un solo gimnasio y se puede borrar todo`() {
        waitFor("Día de Empuje (Push)")
        repeat(3) { deleted ->
            compose.onAllNodesWithContentDescription("Borrar rutina").onFirst().performClick()
            compose.waitUntil(5_000) {
                compose.onAllNodesWithContentDescription("Borrar rutina").fetchSemanticsNodes().size == 2 - deleted
            }
        }
        waitFor("Aún no hay rutinas. Toca + para crear una.")

        compose.onNodeWithContentDescription("Configuración").performClick()
        waitFor("Principal [KG]")
        assertEquals(1, count("Perfil Activo: Principal (KG)"))

        compose.onAllNodesWithContentDescription("Borrar").onFirst().performClick()
        waitFor("Perfil Activo: Ninguno")
        waitFor("Principal [KG]", times = 0)
    }
}
