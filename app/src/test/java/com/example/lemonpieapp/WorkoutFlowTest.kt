package com.example.lemonpieapp

import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performTouchInput
import com.example.lemonpieapp.domain.WeekDay
import com.example.lemonpieapp.domain.weekDayOf
import org.junit.Assert.assertEquals
import org.junit.Test

/** Recorre la app entrenando. */
class WorkoutFlowTest : AppTest() {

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
        waitFor("Seguir")
        tap("Seguir")
        waitForLabel("Serie 2 de 4")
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
    fun `un dia sin rutina lo dice y deja entrenar igual`() {
        val today = weekDayOf(System.currentTimeMillis())
        val tomorrow = WeekDay.entries[(today.ordinal + 1) % 7]
        waitFor("¿Qué entrenas hoy?")
        tap("Rutinas")
        openRoutine("Empuje")
        tapLabel(tomorrow.full)
        waitForLabel(tomorrow.full)
        tapLabel("Volver")
        waitFor("Mis ejercicios")
        tap("Hoy")

        waitFor("Hoy no toca")
        waitFor("Mañana toca Empuje.")
        tap("Tirón")
        waitFor("Esta rutina no tiene ejercicios.")
    }

    @Test
    fun `una polea sin numeros se entrena contando placas`() {
        waitFor("¿Qué entrenas hoy?")
        tap("Ajustes")
        waitFor("Principal")
        compose.mainClock.autoAdvance = false
        tap("Principal"); settle()
        tap("Barra"); settle()
        tap("Placas"); settle()
        assertEquals(1, count("15"))
        compose.onNodeWithContentDescription("Agregar peso").assertDoesNotExist()
        tapLabel("Menos placas"); settle()
        tapLabel("Volver"); settle()
        assertEquals(1, count("14\u00A0placas"))

        tapLabel("Volver"); settle()
        tap("Hoy"); settle()
        tap("Empuje"); settle()
        tap("Empezar"); settle()
        assertEquals(1, count("Primera vez: elige con cuántas placas empezar."))
        tap("Empezar con 1\u00A0placa"); settle()
        assertEquals(1, count("placa"))
        tapLabel("Más peso"); settle()
        assertEquals(listOf(1, 1), listOf(count("2"), count("placas")))
    }
}
