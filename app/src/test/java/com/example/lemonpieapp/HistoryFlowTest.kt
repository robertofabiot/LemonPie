package com.example.lemonpieapp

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
}
