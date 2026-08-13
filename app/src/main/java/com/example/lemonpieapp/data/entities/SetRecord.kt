package com.example.lemonpieapp.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "set_records",
    foreignKeys = [
        ForeignKey(entity = WorkoutSession::class, parentColumns = ["id"], childColumns = ["sessionId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = RoutineExercise::class, parentColumns = ["id"], childColumns = ["routineExerciseId"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [Index(value = ["sessionId"]), Index(value = ["routineExerciseId"])]
)
data class SetRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sessionId: Int,
    val routineExerciseId: Int,
    val setNumber: Int,
    val weightUsed: Double,
    val repsCompleted: Int,
    val hitFailure: Boolean
)