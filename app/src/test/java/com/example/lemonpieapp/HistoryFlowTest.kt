package com.example.lemonpieapp

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import org.junit.Test

/** Recorre la app mirando lo que ya se entrenó. */
class HistoryFlowTest : AppTest() {

    /** Anota una serie de press de banca, 10 repeticiones con 20 kg, y abre ese entrenamiento en el historial. */
    private fun trainAndOpenHistory() {
        waitFor("¿Qué entrenas hoy?")
        tap("Empuje")
        waitFor("Press de banca")
        tap("Empezar")
        waitFor("Empezar con 20\u00A0kg")
        tap("Empezar con 20\u00A0kg")
        waitForLabel("Serie 1 de 4")
        tapLabel("Podía hacer 1 más. Anotar serie")
        waitFor("Sigue la serie 2 de 4")
        tapLabel("Salir del entrenamiento")
        waitFor("Seguir")
        tap("Historial")
        waitFor("Seguir", times = 0)
        waitFor("Empuje")
        tap("Empuje")
        waitFor("Press de banca")
    }

    @Test
    fun `una serie anotada aparece en el historial`() {
        trainAndOpenHistory()
        waitFor("20\u00A0kg")
        waitForLabel("10 repeticiones, RIR 1")
        tapLabel("Volver")
        waitFor("Press de banca", times = 0)
        waitFor("Historial", times = 2)
    }

    @Test
    fun `corregir una serie se guarda al hacerlo`() {
        trainAndOpenHistory()
        waitForLabel("10 repeticiones, RIR 1")
        tapLabel("10 repeticiones, RIR 1")
        waitForLabel("Podía hacer 1 más")
        compose.onNodeWithContentDescription("Podía hacer 1 más").assertIsSelected()
        tapLabel("Menos repeticiones")
        tapLabel("Más peso")
        tapLabel("Podía hacer 0 más")
        waitFor("9")
        tapLabel("Volver")
        waitForLabel("9 repeticiones, RIR 0")
        waitFor("22,5\u00A0kg")
    }

    @Test
    fun `al borrar la unica serie se borra el entrenamiento`() {
        trainAndOpenHistory()
        waitForLabel("10 repeticiones, RIR 1")
        tapLabel("10 repeticiones, RIR 1")
        waitFor("Borrar serie")
        waitForLabel("Podía hacer 1 más")
        tap("Borrar serie")
        waitFor("Es la única, así que también se borra el entrenamiento.")
        tap("Borrar")
        waitFor("Aquí van a aparecer tus entrenamientos.")
        tap("Hoy")
        waitFor("Empezar")
    }
}
