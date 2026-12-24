package com.example.lemonpieapp.rest

import android.app.Application
import android.content.Intent
import android.os.Vibrator
import org.junit.Assert.assertEquals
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
}
