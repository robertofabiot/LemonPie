package com.example.lemonpieapp.domain

import com.example.lemonpieapp.data.entities.Exercise
import com.example.lemonpieapp.data.entities.SetRecord
import com.example.lemonpieapp.data.entities.SetWithExercise

/** Series seguidas de un ejercicio hechas con el mismo peso. */
data class WeightBlock(
    val exercise: Exercise,
    /** Null si se hicieron sin peso. */
    val weight: Weight?,
    val sets: List<SetRecord>,
    /** Si son las primeras del ejercicio. Hay más de un bloque cuando el peso cambió a mitad de camino. */
    val isFirst: Boolean
)

/** Las series de un entrenamiento, por ejercicio y en el orden en que se hicieron. */
fun weightBlocks(sets: List<SetWithExercise>): List<WeightBlock> = sets.groupBy { it.exercise }.flatMap { (exercise, done) ->
    val blocks = mutableListOf<MutableList<SetRecord>>()
    done.map { it.record }.sortedBy { it.setNumber }.forEach { set ->
        if (blocks.lastOrNull()?.last()?.result?.weight == set.result.weight) blocks.last() += set else blocks += mutableListOf(set)
    }
    blocks.mapIndexed { index, block ->
        WeightBlock(exercise, block.first().result.weight.takeIf { it.value > 0 }, block, isFirst = index == 0)
    }
}
