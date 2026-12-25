package com.example.lemonpieapp

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Recorre la app armando rutinas, ejercicios y gimnasios. */
class AppFlowTest : AppTest() {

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

    @Test
    fun `un equipo se renombra y explica que pesos van en el`() {
        waitFor("¿Qué entrenas hoy?")
        tap("Ajustes")
        waitFor("Principal")
        compose.mainClock.autoAdvance = false
        tap("Principal"); settle()
        tap("Barra"); settle()
        assertEquals(1, count("Aquí va lo que pesa sin discos. La app le suma los de Discos, iguales a cada lado. Toca un peso para quitarlo."))

        compose.onNodeWithContentDescription("Nombre del equipo").performTextReplacement("Barra olímpica"); settle()
        tapLabel("Quitar 20 kg"); settle()
        assertEquals(1, count("Quitaste 20\u00A0kg."))
        tap("Deshacer"); settle()
        compose.onNodeWithContentDescription("Quitar 20 kg").assertExists()

        tapLabel("Volver"); settle()
        assertEquals(listOf(1, 0), listOf(count("Barra olímpica"), count("Barra")))
        tap("Discos"); settle()
        assertEquals(listOf(0, 0), listOf(count("Pesos fijos"), count("Borrar equipo")))
    }

    @Test
    fun `un equipo se borra solo si ningun ejercicio lo usa`() {
        waitFor("¿Qué entrenas hoy?")
        tap("Ajustes")
        waitFor("Principal")
        compose.mainClock.autoAdvance = false
        tap("Principal"); settle()
        tap("Barra"); settle()
        tap("Borrar equipo"); settle()
        assertEquals(1, count("Press de banca y Press militar se hacen con este equipo. Cámbialo ahí antes de borrarlo."))
        tap("Entendido"); settle()
        tapLabel("Volver"); settle()

        tap("Mancuernas"); settle()
        tap("Borrar equipo"); settle()
        tap("Borrar"); settle()
        assertEquals(listOf(1, 0), listOf(count("Barra"), count("Mancuernas")))
    }
}
