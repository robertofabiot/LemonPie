package com.example.lemonpieapp.data.entities

import androidx.room.Embedded
import androidx.room.Relation

data class RoutineExerciseWithExercise(
    @Embedded val routineExercise: RoutineExercise,
    @Relation(
        parentColumn = "exerciseId",
        entityColumn = "id"
    )
    val exercise: Exercise
)