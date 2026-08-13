package com.example.lemonpieapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.lemonpieapp.data.entities.SetRecord
import com.example.lemonpieapp.data.entities.WorkoutSession

@Dao
@JvmSuppressWildcards
interface WorkoutDao {
    @Insert
    suspend fun insertSession(session: WorkoutSession): Long

    @Insert
    suspend fun insertSetRecord(setRecord: SetRecord): Long

    // Esta es una consulta de preparación para el algoritmo al fallo:
    // Busca todas las series que se hicieron de un ejercicio en una sesión específica.
    @Query("SELECT * FROM set_records WHERE sessionId = :sessionId AND routineExerciseId = :exerciseId")
    suspend fun getSetsForExerciseInSession(sessionId: Int, exerciseId: Int): List<SetRecord>

    @Insert
    suspend fun insertWorkoutSession(session: WorkoutSession): Long
}