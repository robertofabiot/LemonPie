package com.example.lemonpieapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.lemonpieapp.data.Backup
import com.example.lemonpieapp.data.entities.EquipmentType
import com.example.lemonpieapp.data.entities.Exercise
import com.example.lemonpieapp.data.entities.GymProfile
import com.example.lemonpieapp.data.entities.Inventory
import com.example.lemonpieapp.data.entities.Routine
import com.example.lemonpieapp.data.entities.RoutineExercise
import com.example.lemonpieapp.data.entities.SetRecord
import com.example.lemonpieapp.data.entities.WorkoutSession

/** Lee y reemplaza la base entera. Una tabla nueva también tiene que agregarse acá y en [Backup]. */
@Dao
@JvmSuppressWildcards
interface BackupDao {
    @Query("SELECT * FROM equipment_types") suspend fun equipmentTypes(): List<EquipmentType>
    @Query("SELECT * FROM gym_profiles") suspend fun gyms(): List<GymProfile>
    @Query("SELECT * FROM inventory") suspend fun inventory(): List<Inventory>
    @Query("SELECT * FROM exercises") suspend fun exercises(): List<Exercise>
    @Query("SELECT * FROM routines") suspend fun routines(): List<Routine>
    @Query("SELECT * FROM routine_exercises") suspend fun routineExercises(): List<RoutineExercise>
    @Query("SELECT * FROM workout_sessions") suspend fun sessions(): List<WorkoutSession>
    @Query("SELECT * FROM set_records") suspend fun sets(): List<SetRecord>

    @Transaction
    suspend fun read(version: Int, createdAt: Long, restSeconds: Int) = Backup(
        version, createdAt, restSeconds,
        equipmentTypes(), gyms(), inventory(), exercises(), routines(), routineExercises(), sessions(), sets()
    )

    // El inventario, los ejercicios de cada rutina y las series se borran en cascada.
    @Query("DELETE FROM workout_sessions") suspend fun deleteSessions(): Int
    @Query("DELETE FROM routines") suspend fun deleteRoutines(): Int
    @Query("DELETE FROM exercises") suspend fun deleteExercises(): Int
    @Query("DELETE FROM gym_profiles") suspend fun deleteGyms(): Int
    @Query("DELETE FROM equipment_types") suspend fun deleteEquipmentTypes(): Int

    @Insert suspend fun insertEquipmentTypes(rows: List<EquipmentType>): List<Long>
    @Insert suspend fun insertGyms(rows: List<GymProfile>): List<Long>
    @Insert suspend fun insertInventory(rows: List<Inventory>): List<Long>
    @Insert suspend fun insertExercises(rows: List<Exercise>): List<Long>
    @Insert suspend fun insertRoutines(rows: List<Routine>): List<Long>
    @Insert suspend fun insertRoutineExercises(rows: List<RoutineExercise>): List<Long>
    @Insert suspend fun insertSessions(rows: List<WorkoutSession>): List<Long>
    @Insert suspend fun insertSets(rows: List<SetRecord>): List<Long>

    /** Si algo no encaja, como una serie de un ejercicio que no está, falla y la base queda como estaba. */
    @Transaction
    suspend fun replaceAll(backup: Backup) {
        deleteSessions()
        deleteRoutines()
        deleteExercises()
        deleteGyms()
        deleteEquipmentTypes()
        insertEquipmentTypes(backup.equipmentTypes)
        insertGyms(backup.gyms)
        insertInventory(backup.inventory)
        insertExercises(backup.exercises)
        insertRoutines(backup.routines)
        insertRoutineExercises(backup.routineExercises)
        insertSessions(backup.sessions)
        insertSets(backup.sets)
    }
}
