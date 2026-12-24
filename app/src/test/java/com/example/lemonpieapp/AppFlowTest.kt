package com.example.lemonpieapp

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

/**
 * Recorre la app real, con su base de datos y Hilt, desde una instalación limpia.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AppFlowTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private fun count(text: String) = compose.onAllNodesWithText(text).fetchSemanticsNodes().size

    private fun waitFor(text: String, times: Int = 1) = compose.waitUntil(5_000) { count(text) == times }

    private fun waitForLabel(label: String) =
        compose.waitUntil(5_000) { compose.onAllNodesWithContentDescription(label).fetchSemanticsNodes().size == 1 }

    private fun tap(text: String) = compose.onNode(hasText(text) and hasClickAction()).performClick()

    private fun tapLabel(label: String) = compose.onNodeWithContentDescription(label).performClick()

    @Test
    fun `se entrena desde hoy tocando una sola vez por serie`() {
        waitFor("¿Qué entrenas hoy?")
        tap("Empuje")
        waitFor("Press de banca")
        tap("Empezar")

        waitFor("Primera vez: elige con qué peso empezar.")
        tapLabel("25\u00A0kg")
        waitFor("Empezar con 25\u00A0kg")
        tap("Empezar con 25\u00A0kg")

        waitForLabel("Serie 1 de 4")
        waitFor("25")
        tapLabel("Más peso")
        waitFor("27,5")
        tapLabel("Podía hacer 2 más. Anotar serie")

        waitFor("Sigue la serie 2 de 4")
        tap("Saltar")
        waitForLabel("Serie 2 de 4")
        waitFor("27,5")

        tapLabel("Salir del entrenamiento")
        waitFor("Empezar")
    }

    @Test
    fun `mantener presionado repite el paso y al soltar no suma otro`() {
        waitFor("¿Qué entrenas hoy?")
        tap("Empuje")
        waitFor("Press de banca")
        tap("Empezar")
        waitFor("Empezar con 20\u00A0kg")
        tap("Empezar con 20\u00A0kg")
        waitForLabel("Serie 1 de 4")

        compose.mainClock.autoAdvance = false
        compose.onNodeWithContentDescription("Más repeticiones").performTouchInput { down(center) }
        repeat(100) { if (count("12") == 0) compose.mainClock.advanceTimeByFrame() }
        compose.onNodeWithContentDescription("Más repeticiones").performTouchInput { up() }
        compose.mainClock.advanceTimeBy(500)
        assertEquals(1, count("12"))
    }

    @Test
    fun `una instalacion limpia se puede vaciar por completo`() {
        waitFor("¿Qué entrenas hoy?")
        tap("Rutinas")
        listOf("Empuje", "Tirón", "Pierna").forEach { name ->
            waitFor(name)
            tap(name)
            waitFor("Borrar rutina")
            tap("Borrar rutina")
            waitFor("¿Borrar $name?")
            tap("Borrar")
            waitFor("Borrar rutina", times = 0)
            waitFor(name, times = 0)
        }
        waitFor("Toca + para crear la primera.")

        tap("Hoy")
        waitFor("Aún no tienes rutinas")
        compose.onNodeWithText("Crear rutina").assertIsDisplayed()

        tap("Ajustes")
        waitFor("Principal")
        assertEquals(1, count("En uso"))
    }

    @Test
    fun `los ejercicios de una rutina se ordenan arrastrandolos`() {
        waitFor("¿Qué entrenas hoy?")
        tap("Rutinas")
        openRoutine("Empuje")
        val rowHeight = 56
        compose.onNodeWithText("Press de banca").performTouchInput {
            down(center)
            advanceEventTime(800)
            repeat(rowHeight * 2 / 8 + 1) { moveBy(Offset(0f, 8.dp.toPx())) }
            up()
        }
        compose.waitUntil(5_000) { top("Extensión de tríceps") < top("Press de banca") }
        assertTrue(top("Press militar") < top("Extensión de tríceps"))

        // Al volver a entrar, el orden es el guardado y no solo el de la pantalla.
        tapLabel("Volver")
        openRoutine("Empuje")
        assertTrue(top("Extensión de tríceps") < top("Press de banca"))
    }

    @Test
    fun `tocar dos veces deshacer devuelve el ejercicio una sola vez`() {
        waitFor("¿Qué entrenas hoy?")
        tap("Rutinas")
        openRoutine("Empuje")
        tap("Press militar")
        waitFor("Quitar")
        tap("Quitar")
        waitFor("Press militar", times = 0)

        compose.mainClock.autoAdvance = false
        tap("Deshacer")
        compose.mainClock.advanceTimeBy(60)
        tap("Deshacer")
        settle()
        assertEquals(1, count("Press militar"))
        assertEquals(0, count("Deshacer"))
    }

    @Test
    fun `se arma una rutina propia desde cero`() {
        waitFor("¿Qué entrenas hoy?")
        tap("Rutinas")
        waitForLabel("Crear rutina")
        // Un campo de texto mantiene viva la pantalla: aquí el reloj se avanza a mano.
        compose.mainClock.autoAdvance = false
        settle()
        tapLabel("Crear rutina"); settle()
        type("Espalda"); settle()
        tap("Crear rutina"); tap("Crear rutina"); settle()

        tapLabel("lunes"); tapLabel("jueves"); settle()
        compose.onNodeWithContentDescription("jueves").assertIsSelected()
        tap("Agregar ejercicio"); settle()
        tapLabel("Crear ejercicio"); settle()
        type("Remo con mancuerna"); settle()
        compose.onNodeWithText("Crear ejercicio").assertIsNotEnabled()
        tap("Mancuernas"); tap("Un lado por vez"); settle()
        assertEquals(1, count("Anota el peso de una mancuerna. Cuenta las repeticiones del lado que hizo menos."))
        tap("Crear ejercicio"); settle()

        // Vuelve a la rutina con el ejercicio abierto para ajustarlo.
        tapLabel("Más series"); tapLabel("Menos repeticiones"); settle()
        assertEquals(listOf(1, 1), listOf(count("4"), count("9")))

        tapLabel("Volver"); settle()
        assertEquals(listOf(1, 1), listOf(count("Espalda"), count("Lunes y jueves")))
        tap("Hoy"); settle()
        tap("Espalda"); settle()
        assertEquals(1, count("4 × 9"))
        tap("Empezar"); settle()
        tap("Empezar con 2,5\u00A0kg"); settle()
        compose.onNodeWithContentDescription("Serie 1 de 4").assertExists()
        assertEquals(1, count("repeticiones por lado"))
    }

    private fun openRoutine(name: String) {
        waitFor("Mis ejercicios")
        waitFor(name)
        tap(name)
        waitFor("Mis ejercicios", times = 0)
        waitFor("Press de banca")
    }

    private fun top(text: String) = compose.onNodeWithText(text).getUnclippedBoundsInRoot().top

    private fun type(name: String) = compose.onNodeWithContentDescription("Nombre").performTextInput(name)

    /** Deja que terminen las lecturas de la base y las animaciones. */
    private fun settle() = repeat(25) {
        Thread.sleep(8)
        ShadowLooper.idleMainLooper()
        compose.mainClock.advanceTimeBy(50)
    }
}
