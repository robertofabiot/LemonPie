package com.example.lemonpieapp

import android.app.Activity
import android.content.Intent
import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.robolectric.Shadows.shadowOf
import java.io.File

/** Exporta e importa desde Ajustes, contestando por el selector de archivos del sistema. */
class BackupFlowTest : AppTest() {

    @get:Rule
    val folder = TemporaryFolder()

    /** Toca una fila que abre el selector y elige ese archivo. */
    private fun tapAndChoose(text: String, file: File): Intent {
        tap(text)
        val activity = shadowOf(compose.activity)
        compose.waitUntil(5_000) { activity.peekNextStartedActivityForResult() != null }
        val request = activity.nextStartedActivityForResult.intent
        compose.runOnUiThread { activity.receiveResult(request, Activity.RESULT_OK, Intent().setData(Uri.fromFile(file))) }
        return request
    }

    private fun openSettings() {
        waitFor("¿Qué entrenas hoy?")
        tap("Ajustes")
        waitFor("Exportar datos")
    }

    @Test
    fun `se exporta al archivo elegido`() {
        val file = folder.newFile("copia.json")
        file.writeText("x".repeat(100_000))
        openSettings()
        val request = tapAndChoose("Exportar datos", file)
        waitFor("Datos exportados.")
        assertEquals(Intent.ACTION_CREATE_DOCUMENT, request.action)
        assertTrue(file.readText().run { startsWith("{\"version\":1") && endsWith("}") && contains("Press de banca") })

        tapAndChoose("Exportar datos", File(folder.root, "carpeta/que/no/existe.json"))
        waitFor("No se pudo guardar el archivo.")
    }
}
