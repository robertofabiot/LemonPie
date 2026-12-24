package com.example.lemonpieapp.data

import android.app.Application
import androidx.room.Room
import com.example.lemonpieapp.data.entities.GymProfile
import com.example.lemonpieapp.data.entities.Inventory
import com.example.lemonpieapp.data.entities.LoadType
import com.example.lemonpieapp.data.entities.SetRecord
import com.example.lemonpieapp.data.entities.UnitSystem
import com.example.lemonpieapp.data.entities.WeightUnit
import com.example.lemonpieapp.data.repository.LemonPieRepository
import com.example.lemonpieapp.domain.WeekDay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class DatabaseTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: LemonPieRepository

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), AppDatabase::class.java)
            .addCallback(DatabaseSeed)
            .allowMainThreadQueries()
            .build()
        repository = LemonPieRepository(db.routineDao(), db.workoutDao(), db.inventoryDao())
    }

    @After
    fun tearDown() = db.close()

    private suspend fun gyms() = repository.getAllGymProfiles().first()

    private suspend fun registerSet(sessionId: Int, exerciseId: Int = 1) = repository.insertSetRecord(
        SetRecord(
            sessionId = sessionId, exerciseId = exerciseId, setNumber = 1, targetReps = 10,
            weightUsed = 60.0, unit = WeightUnit.KG, repsCompleted = 10, rir = 0
        )
    )

    @Test
    fun `una instalacion limpia tiene un solo gimnasio activo con su inventario`() = runBlocking {
        val gym = gyms().single()
        assertEquals("Principal", gym.name)
        assertTrue(gym.isActive)

        val inventory = repository.getInventoryForProfile(gym.id).first()
        val types = repository.equipmentTypes.first().associateBy { it.id }
        val weightsByType = inventory.groupingBy { types.getValue(it.equipmentTypeId).name }.eachCount()
        assertEquals(mapOf("Barra" to 1, "Discos" to 7, "Mancuernas" to 12, "Polea" to 10, "Máquina" to 10), weightsByType)
        assertEquals(LoadType.PLATE_LOADED, types.values.single { it.name == "Barra" }.loadType)
        assertEquals(LoadType.BODYWEIGHT, types.values.single { it.name == "Peso corporal" }.loadType)
        assertEquals(3, repository.routines.first().size)
        assertEquals(3, repository.getExercisesWithDetailsForRoutine(1).first().size)
    }

    @Test
    fun `se pueden borrar todas las rutinas y crear una nueva`() = runBlocking {
        repository.routines.first().forEach { repository.removeRoutine(it) }
        assertTrue(repository.routines.first().isEmpty())

        repository.createNewRoutine("Brazos")
        assertEquals(listOf("Brazos"), repository.routines.first().map { it.name })
        assertEquals(1, gyms().size)
    }

    @Test
    fun `borrar una rutina con series la archiva y conserva el historial`() = runBlocking {
        val sessionId = repository.createWorkoutSession(routineId = 1)
        registerSet(sessionId)

        repository.removeRoutine(repository.routines.first().first { it.id == 1 })

        assertFalse(repository.routines.first().any { it.id == 1 })
        assertTrue(db.routineDao().getRoutineById(1)!!.isArchived)
        assertEquals(1, db.workoutDao().getSetsForExerciseInSession(sessionId, exerciseId = 1).size)
    }

    @Test
    fun `una rutina que solo se abrio se borra del todo`() = runBlocking {
        repository.createWorkoutSession(routineId = 1)

        repository.removeRoutine(repository.routines.first().first { it.id == 1 })

        assertNull(db.routineDao().getRoutineById(1))
    }

    @Test
    fun `siempre hay un solo gimnasio activo`() = runBlocking {
        repository.createGymProfile("Casa", UnitSystem.LB)
        val casa = gyms().single { it.name == "Casa" }
        assertFalse(casa.isActive)

        repository.setActiveProfile(casa.id)
        assertEquals(listOf("Casa"), gyms().filter { it.isActive }.map { it.name })

        repository.deleteGymProfile(gyms().single { it.isActive })
        assertEquals(listOf("Principal"), gyms().filter { it.isActive }.map { it.name })
    }

    @Test
    fun `se pueden borrar todos los gimnasios y el siguiente queda activo`() = runBlocking {
        val sessionId = repository.createWorkoutSession(routineId = 1)
        registerSet(sessionId)

        gyms().forEach { repository.deleteGymProfile(it) }
        assertTrue(gyms().isEmpty())
        assertEquals(1, db.workoutDao().getSetsForExerciseInSession(sessionId, exerciseId = 1).size)

        repository.createGymProfile("Nuevo", UnitSystem.HYBRID)
        assertTrue(gyms().single().isActive)
    }

    @Test
    fun `un peso repetido no se duplica pero el mismo numero en otra unidad si entra`() = runBlocking {
        db.inventoryDao().insertGymProfile(GymProfile(id = 9, name = "Casa"))
        val twentyKg = Inventory(gymProfileId = 9, equipmentTypeId = 3, weightValue = 20.0, unit = WeightUnit.KG)
        repository.addInventory(twentyKg)
        repository.addInventory(twentyKg)
        repository.addInventory(twentyKg.copy(unit = WeightUnit.LB))

        assertEquals(listOf(WeightUnit.KG, WeightUnit.LB), repository.getInventoryForProfile(9).first().map { it.unit })
    }

    // --- Rutinas y ejercicios ---

    private suspend fun planned(routineId: Int = 1) = repository.getExercisesWithDetailsForRoutine(routineId).first()

    @Test
    fun `los dias de una rutina se agregan y se quitan sin tocar los demas`() = runBlocking {
        suspend fun days() = repository.routines.first().first { it.id == 2 }.weekDays
        repository.toggleWeekDay(2, WeekDay.MONDAY)
        repository.toggleWeekDay(2, WeekDay.SUNDAY)
        assertEquals(WeekDay.MONDAY.bit + WeekDay.SUNDAY.bit, days())

        repository.toggleWeekDay(2, WeekDay.MONDAY)
        assertEquals(WeekDay.SUNDAY.bit, days())
    }

    @Test
    fun `un ejercicio se agrega al final, se reordena y vuelve a su lugar al deshacer`() = runBlocking {
        val id = repository.createExercise("Fondos", equipmentTypeId = 6, isUnilateral = false)
        repository.addExerciseToRoutine(1, id)
        assertEquals(listOf("Press de banca", "Press militar", "Extensión de tríceps", "Fondos"), planned().map { it.exercise.name })

        repository.reorderExercises(planned().map { it.routineExercise.id }.reversed())
        val reversed = planned()
        assertEquals(listOf("Fondos", "Extensión de tríceps", "Press militar", "Press de banca"), reversed.map { it.exercise.name })

        repository.removeFromRoutine(reversed[1].routineExercise)
        assertEquals(3, planned().size)
        repository.restoreToRoutine(reversed[1].routineExercise)
        assertEquals(reversed, planned())
    }

    @Test
    fun `las series y repeticiones no salen de sus limites`() = runBlocking {
        val id = planned().first().routineExercise.id
        repository.changeTargetSets(id, -10)
        repository.changeTargetReps(id, +500)

        val goal = planned().first().routineExercise
        assertEquals(1, goal.targetSets)
        assertEquals(100, goal.targetReps)
    }

    @Test
    fun `borrar un ejercicio lo quita de las rutinas y archiva solo si tiene historial`() = runBlocking {
        val sessionId = repository.createWorkoutSession(routineId = 1)
        registerSet(sessionId, exerciseId = 1)

        repository.removeExercise(1)
        repository.removeExercise(2)

        assertEquals(listOf(3), repository.exercises.first().map { it.id })
        assertEquals(listOf(3), planned().map { it.exercise.id })
        assertEquals(1, db.workoutDao().getSetsForExerciseInSession(sessionId, exerciseId = 1).size)
    }
}
