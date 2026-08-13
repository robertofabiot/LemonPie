package com.example.lemonpieapp.data.repository

import com.example.lemonpieapp.data.dao.RoutineDao
import com.example.lemonpieapp.data.dao.WorkoutDao
import com.example.lemonpieapp.data.entities.SetRecord
import javax.inject.Inject

// @Inject constructor le dice a Hilt cómo instanciar esta clase automáticamente
class LemonPieRepository @Inject constructor(
    private val routineDao: RoutineDao,
    private val workoutDao: WorkoutDao
) {
    // Función suspendida para que se ejecute de fondo sin trabar la interfaz
    suspend fun insertSetRecord(setRecord: SetRecord) {
        // Llama a la función de tu DAO.
        workoutDao.insertSetRecord(setRecord)
    }
}