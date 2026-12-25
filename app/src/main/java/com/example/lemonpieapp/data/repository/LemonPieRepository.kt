package com.example.lemonpieapp.data.repository

import com.example.lemonpieapp.data.dao.InventoryDao
import com.example.lemonpieapp.data.dao.RoutineDao
import com.example.lemonpieapp.data.dao.WorkoutDao
import com.example.lemonpieapp.data.entities.EquipmentType
import com.example.lemonpieapp.data.entities.Exercise
import com.example.lemonpieapp.data.entities.GymProfile
import com.example.lemonpieapp.data.entities.Inventory
import com.example.lemonpieapp.data.entities.LoadType
import com.example.lemonpieapp.data.entities.PastWorkout
import com.example.lemonpieapp.data.entities.Routine
import com.example.lemonpieapp.data.entities.RoutineExercise
import com.example.lemonpieapp.data.entities.RoutineExerciseWithExercise
import com.example.lemonpieapp.data.entities.SetRecord
import com.example.lemonpieapp.data.entities.SetWithExercise
import com.example.lemonpieapp.data.entities.UnitSystem
import com.example.lemonpieapp.data.entities.WeightUnit
import com.example.lemonpieapp.data.entities.WorkoutSession
import com.example.lemonpieapp.domain.MAX_STACK
import com.example.lemonpieapp.domain.PlannedExercise
import com.example.lemonpieapp.domain.Squeeze
import com.example.lemonpieapp.domain.WeekDay
import com.example.lemonpieapp.domain.Weight
import com.example.lemonpieapp.domain.availableWeights
import com.example.lemonpieapp.domain.genericWeights
import com.example.lemonpieapp.domain.planExercise
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class LemonPieRepository @Inject constructor(
    private val routineDao: RoutineDao,
    private val workoutDao: WorkoutDao,
    private val inventoryDao: InventoryDao
) {
    // --- Rutinas ---
    val routines: Flow<List<Routine>> = routineDao.getActiveRoutines()

    /** Crea la rutina y devuelve su id. */
    suspend fun createNewRoutine(name: String): Int = routineDao.insertRoutine(Routine(name = name)).toInt()

    suspend fun renameRoutine(routineId: Int, name: String) {
        routineDao.renameRoutine(routineId, name)
    }

    /** Agrega el día si no estaba y lo quita si estaba. */
    suspend fun toggleWeekDay(routineId: Int, day: WeekDay) {
        routineDao.toggleWeekDay(routineId, day.bit)
    }

    /** Borra la rutina, o la archiva si ya tiene entrenamientos. */
    suspend fun removeRoutine(routine: Routine) = routineDao.removeRoutine(routine.id)

    fun getExercisesWithDetailsForRoutine(routineId: Int): Flow<List<RoutineExerciseWithExercise>> =
        routineDao.getExercisesWithDetailsForRoutine(routineId)

    suspend fun addExerciseToRoutine(routineId: Int, exerciseId: Int) =
        routineDao.addExercise(routineId, exerciseId, DEFAULT_SETS, DEFAULT_REPS)

    suspend fun removeFromRoutine(routineExercise: RoutineExercise) {
        routineDao.deleteRoutineExercise(routineExercise)
    }

    /** Devuelve un ejercicio recién quitado a su lugar, con sus series y repeticiones. */
    suspend fun restoreToRoutine(routineExercise: RoutineExercise) {
        routineDao.insertRoutineExercise(routineExercise)
    }

    suspend fun changeTargetSets(routineExerciseId: Int, change: Int) {
        routineDao.changeTargetSets(routineExerciseId, change, MAX_SETS)
    }

    suspend fun changeTargetReps(routineExerciseId: Int, change: Int) {
        routineDao.changeTargetReps(routineExerciseId, change, MAX_REPS)
    }

    suspend fun reorderExercises(routineExerciseIds: List<Int>) = routineDao.reorderExercises(routineExerciseIds)

    // --- Ejercicios ---
    val exercises: Flow<List<Exercise>> = routineDao.getActiveExercises()

    /** Crea el ejercicio y devuelve su id. */
    suspend fun createExercise(name: String, equipmentTypeId: Int, isUnilateral: Boolean): Int =
        routineDao.insertExercise(Exercise(name = name, equipmentTypeId = equipmentTypeId, isUnilateral = isUnilateral)).toInt()

    suspend fun renameExercise(exerciseId: Int, name: String) {
        routineDao.renameExercise(exerciseId, name)
    }

    suspend fun setExerciseEquipment(exerciseId: Int, equipmentTypeId: Int) {
        routineDao.setExerciseEquipment(exerciseId, equipmentTypeId)
    }

    suspend fun setExerciseUnilateral(exerciseId: Int, isUnilateral: Boolean) {
        routineDao.setExerciseUnilateral(exerciseId, isUnilateral)
    }

    /** Lo quita de las rutinas y lo borra, o lo archiva si ya tiene series. */
    suspend fun removeExercise(exerciseId: Int) = routineDao.removeExercise(exerciseId)

    // --- Entrenamiento ---
    /**
     * Los ejercicios de la rutina, en orden, con el peso que toca en el gimnasio en uso.
     *
     * @param openSession la que está en curso. No cuenta como historial: el peso sale de la anterior.
     */
    fun getPlan(routineId: Int, openSession: WorkoutSession? = null): Flow<List<PlannedExercise>> = combine(
        routineDao.getExercisesWithDetailsForRoutine(routineId),
        workoutDao.getLastSets(routineId, openSession?.id ?: 0),
        activeWeights
    ) { exercises, lastSets, weights ->
        val setsByExercise = lastSets.groupBy { it.record.exerciseId }
        exercises.map { planExercise(it, weights[it.exercise.equipmentTypeId].orEmpty(), setsByExercise[it.exercise.id].orEmpty()) }
    }.flowOn(Dispatchers.Default)

    /** Los pesos que se pueden armar en el gimnasio en uso, por tipo de equipo. */
    @OptIn(ExperimentalCoroutinesApi::class)
    private val activeWeights: Flow<Map<Int, List<Weight>>> =
        inventoryDao.observeActiveGymProfile().distinctUntilChanged().flatMapLatest { gym ->
            val inventory = if (gym == null) flowOf(emptyList()) else inventoryDao.getInventoryForProfile(gym.id)
            combine(inventory, routineDao.getAllEquipmentTypes()) { items, types ->
                val byType = items.groupBy({ it.equipmentTypeId }, { Weight(it.weightValue, it.unit) })
                val plates = types.filter { it.loadType == LoadType.PLATES }.flatMap { byType[it.id].orEmpty() }
                types.filter { it.loadType != LoadType.BODYWEIGHT }.associate { type ->
                    type.id to availableWeights(type.loadType, byType[type.id].orEmpty(), plates)
                        .ifEmpty { genericWeights(if (gym?.unitSystem == UnitSystem.LB) WeightUnit.LB else WeightUnit.KG) }
                }
            }
        }

    /** Los pesos de un equipo que se pueden armar en el gimnasio en uso. Vacío si es sin peso. */
    suspend fun getWeights(equipmentTypeId: Int): List<Weight> =
        activeWeights.flowOn(Dispatchers.Default).first()[equipmentTypeId].orEmpty()

    fun getSessionsSince(since: Long): Flow<List<WorkoutSession>> = workoutDao.getSessionsSince(since)

    suspend fun getSets(session: WorkoutSession): List<SetRecord> = workoutDao.getSets(session.id)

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

    /** Guarda la serie y la devuelve con su id, para poder corregirla después. */
    suspend fun insertSetRecord(setRecord: SetRecord): SetRecord =
        setRecord.copy(id = workoutDao.insertSetRecord(setRecord).toInt())

    suspend fun updateSetRecord(setRecord: SetRecord) {
        workoutDao.updateSetRecord(setRecord)
    }

    /**
     * Un ejercicio sin peso progresa en repeticiones: deja en la rutina el objetivo para la próxima
     * vez. Se calcula con todas las series de la sesión, así que corregir una también lo corrige.
     */
    suspend fun progressTargetReps(routineId: Int, sets: List<SetRecord>) {
        val reps = nextTargetReps(sets) ?: return
        routineDao.setTargetReps(routineId, sets.first().exerciseId, reps)
    }

    private fun nextTargetReps(sets: List<SetRecord>): Int? {
        val target = sets.firstOrNull()?.targetReps ?: return null
        return Squeeze.nextTargetReps(sets.map { it.repsCompleted }, target)?.coerceAtMost(MAX_REPS)
    }

    // --- Historial ---
    val pastWorkouts: Flow<List<PastWorkout>> = workoutDao.getPastWorkouts()

    fun getSetsWithExercise(sessionId: Int): Flow<List<SetWithExercise>> = workoutDao.getSetsWithExercise(sessionId)

    suspend fun getSetWithExercise(setId: Int): SetWithExercise? = workoutDao.getSetWithExercise(setId)

    suspend fun correctSet(set: SetRecord) = changeHistory(set) { workoutDao.updateSetRecord(set) }

    /** Borra la serie y, si era la única, también el entrenamiento. */
    suspend fun deleteSet(set: SetRecord) = changeHistory(set) {
        workoutDao.deleteSetRecord(set)
        workoutDao.deleteSessionIfEmpty(set.sessionId)
    }

    /**
     * El próximo peso sale siempre del historial, pero el objetivo de un ejercicio sin peso quedó
     * guardado en la rutina: al cambiar una serie hay que calcularlo de nuevo.
     */
    private suspend fun changeHistory(set: SetRecord, change: suspend () -> Unit) = workoutDao.inTransaction {
        val before = nextTargetReps(workoutDao.getSetsForExerciseInSession(set.sessionId, set.exerciseId))
        change()
        if (before != null && set.weightUsed == 0.0) {
            val after = nextTargetReps(workoutDao.getSetsForExerciseInSession(set.sessionId, set.exerciseId)) ?: set.targetReps
            routineDao.correctTargetReps(set.sessionId, set.exerciseId, before, after)
        }
    }

    // --- Gimnasios e inventario ---
    fun getAllGymProfiles(): Flow<List<GymProfile>> = inventoryDao.getAllGymProfiles()

    suspend fun createGymProfile(name: String, unitSystem: UnitSystem) =
        inventoryDao.createProfile(GymProfile(name = name, unitSystem = unitSystem))

    suspend fun setActiveProfile(profileId: Int) {
        inventoryDao.setActiveProfile(profileId)
    }

    suspend fun renameGymProfile(profileId: Int, name: String) {
        inventoryDao.renameProfile(profileId, name)
    }

    suspend fun setUnitSystem(profileId: Int, unitSystem: UnitSystem) {
        inventoryDao.setUnitSystem(profileId, unitSystem)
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
    val equipmentTypes: Flow<List<EquipmentType>> = routineDao.getActiveEquipmentTypes()

    /** Crea el equipo y devuelve su id. */
    suspend fun addEquipmentType(name: String, loadType: LoadType): Int =
        routineDao.insertEquipmentType(EquipmentType(name = name, loadType = loadType)).toInt()

    suspend fun renameEquipmentType(equipmentTypeId: Int, name: String) {
        routineDao.renameEquipmentType(equipmentTypeId, name)
    }

    suspend fun setLoadType(equipmentTypeId: Int, loadType: LoadType) {
        routineDao.setLoadType(equipmentTypeId, loadType)
    }

    /**
     * En ese gimnasio, el equipo pasa a contarse por placas. Los pesos marcados que tenía no se borran,
     * así que con [stopCountingStack] vuelven.
     */
    suspend fun countStack(gymProfileId: Int, equipmentTypeId: Int) = workoutDao.inTransaction {
        routineDao.setLoadType(equipmentTypeId, LoadType.DIRECT)
        inventoryDao.deleteStack(gymProfileId, equipmentTypeId)
        inventoryDao.insertInventory(
            Inventory(gymProfileId = gymProfileId, equipmentTypeId = equipmentTypeId, weightValue = DEFAULT_STACK, unit = WeightUnit.STACK)
        )
    }

    suspend fun stopCountingStack(gymProfileId: Int, equipmentTypeId: Int, loadType: LoadType) = workoutDao.inTransaction {
        inventoryDao.deleteStack(gymProfileId, equipmentTypeId)
        routineDao.setLoadType(equipmentTypeId, loadType)
    }

    suspend fun changeStack(gymProfileId: Int, equipmentTypeId: Int, change: Int) {
        inventoryDao.changeStack(gymProfileId, equipmentTypeId, change, MAX_STACK)
    }

    /** Lo borra con sus pesos, salvo que se use en algún ejercicio. */
    suspend fun removeEquipmentType(equipmentTypeId: Int) = routineDao.removeEquipmentType(equipmentTypeId)

    private companion object {
        const val DEFAULT_SETS = 3
        const val DEFAULT_REPS = 10
        const val MAX_SETS = 20
        const val MAX_REPS = 100
        const val DEFAULT_STACK = 15.0
    }
}
