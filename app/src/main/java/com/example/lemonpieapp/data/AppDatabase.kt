package com.example.lemonpieapp.data

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.lemonpieapp.data.dao.BackupDao
import com.example.lemonpieapp.data.dao.InventoryDao
import com.example.lemonpieapp.data.dao.RoutineDao
import com.example.lemonpieapp.data.dao.WorkoutDao
import com.example.lemonpieapp.data.entities.EquipmentType
import com.example.lemonpieapp.data.entities.Exercise
import com.example.lemonpieapp.data.entities.GymProfile
import com.example.lemonpieapp.data.entities.Inventory
import com.example.lemonpieapp.data.entities.Routine
import com.example.lemonpieapp.data.entities.RoutineExercise
import com.example.lemonpieapp.data.entities.SetRecord
import com.example.lemonpieapp.data.entities.WorkoutSession

/**
 * Al cambiar una tabla hay que subir [AppDatabase.VERSION], agregar su migración y seguir leyendo los respaldos viejos.
 * Sin ella la app falla al abrir, en lugar de borrar los datos del usuario.
 */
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
    version = AppDatabase.VERSION,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2)]
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun routineDao(): RoutineDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun backupDao(): BackupDao

    companion object {
        const val VERSION = 2
    }
}
