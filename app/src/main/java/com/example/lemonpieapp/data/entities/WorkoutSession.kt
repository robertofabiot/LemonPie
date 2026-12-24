package com.example.lemonpieapp.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "workout_sessions",
    foreignKeys = [
        ForeignKey(entity = Routine::class, parentColumns = ["id"], childColumns = ["routineId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = GymProfile::class, parentColumns = ["id"], childColumns = ["gymProfileId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [Index(value = ["routineId"]), Index(value = ["gymProfileId"])]
)
data class WorkoutSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val routineId: Int,
    /** Gimnasio donde se entrenó. Queda en null si ese gimnasio se borra. */
    val gymProfileId: Int?,
    val startedAt: Long,
    /** Null mientras la sesión sigue abierta. */
    val finishedAt: Long? = null
)
