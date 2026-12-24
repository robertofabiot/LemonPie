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

/** @param lastSets series de la última sesión del ejercicio, en orden. */
fun planExercise(item: RoutineExerciseWithExercise, weights: List<Weight>, lastSets: List<LastSet>) = PlannedExercise(
    item = item,
    weights = weights,
    weight = Squeeze.nextSessionWeight(
        lastSets = lastSets.map { it.record.result },
        targetReps = lastSets.firstOrNull()?.record?.targetReps ?: item.routineExercise.targetReps,
        available = weights,
        wasFirstTime = lastSets.any { it.wasFirstTime }
    )
)
