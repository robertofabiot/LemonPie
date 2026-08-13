package com.example.lemonpieapp.data.repository

import com.example.lemonpieapp.data.dao.RoutineDao
import com.example.lemonpieapp.data.dao.WorkoutDao
import com.example.lemonpieapp.data.entities.EquipmentType
import com.example.lemonpieapp.data.entities.Exercise
import com.example.lemonpieapp.data.entities.Routine
import com.example.lemonpieapp.data.entities.RoutineExercise
import com.example.lemonpieapp.data.entities.RoutineExerciseWithExercise
import com.example.lemonpieapp.data.entities.SetRecord
import com.example.lemonpieapp.data.entities.WorkoutSession
import javax.inject.Inject

class LemonPieRepository @Inject constructor(
    private val routineDao: RoutineDao,
    private val workoutDao: WorkoutDao
) {
    suspend fun insertSetRecord(setRecord: SetRecord) {
        workoutDao.insertSetRecord(setRecord)
    }

    suspend fun getAllRoutines(): List<Routine> {
        return routineDao.getAllRoutines()
    }

    suspend fun seedDatabase() {
        val equipoBase = EquipmentType(name = "mancuernas", isBilateral = true)
        routineDao.insertEquipmentType(equipoBase)

        // 1. Insertamos las rutinas base
        val pushRoutine = Routine(name = "Día de Empuje (Push)")
        val pullRoutine = Routine(name = "Día de Tirón (Pull)")
        val legsRoutine = Routine(name = "Día de Pierna (Legs)")

        routineDao.insertRoutine(pushRoutine)
        routineDao.insertRoutine(pullRoutine)
        routineDao.insertRoutine(legsRoutine)

        // 2. Insertamos los Ejercicios base asignándoles el equipmentTypeId = 1
        val ejerciciosBase = listOf(
            Exercise(name = "Press de Banca", equipmentTypeId = 1),
            Exercise(name = "Press Militar", equipmentTypeId = 1),
            Exercise(name = "Extensiones Tríceps", equipmentTypeId = 1)
        )

        ejerciciosBase.forEach {
            routineDao.insertExercise(it)
        }

        // 3. Sembramos la relación agregando los parámetros requeridos
        val pushExercises = listOf(
            RoutineExercise(routineId = 1, exerciseId = 1, targetSets = 4, targetReps = 10, orderIndex = 1),
            RoutineExercise(routineId = 1, exerciseId = 2, targetSets = 3, targetReps = 12, orderIndex = 2),
            RoutineExercise(routineId = 1, exerciseId = 3, targetSets = 3, targetReps = 15, orderIndex = 3)
        )

        // 4. Guardamos la relación en la base de datos
        pushExercises.forEach {
            routineDao.insertRoutineExercise(it)
        }
    }

    suspend fun createWorkoutSession(routineId: Int): Int {
        val newSession = WorkoutSession(
            routineId = routineId,
            date = System.currentTimeMillis()
        )
        return workoutDao.insertWorkoutSession(newSession).toInt()
    }

    suspend fun getExercisesForRoutine(routineId: Int): List<RoutineExercise> {
        return routineDao.getExercisesForRoutine(routineId)
    }

    suspend fun getExercisesWithDetailsForRoutine(routineId: Int): List<RoutineExerciseWithExercise> {
        return routineDao.getExercisesWithDetailsForRoutine(routineId)
    }

    suspend fun deleteRoutine(routine: Routine) {
        routineDao.deleteRoutine(routine)
    }

    suspend fun createNewRoutine(name: String) {
        routineDao.insertRoutine(Routine(name = name))
    }
}