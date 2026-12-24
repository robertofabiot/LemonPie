package com.example.lemonpieapp.data

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Datos iniciales de una instalación nueva. Se insertan en la misma transacción que crea
 * las tablas, así que ninguna pantalla puede leer la base a medio cargar.
 */
object DatabaseSeed : RoomDatabase.Callback() {

    private const val BARRA = 1
    private const val DISCOS = 2
    private const val MANCUERNAS = 3
    private const val POLEA = 4
    private const val MAQUINA = 5
    private const val PESO_CORPORAL = 6

    override fun onCreate(db: SupportSQLiteDatabase) {
        equipmentType(db, BARRA, "Barra", "PLATE_LOADED")
        equipmentType(db, DISCOS, "Discos", "PLATES")
        equipmentType(db, MANCUERNAS, "Mancuernas", "DIRECT")
        equipmentType(db, POLEA, "Polea", "DIRECT")
        equipmentType(db, MAQUINA, "Máquina", "DIRECT")
        equipmentType(db, PESO_CORPORAL, "Peso corporal", "BODYWEIGHT")

        db.execSQL("INSERT INTO gym_profiles (id, name, isActive, unitSystem) VALUES (1, 'Principal', 1, 'KG')")
        inventory(db, BARRA, 20.0)
        inventory(db, DISCOS, 1.25, 2.5, 5.0, 10.0, 15.0, 20.0, 25.0)
        inventory(db, MANCUERNAS, 2.5, 5.0, 7.5, 10.0, 12.5, 15.0, 17.5, 20.0, 22.5, 25.0, 27.5, 30.0)
        inventory(db, POLEA, 5.0, 10.0, 15.0, 20.0, 25.0, 30.0, 35.0, 40.0, 45.0, 50.0)
        inventory(db, MAQUINA, 10.0, 20.0, 30.0, 40.0, 50.0, 60.0, 70.0, 80.0, 90.0, 100.0)

        routine(db, 1, "Día de Empuje (Push)")
        routine(db, 2, "Día de Tirón (Pull)")
        routine(db, 3, "Día de Pierna (Legs)")

        exercise(db, 1, "Press de Banca", BARRA)
        exercise(db, 2, "Press Militar", BARRA)
        exercise(db, 3, "Extensiones Tríceps", POLEA)

        routineExercise(db, exerciseId = 1, sets = 4, reps = 10, order = 1)
        routineExercise(db, exerciseId = 2, sets = 3, reps = 12, order = 2)
        routineExercise(db, exerciseId = 3, sets = 3, reps = 15, order = 3)
    }

    private fun equipmentType(db: SupportSQLiteDatabase, id: Int, name: String, loadType: String) =
        db.execSQL("INSERT INTO equipment_types (id, name, loadType) VALUES (?, ?, ?)", arrayOf<Any>(id, name, loadType))

    private fun inventory(db: SupportSQLiteDatabase, equipmentTypeId: Int, vararg weights: Double) =
        weights.forEach { weight ->
            db.execSQL(
                "INSERT INTO inventory (gymProfileId, equipmentTypeId, weightValue, unit) VALUES (1, ?, ?, 'KG')",
                arrayOf<Any>(equipmentTypeId, weight)
            )
        }

    private fun routine(db: SupportSQLiteDatabase, id: Int, name: String) =
        db.execSQL("INSERT INTO routines (id, name, weekDays, isArchived) VALUES (?, ?, 0, 0)", arrayOf<Any>(id, name))

    private fun exercise(db: SupportSQLiteDatabase, id: Int, name: String, equipmentTypeId: Int) =
        db.execSQL(
            "INSERT INTO exercises (id, name, equipmentTypeId, isUnilateral, isArchived) VALUES (?, ?, ?, 0, 0)",
            arrayOf<Any>(id, name, equipmentTypeId)
        )

    private fun routineExercise(db: SupportSQLiteDatabase, exerciseId: Int, sets: Int, reps: Int, order: Int) =
        db.execSQL(
            "INSERT INTO routine_exercises (routineId, exerciseId, targetSets, targetReps, orderIndex) VALUES (1, ?, ?, ?, ?)",
            arrayOf<Any>(exerciseId, sets, reps, order)
        )
}
