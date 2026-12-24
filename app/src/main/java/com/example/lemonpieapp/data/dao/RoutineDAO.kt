package com.example.lemonpieapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.lemonpieapp.data.entities.EquipmentType
import com.example.lemonpieapp.data.entities.Exercise
import com.example.lemonpieapp.data.entities.Routine
import com.example.lemonpieapp.data.entities.RoutineExercise
import com.example.lemonpieapp.data.entities.RoutineExerciseWithExercise
import kotlinx.coroutines.flow.Flow

@Dao
@JvmSuppressWildcards
interface RoutineDao {
    @Insert
    suspend fun insertRoutine(routine: Routine): Long

    @Insert
    suspend fun insertEquipmentType(equipmentType: EquipmentType): Long

    @Insert
    suspend fun insertExercise(exercise: Exercise): Long

    @Insert
    suspend fun insertRoutineExercise(routineExercise: RoutineExercise): Long

    @Query("SELECT * FROM equipment_types")
    fun getAllEquipmentTypes(): Flow<List<EquipmentType>>

    @Query("SELECT * FROM routines WHERE isArchived = 0")
    suspend fun getActiveRoutines(): List<Routine>

    @Query("SELECT * FROM routines WHERE id = :routineId")
    suspend fun getRoutineById(routineId: Int): Routine?

    @Transaction
    @Query("SELECT * FROM routine_exercises WHERE routineId = :routineId ORDER BY orderIndex ASC")
    suspend fun getExercisesWithDetailsForRoutine(routineId: Int): List<RoutineExerciseWithExercise>

    @Query("DELETE FROM workout_sessions WHERE routineId = :routineId AND id NOT IN (SELECT sessionId FROM set_records)")
    suspend fun deleteEmptySessions(routineId: Int): Int

    @Query("SELECT COUNT(*) FROM workout_sessions WHERE routineId = :routineId")
    suspend fun countSessions(routineId: Int): Int

    @Query("UPDATE routines SET isArchived = 1 WHERE id = :routineId")
    suspend fun archiveRoutine(routineId: Int): Int

    @Query("DELETE FROM routines WHERE id = :routineId")
    suspend fun deleteRoutineRow(routineId: Int): Int

    /** Borra la rutina, o la archiva si tiene series registradas para no perder el historial. */
    @Transaction
    suspend fun removeRoutine(routineId: Int) {
        deleteEmptySessions(routineId)
        if (countSessions(routineId) > 0) archiveRoutine(routineId) else deleteRoutineRow(routineId)
    }
}
