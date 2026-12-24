package com.example.lemonpieapp.data

import android.app.Application
import android.content.Context
import com.example.lemonpieapp.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.xmlpull.v1.XmlPullParser

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class SettingsTest {

    private val app = RuntimeEnvironment.getApplication()

    @Test
    fun `el permiso de avisos se pide una vez por telefono y el descanso viaja en la copia`() {
        val settings = Settings(app)
        settings.setRest(120)
        assertTrue(settings.askOnceForNotices())
        assertFalse(Settings(app).askOnceForNotices())

        // En un teléfono nuevo llega todo menos "device".
        app.getSharedPreferences("device", Context.MODE_PRIVATE).edit().clear().commit()
        val restored = Settings(app)
        assertEquals(120, restored.restSeconds.value)
        assertTrue(restored.askOnceForNotices())
    }

    @Test
    fun `la copia de Android solo deja afuera lo propio del telefono`() {
        assertEquals(listOf("cloud-backup: exclude device.xml", "device-transfer: exclude device.xml"), rules(R.xml.data_extraction_rules))
        assertEquals(listOf("full-backup-content: exclude device.xml"), rules(R.xml.backup_rules))
    }

    /** Cada regla del archivo, con la sección en la que está. */
    private fun rules(file: Int): List<String> {
        val found = mutableListOf<String>()
        var section = ""
        val xml = app.resources.getXml(file)
        while (xml.next() != XmlPullParser.END_DOCUMENT) {
            if (xml.eventType != XmlPullParser.START_TAG) continue
            if (xml.name == "include" || xml.name == "exclude") found += "$section: ${xml.name} ${xml.getAttributeValue(null, "path")}"
            else section = xml.name
        }
        return found
    }
}
