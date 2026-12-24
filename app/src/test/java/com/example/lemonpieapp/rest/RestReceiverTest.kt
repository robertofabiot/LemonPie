package com.example.lemonpieapp.rest

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.Intent
import android.os.Vibrator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [24, 31, 35], application = Application::class)
class RestReceiverTest {

    private val app = RuntimeEnvironment.getApplication()

    @Test
    fun `al terminar el descanso vibra`() {
        RestReceiver().onReceive(app, Intent())
        val vibrator = shadowOf(app.getSystemService(Vibrator::class.java))
        assertEquals(listOf(0L, 300L, 160L, 300L), vibrator.pattern.toList())
    }

    @Test
    @Config(sdk = [35])
    fun `el aviso dice lo que sigue, pero solo si hay permiso`() {
        val notices = shadowOf(app.getSystemService(NotificationManager::class.java))
        val end = Intent().putExtra(RestReceiver.NEXT, "Press de banca, serie 2 de 4")
        RestReceiver().onReceive(app, end)
        assertTrue(notices.allNotifications.isEmpty())

        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        RestReceiver().onReceive(app, end)
        val notice = notices.allNotifications.single()
        assertEquals("Terminó el descanso", notice.extras.getString(Notification.EXTRA_TITLE))
        assertEquals("Press de banca, serie 2 de 4", notice.extras.getString(Notification.EXTRA_TEXT))

        RestNotice.hide(app)
        assertTrue(notices.allNotifications.isEmpty())
    }

    @Test
    @Config(sdk = [24, 31])
    fun `antes de Android 13 el aviso no necesita permiso`() {
        RestReceiver().onReceive(app, Intent().putExtra(RestReceiver.NEXT, "Press de banca, serie 2 de 4"))
        val notices = shadowOf(app.getSystemService(NotificationManager::class.java)).allNotifications
        assertEquals("Press de banca, serie 2 de 4", notices.single().extras.getString(Notification.EXTRA_TEXT))
    }
}
