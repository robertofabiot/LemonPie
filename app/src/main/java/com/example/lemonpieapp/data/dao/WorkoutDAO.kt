package com.example.lemonpieapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.lemonpieapp.data.entities.SetRecord
import com.example.lemonpieapp.data.entities.WorkoutSession

@Dao
@JvmSuppressWildcards
interface WorkoutDao {
    @Insert
    suspend fun insertSession(session: WorkoutSession): Long

    @Query("UPDATE workout_sessions SET finishedAt = :finishedAt WHERE id = :sessionId")
    suspend fun finishSession(sessionId: Int, finishedAt: Long): Int

    @Insert
    suspend fun insertSetRecord(setRecord: SetRecord): Long

    @Update
    suspend fun updateSetRecord(setRecord: SetRecord): Int

    @Query("SELECT * FROM set_records WHERE sessionId = :sessionId AND exerciseId = :exerciseId ORDER BY setNumber")
    suspend fun getSetsForExerciseInSession(sessionId: Int, exerciseId: Int): List<SetRecord>
}
