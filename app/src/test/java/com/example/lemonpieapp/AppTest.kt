package com.example.lemonpieapp

import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

/** Base para recorrer la app real, con su base de datos y Hilt, desde una instalación limpia. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
abstract class AppTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    protected fun count(text: String) = compose.onAllNodesWithText(text).fetchSemanticsNodes().size

    protected fun waitFor(text: String, times: Int = 1) = compose.waitUntil(5_000) { count(text) == times }

    protected fun waitForLabel(label: String) =
        compose.waitUntil(5_000) { compose.onAllNodesWithContentDescription(label).fetchSemanticsNodes().size == 1 }

    protected fun tap(text: String) = compose.onNode(hasText(text) and hasClickAction()).performClick()

    protected fun tapLabel(label: String) = compose.onNodeWithContentDescription(label).performClick()

    protected fun openRoutine(name: String) {
        waitFor("Mis ejercicios")
        waitFor(name)
        tap(name)
        waitFor("Mis ejercicios", times = 0)
        waitFor("Press de banca")
    }

    protected fun top(text: String) = compose.onNodeWithText(text).getUnclippedBoundsInRoot().top

    protected fun type(name: String) = compose.onNodeWithContentDescription("Nombre").performTextInput(name)

    /** Deja que terminen las lecturas de la base y las animaciones. */
    protected fun settle() = repeat(25) {
        Thread.sleep(8)
        ShadowLooper.idleMainLooper()
        compose.mainClock.advanceTimeBy(50)
    }
}
