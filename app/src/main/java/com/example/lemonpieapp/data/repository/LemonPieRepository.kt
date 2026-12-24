package com.example.lemonpieapp.data.repository

import com.example.lemonpieapp.data.dao.InventoryDao
import com.example.lemonpieapp.data.dao.RoutineDao
import com.example.lemonpieapp.data.dao.WorkoutDao
import com.example.lemonpieapp.data.entities.EquipmentType
import com.example.lemonpieapp.data.entities.GymProfile
import com.example.lemonpieapp.data.entities.Inventory
import com.example.lemonpieapp.data.entities.LoadType
import com.example.lemonpieapp.data.entities.Routine
import com.example.lemonpieapp.data.entities.RoutineExerciseWithExercise
import com.example.lemonpieapp.data.entities.SetRecord
import com.example.lemonpieapp.data.entities.UnitSystem
import com.example.lemonpieapp.data.entities.WorkoutSession
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LemonPieRepository @Inject constructor(
    private val routineDao: RoutineDao,
    private val workoutDao: WorkoutDao,
    private val inventoryDao: InventoryDao
) {
    // --- Rutinas ---
    suspend fun getRoutines(): List<Routine> = routineDao.getActiveRoutines()

    suspend fun createNewRoutine(name: String) {
        routineDao.insertRoutine(Routine(name = name))
    }

    /** Borra la rutina, o la archiva si ya tiene entrenamientos. */
    suspend fun removeRoutine(routine: Routine) = routineDao.removeRoutine(routine.id)

    suspend fun getExercisesWithDetailsForRoutine(routineId: Int): List<RoutineExerciseWithExercise> =
        routineDao.getExercisesWithDetailsForRoutine(routineId)

    // --- Entrenamiento ---
    suspend fun createWorkoutSession(routineId: Int): Int {
        val session = WorkoutSession(
            routineId = routineId,
            gymProfileId = inventoryDao.getActiveGymProfile()?.id,
            startedAt = System.currentTimeMillis()
        )
        return workoutDao.insertSession(session).toInt()
    }

    suspend fun finishWorkoutSession(sessionId: Int) {
        workoutDao.finishSession(sessionId, System.currentTimeMillis())
    }

    suspend fun insertSetRecord(setRecord: SetRecord) {
        workoutDao.insertSetRecord(setRecord)
    }

    // --- Gimnasios e inventario ---
    fun getAllGymProfiles(): Flow<List<GymProfile>> = inventoryDao.getAllGymProfiles()

    suspend fun createGymProfile(name: String, unitSystem: UnitSystem) =
        inventoryDao.createProfile(GymProfile(name = name, unitSystem = unitSystem))

    suspend fun setActiveProfile(profileId: Int) {
        inventoryDao.setActiveProfile(profileId)
    }

    suspend fun deleteGymProfile(profile: GymProfile) = inventoryDao.deleteProfile(profile)

    fun getInventoryForProfile(gymProfileId: Int): Flow<List<Inventory>> =
        inventoryDao.getInventoryForProfile(gymProfileId)

    suspend fun addInventory(inventory: Inventory) {
        inventoryDao.insertInventory(inventory)
    }

    suspend fun deleteInventory(inventory: Inventory) {
        inventoryDao.deleteInventory(inventory)
    }

    // --- Categorías de equipo ---
    val equipmentTypes: Flow<List<EquipmentType>> = routineDao.getAllEquipmentTypes()

    suspend fun addEquipmentType(name: String, loadType: LoadType) {
        routineDao.insertEquipmentType(EquipmentType(name = name, loadType = loadType))
    }
}
