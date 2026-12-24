package com.example.lemonpieapp.domain

import com.example.lemonpieapp.data.entities.Exercise
import com.example.lemonpieapp.data.entities.SetRecord
import com.example.lemonpieapp.data.entities.SetWithExercise
import com.example.lemonpieapp.data.entities.WeightUnit
import org.junit.Assert.assertEquals
import org.junit.Test

class WeightBlockTest {

    private var id = 0

    private fun set(exerciseId: Int, number: Int, kg: Double) = SetWithExercise(
        SetRecord(++id, 1, exerciseId, number, targetReps = 10, weightUsed = kg, unit = WeightUnit.KG, repsCompleted = 10, rir = 0),
        Exercise(exerciseId, "Ejercicio $exerciseId", equipmentTypeId = 1)
    )

    @Test
    fun `las series se agrupan por ejercicio y por peso, en el orden en que se hicieron`() {
        // La serie 2 del primer ejercicio se borró y se volvió a hacer al final.
        val sets = listOf(set(1, 1, 60.0), set(1, 3, 55.0), set(2, 1, 0.0), set(1, 4, 60.0), set(1, 2, 60.0))
        val blocks = weightBlocks(sets).map { block -> Triple(block.exercise.id, block.weight?.value, block.sets.map { it.setNumber }) }
        assertEquals(
            listOf(Triple(1, 60.0, listOf(1, 2)), Triple(1, 55.0, listOf(3)), Triple(1, 60.0, listOf(4)), Triple(2, null, listOf(1))),
            blocks
        )
        assertEquals(listOf(true, false, false, true), weightBlocks(sets).map { it.isFirst })
    }
}
