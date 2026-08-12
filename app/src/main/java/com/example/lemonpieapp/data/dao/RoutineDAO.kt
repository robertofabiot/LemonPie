package com.example.lemonpieapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.lemonpieapp.data.entities.Routine

@Dao
@JvmSuppressWildcards
interface RoutineDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: Routine): Long

    @Query("SELECT * FROM routines")
    suspend fun getAllRoutines(): List<Routine>

    @Query("SELECT * FROM routines WHERE id = :routineId")
    suspend fun getRoutineById(routineId: Int): Routine?
}