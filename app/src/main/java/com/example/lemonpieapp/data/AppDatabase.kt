package com.example.lemonpieapp.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.lemonpieapp.data.entities.*
import com.example.lemonpieapp.data.dao.*

@Database(
    entities = [
        Routine::class,
        EquipmentType::class,
        Exercise::class,
        RoutineExercise::class,
        Inventory::class,
        WorkoutSession::class,
        SetRecord::class,
        GymProfile::class
    ],
    version = 9, // Si en el futuro cambiamos las tablas, subimos este número
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // Aquí exponemos los DAOs para que la app pueda usarlos
    abstract fun routineDao(): RoutineDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun inventoryDao(): InventoryDao

}