package com.example.lemonpieapp.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.lemonpieapp.data.entities.EquipmentType
import com.example.lemonpieapp.data.entities.Exercise
import com.example.lemonpieapp.data.entities.Routine
import com.example.lemonpieapp.data.entities.RoutineExercise
import com.example.lemonpieapp.data.entities.RoutineExerciseWithExercise

@Dao
@JvmSuppressWildcards
interface RoutineDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: Routine): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEquipmentType(equipmentType: EquipmentType): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: Exercise): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineExercise(routineExercise: RoutineExercise): Long

    @Query("SELECT * FROM equipment_types")
    fun getAllEquipmentTypes(): kotlinx.coroutines.flow.Flow<List<EquipmentType>>

    @Query("SELECT * FROM routines")
    suspend fun getAllRoutines(): List<Routine>

    @Query("SELECT * FROM routines WHERE id = :routineId")
    suspend fun getRoutineById(routineId: Int): Routine?

    @Query("SELECT * FROM routine_exercises WHERE routineId = :routineId")
    suspend fun getExercisesForRoutine(routineId: Int): List<RoutineExercise>

    @Transaction
    @Query("SELECT * FROM routine_exercises WHERE routineId = :routineId ORDER BY orderIndex ASC")
    suspend fun getExercisesWithDetailsForRoutine(routineId: Int): List<RoutineExerciseWithExercise>

    @Delete
    suspend fun deleteRoutine(routine: Routine): Int
}