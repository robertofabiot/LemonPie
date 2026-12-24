package com.example.lemonpieapp.data

import com.example.lemonpieapp.data.entities.EquipmentType
import com.example.lemonpieapp.data.entities.Exercise
import com.example.lemonpieapp.data.entities.GymProfile
import com.example.lemonpieapp.data.entities.Inventory
import com.example.lemonpieapp.data.entities.Routine
import com.example.lemonpieapp.data.entities.RoutineExercise
import com.example.lemonpieapp.data.entities.SetRecord
import com.example.lemonpieapp.data.entities.WorkoutSession
import kotlinx.serialization.Serializable

/** Todo lo que guarda la app, tal como va en el archivo de respaldo. */
@Serializable
data class Backup(
    /** La versión de la base de la que salió. */
    val version: Int,
    val createdAt: Long,
    val restSeconds: Int,
    val equipmentTypes: List<EquipmentType>,
    val gyms: List<GymProfile>,
    val inventory: List<Inventory>,
    val exercises: List<Exercise>,
    val routines: List<Routine>,
    val routineExercises: List<RoutineExercise>,
    val sessions: List<WorkoutSession>,
    val sets: List<SetRecord>
)
