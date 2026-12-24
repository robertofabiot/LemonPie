package com.example.lemonpieapp.ui

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.example.lemonpieapp.ui.components.rememberReorderState
import com.example.lemonpieapp.ui.components.reorderHandle
import com.example.lemonpieapp.ui.components.reorderItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Una lista de 20 elementos de 50 dp, de los que se ven 6. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h891dp-xhdpi")
class ReorderTest {

    @get:Rule
    val compose = createComposeRule()

    private var shown by mutableStateOf((0..19).toList())
    private var saved = emptyList<Int>()

    private fun showList() = compose.setContent {
        val state = rememberReorderState(
            order = { shown }, onLift = {},
            onMove = { from, to -> shown = shown.toMutableList().apply { add(to, removeAt(from)) } },
            onDrop = { saved = shown }
        )
        LazyColumn(Modifier.height(300.dp).testTag("lista"), state.list) {
            items(shown, key = { it }) { id ->
                Box(Modifier.reorderItem(state, id).reorderHandle(state, id).height(50.dp).fillMaxWidth()) { Text("$id") }
            }
        }
    }

    private fun touch(action: TouchInjectionScope.() -> Unit) = compose.onNodeWithTag("lista").performTouchInput(action)

    private fun TouchInjectionScope.lift(row: Int) {
        down(Offset(centerX, (row * 50 + 25).dp.toPx()))
        advanceEventTime(800)
        moveBy(Offset(0f, 1f))
    }

    /** Arrastra de a poco, como un dedo, dejando que la lista se acomode. */
    private fun dragBy(rows: Float) = repeat(20) {
        touch { moveBy(Offset(0f, (rows * 50 / 20).dp.toPx())) }
        compose.mainClock.advanceTimeByFrame()
    }

    /** Mientras algo está en el aire la lista no se queda quieta: el reloj se avanza a mano. */
    private fun drag(row: Int, whileHeld: () -> Unit) {
        compose.mainClock.autoAdvance = false
        touch { lift(row) }
        compose.mainClock.advanceTimeByFrame()
        whileHeld()
        touch { up() }
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
    }

    @Test
    fun `se mueve hasta donde se lo suelta, hacia abajo y hacia arriba`() {
        showList()
        drag(row = 0) { dragBy(2f) }
        assertEquals(listOf(1, 2, 0, 3), saved.take(4))

        drag(row = 3) { dragBy(-3f) }
        assertEquals(listOf(3, 1, 2, 0), saved.take(4))
    }

    @Test
    fun `mantenerlo contra el borde desliza la lista`() {
        showList()
        drag(row = 1) {
            dragBy(5.2f)
            compose.mainClock.advanceTimeBy(6_000)
        }

        assertTrue("quedó en ${saved.indexOf(1)}", saved.indexOf(1) > 8)
        assertEquals((0..19).toList(), saved.sorted())
    }

    @Test
    fun `un toque corto no levanta nada`() {
        showList()
        touch { down(Offset(centerX, 25.dp.toPx())); up() }
        compose.waitForIdle()
        assertTrue(saved.isEmpty())
    }
}
