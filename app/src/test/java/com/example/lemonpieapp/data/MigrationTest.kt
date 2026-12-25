package com.example.lemonpieapp.data

import android.app.Application
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File

/** Actualizar la app no pierde datos: abre con la versión de ahora una base creada con una anterior. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class MigrationTest {

    private val app = RuntimeEnvironment.getApplication()

    /** Crea las tablas tal como eran en esa versión, según su esquema exportado, y las llena con [fill]. */
    private fun createDatabase(version: Int, fill: (SupportSQLiteDatabase) -> Unit) {
        val schema = File("schemas/${AppDatabase::class.java.name}/$version.json").readText()
        val database = Json.parseToJsonElement(schema).jsonObject.getValue("database").jsonObject
        val callback = object : SupportSQLiteOpenHelper.Callback(version) {
            override fun onCreate(db: SupportSQLiteDatabase) {
                database.getValue("entities").jsonArray.map { it.jsonObject }.forEach { entity ->
                    val table = entity.getValue("tableName").jsonPrimitive.content
                    val indices = entity["indices"]?.jsonArray.orEmpty().map { it.jsonObject }
                    (listOf(entity) + indices).forEach {
                        db.execSQL(it.getValue("createSql").jsonPrimitive.content.replace("\${TABLE_NAME}", table))
                    }
                }
                database.getValue("setupQueries").jsonArray.forEach { db.execSQL(it.jsonPrimitive.content) }
                fill(db)
            }

            override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
        }
        val configuration = SupportSQLiteOpenHelper.Configuration.builder(app).name(NAME).callback(callback).build()
        FrameworkSQLiteOpenHelperFactory().create(configuration).use { it.writableDatabase }
    }

    @Test
    fun `los datos de la primera version se conservan`() = runBlocking {
        createDatabase(version = 1) { db ->
            DatabaseSeed.onCreate(db)
            db.execSQL("INSERT INTO workout_sessions (id, routineId, gymProfileId, startedAt, finishedAt) VALUES (1, 1, 1, 5, 9)")
            db.execSQL(
                "INSERT INTO set_records (sessionId, exerciseId, setNumber, targetReps, weightUsed, unit, repsCompleted, rir) " +
                    "VALUES (1, 1, 1, 10, 62.5, 'KG', 9, 1)"
            )
        }

        val database = Room.databaseBuilder(app, AppDatabase::class.java, NAME).allowMainThreadQueries().build()
        val content = database.backupDao().read(AppDatabase.VERSION, 0, 0)
        assertEquals(listOf("Barra", "Discos", "Mancuernas", "Polea", "Máquina", "Peso corporal"), content.equipmentTypes.map { it.name })
        assertTrue(content.equipmentTypes.none { it.isArchived })
        assertEquals(40, content.inventory.size)
        assertEquals(listOf(62.5), content.sets.map { it.weightUsed })
        database.close()
    }

    private companion object {
        const val NAME = "vieja"
    }
}
