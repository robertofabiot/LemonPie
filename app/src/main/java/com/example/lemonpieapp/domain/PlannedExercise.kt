package com.example.lemonpieapp.domain

import com.example.lemonpieapp.data.entities.LastSet
import com.example.lemonpieapp.data.entities.RoutineExerciseWithExercise

/** Un ejercicio de la rutina con lo que toca hacer la próxima vez. */
data class PlannedExercise(
    val item: RoutineExerciseWithExercise,
    /** Los pesos que se pueden elegir, de menor a mayor. Vacío si el ejercicio se hace sin peso. */
    val weights: List<Weight>,
    /** El peso que propone el algoritmo. Null si se hace sin peso o si todavía no hay historial. */
    val weight: Weight?
)

/**
 * @param lastSets series de la última sesión del ejercicio, en orden. Si se hizo con pesos marcados
 * y también con placas, trae la última de cada una: solo sirve la que se mide como [weights].
 */
fun planExercise(item: RoutineExerciseWithExercise, weights: List<Weight>, lastSets: List<LastSet>): PlannedExercise {
    val comparable = lastSets.filter { weights.areComparableTo(it.record.result.weight) }
    return PlannedExercise(
        item = item,
        weights = weights,
        weight = Squeeze.nextSessionWeight(
            lastSets = comparable.map { it.record.result },
            targetReps = comparable.firstOrNull()?.record?.targetReps ?: item.routineExercise.targetReps,
            available = weights,
            wasFirstTime = comparable.any { it.wasFirstTime }
        )
    )
}

/** Los pesos de un equipo se miden todos igual, así que alcanza con mirar uno. */
fun List<Weight>.areComparableTo(weight: Weight): Boolean = firstOrNull()?.isComparableTo(weight) ?: false
