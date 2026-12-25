package com.example.lemonpieapp.data

import android.app.Application
import androidx.room.Room
import com.example.lemonpieapp.data.entities.SetRecord
import com.example.lemonpieapp.data.entities.UnitSystem
import com.example.lemonpieapp.data.entities.WeightUnit
import com.example.lemonpieapp.data.repository.LemonPieRepository
import com.example.lemonpieapp.domain.WeekDay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class BackupStoreTest {

    private val app = RuntimeEnvironment.getApplication()
    private val settings = Settings(app)
    private val databases = mutableListOf<AppDatabase>()

    /** La base de una instalación nueva, con los datos de ejemplo. */
    private fun install() = Room.inMemoryDatabaseBuilder(app, AppDatabase::class.java)
        .addCallback(DatabaseSeed)
        .allowMainThreadQueries()
        .build()
        .also { databases += it }

    private fun store(database: AppDatabase) = BackupStore(app, database, settings)

    private suspend fun AppDatabase.export() = ByteArrayOutputStream().also { store(this).export(it, now = 5) }.toString()

    private suspend fun AppDatabase.readBackup(text: String) = store(this).read(text.byteInputStream())

    @After
    fun tearDown() = databases.forEach { it.close() }

    /** Deja algo de todo: lo que se creó, lo que se archivó, un gimnasio borrado y un entrenamiento a medias. */
    private suspend fun use(database: AppDatabase) {
        val repository = LemonPieRepository(database.routineDao(), database.workoutDao(), database.inventoryDao())
        val dips = repository.createExercise("Fondos \"con lastre\"", equipmentTypeId = 6, isUnilateral = true)
        repository.addExerciseToRoutine(1, dips)
        repository.toggleWeekDay(1, WeekDay.THURSDAY)
        repository.createGymProfile("Casa", UnitSystem.HYBRID)
        val (principal, home) = repository.getAllGymProfiles().first()
        listOf(1, 2, 1).forEachIndexed { index, routineId ->
            val session = repository.createWorkoutSession(routineId)
            listOf(1, dips).forEach { exerciseId ->
                repository.insertSetRecord(
                    SetRecord(
                        sessionId = session, exerciseId = exerciseId, setNumber = 1, targetReps = 10,
                        weightUsed = 132.5, unit = WeightUnit.LB, repsCompleted = 9, rir = 3
                    )
                )
            }
            if (index < 2) repository.finishWorkoutSession(session)
        }
        repository.removeRoutine(repository.routines.first().single { it.id == 2 })
        repository.removeExercise(dips)
        repository.countStack(home.id, 4)
        repository.setActiveProfile(home.id)
        repository.deleteGymProfile(principal)
        settings.setRest(150)
    }

    private suspend fun AppDatabase.content() = backupDao().read(version = 0, createdAt = 0, restSeconds = settings.restSeconds.value)

    @Test
    fun `exportar, reinstalar e importar deja la app igual que antes`() = runBlocking {
        val old = install()
        use(old)
        val before = old.content()
        val file = old.export()

        val new = install()
        settings.setRest(90)
        val backup = new.readBackup(file)
        assertNotNull(backup)
        store(new).restore(backup!!)
        assertEquals(before, new.content())

        // Lo que se crea después no pisa nada de lo recuperado.
        val id = LemonPieRepository(new.routineDao(), new.workoutDao(), new.inventoryDao()).createNewRoutine("Brazos")
        assertTrue(before.routines.none { it.id == id })
    }

    @Test
    fun `un archivo que no es un respaldo, o que esta dañado, se rechaza sin tocar nada`() = runBlocking {
        val database = install()
        val before = database.content()
        val file = database.export()
        assertNotNull(database.readBackup(file))

        val wrong = listOf(
            "", "hola", "{}", "[]",
            file.dropLast(20),
            file.replace("\"version\":${AppDatabase.VERSION}", "\"version\":${AppDatabase.VERSION + 1}"),
            file.replace("\"createdAt\":5", "\"createdAt\":\"ayer\""),
            // Un tipo de carga que no existe, un ejercicio de un equipo que no está y un valor imposible.
            file.replaceFirst("PLATE_LOADED", "NUBE"),
            file.replaceFirst("\"equipmentTypeId\":4", "\"equipmentTypeId\":99"),
            file.replaceFirst("\"targetSets\":4", "\"targetSets\":0"),
            // Una polea de mil millones de placas.
            file.replaceFirst("\"weightValue\":50.0,\"unit\":\"KG\"", "\"weightValue\":1.0E9,\"unit\":\"STACK\"")
        )
        wrong.forEach { text ->
            assertTrue(text != file)
            assertNull(text.take(60), database.readBackup(text))
        }
        assertEquals(before, database.content())
    }

    @Test
    fun `un respaldo de la primera version se sigue pudiendo importar`() = runBlocking {
        val database = install()
        val before = database.content()
        val old = database.export()
            .replace("\"version\":${AppDatabase.VERSION}", "\"version\":1")
            .replace(Regex("(\"loadType\":\"[A-Z_]+\"),\"isArchived\":false"), "$1")
        assertTrue(old.substringBefore("\"gyms\"").contains("\"loadType\"") && !old.substringBefore("\"gyms\"").contains("isArchived"))

        val backup = database.readBackup(old)
        assertNotNull(backup)
        store(database).restore(backup!!)
        assertEquals(before, database.content())
    }
}
