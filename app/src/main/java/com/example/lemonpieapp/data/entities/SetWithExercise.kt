package com.example.lemonpieapp.data.entities

import androidx.room.Embedded
import androidx.room.Relation

data class SetWithExercise(
    @Embedded val record: SetRecord,
    @Relation(parentColumn = "exerciseId", entityColumn = "id")
    val exercise: Exercise
)
