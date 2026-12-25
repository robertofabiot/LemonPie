package com.example.lemonpieapp.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

/**
 * Una serie hecha. Apunta al ejercicio y no a su lugar en la rutina, y copia el objetivo
 * de ese momento, para que editar la rutina no altere el historial.
 */
@Serializable
@Entity(
    tableName = "set_records",
    foreignKeys = [
        ForeignKey(entity = WorkoutSession::class, parentColumns = ["id"], childColumns = ["sessionId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Exercise::class, parentColumns = ["id"], childColumns = ["exerciseId"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [Index(value = ["sessionId"]), Index(value = ["exerciseId"])]
)
data class SetRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sessionId: Int,
    val exerciseId: Int,
    val setNumber: Int,
    val targetReps: Int,
    /** Peso total con barra, el de una sola con mancuernas, cuántas placas o 0 en ejercicios sin peso. */
    val weightUsed: Double,
    val unit: WeightUnit,
    val repsCompleted: Int,
    /** Repeticiones en reserva: 0, 1, 2 o 3, donde 3 significa 3 o más. */
    val rir: Int
)
