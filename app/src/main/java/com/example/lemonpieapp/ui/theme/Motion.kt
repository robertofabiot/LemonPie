package com.example.lemonpieapp.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

/**
 * Tiempos y curvas de toda la app. Compose los acorta o los quita solo cuando el teléfono
 * tiene las animaciones reducidas.
 */
object Motion {
    const val QUICK = 160
    const val PAGE = 380
    const val REVEAL = 560

    /** Arranca rápido y frena suave. */
    val Ease = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    fun <T> quick(): FiniteAnimationSpec<T> = tween(QUICK)

    fun <T> page(): FiniteAnimationSpec<T> = tween(PAGE, easing = Ease)

    /** Termina junto con el cambio de página, pero empieza más tarde: lo que entra no se mezcla con lo que sale. */
    fun <T> pageAfter(delayMillis: Int): FiniteAnimationSpec<T> = tween(PAGE - delayMillis, delayMillis, Ease)

    /** Lo que tarda en llegar a su lugar el nombre que viaja de una lista a su pantalla. */
    const val NAME_TRAVEL = 160

    /** Llega y se queda. */
    fun <T> settle(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.9f, stiffness = 420f)

    /** Se pasa un poco y vuelve. */
    fun <T> bounce(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.55f, stiffness = 420f)
}
