package com.example.lemonpieapp.data.repository

import com.example.lemonpieapp.data.dao.RoutineDao
import com.example.lemonpieapp.data.dao.WorkoutDao
import com.example.lemonpieapp.data.entities.Routine
import com.example.lemonpieapp.data.entities.SetRecord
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

    // La función Semilla que poblará la base de datos
    suspend fun seedDatabase() {
        val basicRoutines = listOf(
            Routine(name = "Día de Empuje (Push)"),
            Routine(name = "Día de Tirón (Pull)"),
            Routine(name = "Día de Pierna (Legs)"),
            Routine(name = "Dia de Cardio (Sexo)")
        )

        for (routine in basicRoutines) {
            routineDao.insertRoutine(routine)
        }
    }
}