package com.example.lemonpieapp.domain

import com.example.lemonpieapp.data.entities.SetRecord
import kotlin.math.abs

/** Lo que se anotó al terminar una serie. */
data class SetResult(val weight: Weight, val reps: Int, val rir: Int)

val SetRecord.result: SetResult get() = SetResult(Weight(weightUsed, unit), repsCompleted, rir)

/**
 * El algoritmo de LemonPie: decide el próximo peso a partir de lo que se hizo la última vez.
 * Las reglas y sus ejemplos están en `Docs/LemonPieAlgorithm.md`.
 */
object Squeeze {
    private const val INCREASE_WITH_MARGIN = 1.05
    private const val INCREASE_AT_LIMIT = 1.025
    private const val DECREASE = 0.90

    /** Repeticiones por debajo del objetivo, en promedio, que todavía mantienen el peso. */
    private const val TOLERATED_MISSING_REPS = 2

    /** Con kg y lb mezclados, dos pesos a menos de una libra (20 kg y 45 lb) son el mismo. Una placa es siempre más. */
    private const val SMALLEST_STEP_KG = KG_PER_LB

    private const val EPSILON = 1e-6

    /**
     * Peso para la próxima sesión, o null si no hay historial o no hay pesos disponibles.
     *
     * @param lastSets series del ejercicio en la última sesión, en orden.
     * @param targetReps objetivo que tenían esas series.
     * @param available pesos del gimnasio activo, de menor a mayor y comparables con los de [lastSets].
     * @param wasFirstTime si en esa sesión se hizo el ejercicio por primera vez.
     */
    fun nextSessionWeight(
        lastSets: List<SetResult>,
        targetReps: Int,
        available: List<Weight>,
        wasFirstTime: Boolean = false
    ): Weight? {
        if (lastSets.isEmpty() || available.isEmpty()) return null

        // Si el peso cambió a mitad de la sesión, solo cuentan las series con el peso inicial.
        // La primera vez es al revés: se estaba buscando el peso, y el bueno es el último.
        val current = (if (wasFirstTime) lastSets.last() else lastSets.first()).weight
        val sets = lastSets.filter { abs(it.weight.load - current.load) < EPSILON }
        val hadMargin = sets.any { it.rir > 0 }
        // Se compara la suma en lugar del promedio para no depender de decimales.
        val missingReps = targetReps * sets.size - sets.sumOf { it.reps }

        return when {
            missingReps <= 0 ->
                available.atLeast(current.load * if (hadMargin) INCREASE_WITH_MARGIN else INCREASE_AT_LIMIT)
            missingReps <= TOLERATED_MISSING_REPS * sets.size || hadMargin -> available.closestTo(current.load)
            else -> available.atMost(current.load * DECREASE)
        }
    }

    /** Hizo menos de la mitad del objetivo. */
    fun isFailedSet(reps: Int, targetReps: Int): Boolean = reps * 2 < targetReps

    /** Peso para la siguiente serie de la misma sesión: solo baja después de una serie fallida. */
    fun nextSetWeight(lastSet: SetResult, targetReps: Int, available: List<Weight>): Weight {
        if (!isFailedSet(lastSet.reps, targetReps)) return lastSet.weight
        return available.lastOrNull { it.load <= lastSet.weight.load - SMALLEST_STEP_KG + EPSILON } ?: lastSet.weight
    }

    /** Objetivo para la próxima sesión de un ejercicio sin peso, o null si no hay historial. */
    fun nextTargetReps(lastReps: List<Int>, targetReps: Int): Int? = when {
        lastReps.isEmpty() -> null
        lastReps.sum() >= targetReps * lastReps.size -> targetReps + 1
        else -> targetReps
    }

    private fun List<Weight>.atLeast(kg: Double) = firstOrNull { it.load >= kg - EPSILON } ?: last()

    private fun List<Weight>.atMost(kg: Double) = lastOrNull { it.load <= kg + EPSILON } ?: first()

    /** En un empate gana el menor, porque la lista va de menor a mayor. */
    private fun List<Weight>.closestTo(kg: Double) = minBy { abs(it.load - kg) }
}
