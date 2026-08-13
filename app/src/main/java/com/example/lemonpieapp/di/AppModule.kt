package com.example.lemonpieapp.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.lemonpieapp.data.AppDatabase
import com.example.lemonpieapp.data.dao.RoutineDao
import com.example.lemonpieapp.data.dao.WorkoutDao
import com.example.lemonpieapp.data.entities.EquipmentType
import com.example.lemonpieapp.data.entities.GymProfile
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "lemonpie_db"
        )
        .fallbackToDestructiveMigration()
        .addCallback(object : RoomDatabase.Callback() {
            private fun seedDatabase(db: SupportSQLiteDatabase) {
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        db.execSQL("INSERT INTO equipment_types (id, name, isBilateral, acceptsPlates) VALUES (1, 'Barra', 1, 1)")
                        db.execSQL("INSERT INTO equipment_types (id, name, isBilateral, acceptsPlates) VALUES (2, 'Discos', 1, 0)")
                        db.execSQL("INSERT INTO equipment_types (id, name, isBilateral, acceptsPlates) VALUES (3, 'Mancuernas', 1, 0)")
                        db.execSQL("INSERT INTO equipment_types (id, name, isBilateral, acceptsPlates) VALUES (4, 'Polea', 0, 0)")
                        db.execSQL("INSERT INTO equipment_types (id, name, isBilateral, acceptsPlates) VALUES (5, 'Máquina', 0, 0)")
                        
                        db.execSQL("INSERT INTO gym_profiles (id, name, isActive, unitSystem) VALUES (1, 'Principal', 1, 'KG')")
                        
                        // Seed Inventory
                        // 1: Barra
                        db.execSQL("INSERT INTO inventory (gymProfileId, equipmentTypeId, weightValue, unit) VALUES (1, 1, 20.0, 'kg')")
                        // 2: Discos
                        val discos = listOf(1.25f, 2.5f, 5f, 10f, 15f, 20f, 25f)
                        discos.forEach { weight ->
                            db.execSQL("INSERT INTO inventory (gymProfileId, equipmentTypeId, weightValue, unit) VALUES (1, 2, $weight, 'kg')")
                        }
                        // 3: Mancuernas
                        val mancuernas = listOf(2.5f, 5f, 7.5f, 10f, 12.5f, 15f, 17.5f, 20f, 22.5f, 25f, 27.5f, 30f)
                        mancuernas.forEach { weight ->
                            db.execSQL("INSERT INTO inventory (gymProfileId, equipmentTypeId, weightValue, unit) VALUES (1, 3, $weight, 'kg')")
                        }
                        // 4: Polea
                        val poleas = listOf(5f, 10f, 15f, 20f, 25f, 30f, 35f, 40f, 45f, 50f)
                        poleas.forEach { weight ->
                            db.execSQL("INSERT INTO inventory (gymProfileId, equipmentTypeId, weightValue, unit) VALUES (1, 4, $weight, 'kg')")
                        }
                        // 5: Máquina
                        val maquinas = listOf(10f, 20f, 30f, 40f, 50f, 60f, 70f, 80f, 90f, 100f)
                        maquinas.forEach { weight ->
                            db.execSQL("INSERT INTO inventory (gymProfileId, equipmentTypeId, weightValue, unit) VALUES (1, 5, $weight, 'kg')")
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }

            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                seedDatabase(db)
            }

            override fun onDestructiveMigration(db: SupportSQLiteDatabase) {
                super.onDestructiveMigration(db)
                seedDatabase(db)
            }
        })
        .build()
    }

    @Provides
    fun provideRoutineDao(database: AppDatabase): RoutineDao = database.routineDao()

    @Provides
    fun provideWorkoutDao(database: AppDatabase): WorkoutDao = database.workoutDao()

    @Provides
    fun provideInventoryDao(database: AppDatabase): com.example.lemonpieapp.data.dao.InventoryDao = database.inventoryDao()
}