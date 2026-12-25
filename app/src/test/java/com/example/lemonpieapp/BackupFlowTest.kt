package com.example.lemonpieapp

import android.app.Activity
import android.content.Intent
import android.net.Uri
import com.example.lemonpieapp.data.AppDatabase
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
        assertTrue(file.readText().run { startsWith("{\"version\":${AppDatabase.VERSION},") && endsWith("}") && contains("Press de banca") })

        tapAndChoose("Exportar datos", File(folder.root, "carpeta/que/no/existe.json"))
        waitFor("No se pudo guardar el archivo.")
    }

    @Test
    fun `se importa un respaldo despues de confirmarlo`() {
        val file = folder.newFile("copia.json")
        openSettings()
        tapAndChoose("Exportar datos", file)
        waitFor("Datos exportados.")
        tapLabel("Más descanso")
        waitFor("1:45")

        assertEquals(Intent.ACTION_OPEN_DOCUMENT, tapAndChoose("Importar datos", file).action)
        waitFor("¿Reemplazar tus datos?")
        tap("Cancelar")
        waitFor("¿Reemplazar tus datos?", times = 0)
        waitFor("1:45")

        tapAndChoose("Importar datos", file)
        waitFor("¿Reemplazar tus datos?")
        tap("Importar")
        waitFor("Datos importados.")
        waitFor("1:30")
    }

    @Test
    fun `un archivo cualquiera se rechaza y lo dice`() {
        val file = folder.newFile("foto.jpg")
        file.writeText("no es un respaldo")
        openSettings()
        tapAndChoose("Importar datos", file)
        waitFor("Ese archivo no es un respaldo de LemonPie, o está dañado.")
    }
}
