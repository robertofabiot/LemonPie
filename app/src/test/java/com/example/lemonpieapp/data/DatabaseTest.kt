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
import com.example.lemonpieapp.domain.Weight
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

    @Test
    fun `un equipo en uso no se borra, y uno del historial se archiva`() = runBlocking {
        suspend fun types() = repository.equipmentTypes.first().map { it.name }
        repository.removeEquipmentType(1)
        assertTrue("Barra" in types())

        registerSet(repository.createWorkoutSession(routineId = 1), exerciseId = 3)
        repository.removeExercise(3)
        repository.removeEquipmentType(4)
        repository.removeEquipmentType(5)
        assertEquals(listOf("Barra", "Discos", "Mancuernas", "Peso corporal"), types())
        assertEquals(listOf(true), db.backupDao().equipmentTypes().filter { it.id in 4..5 }.map { it.isArchived })
        assertTrue(repository.getInventoryForProfile(1).first().none { it.equipmentTypeId == 5 })
        // Corregir una serie vieja sigue ofreciendo los pesos de ese equipo.
        assertEquals(50.0, repository.getWeights(4).last().value, 0.0)
    }

    // --- Pesos propuestos ---

    /** Una sesión con una serie de press de banca por cada peso, todas de 10 con objetivo 10. */
    private suspend fun trainBench(routineId: Int, vararg weights: Double, rir: Int = 0) {
        val sessionId = repository.createWorkoutSession(routineId)
        weights.forEachIndexed { i, weight ->
            repository.insertSetRecord(
                SetRecord(
                    sessionId = sessionId, exerciseId = 1, setNumber = i + 1, targetReps = 10,
                    weightUsed = weight, unit = WeightUnit.KG, repsCompleted = 10, rir = rir
                )
            )
        }
    }

    private suspend fun plannedBench(routineId: Int) =
        repository.getPlan(routineId).first().single { it.item.exercise.id == 1 }.weight

    @Test
    fun `sin historial no propone peso y ofrece los del gimnasio en uso`() = runBlocking {
        val (bench, _, triceps) = repository.getPlan(1).first()
        assertNull(bench.weight)
        assertEquals(listOf(20.0, 22.5, 25.0), bench.weights.take(3).map { it.value })
        assertEquals((5..50 step 5).map { it.toDouble() }, triceps.weights.map { it.value })
    }

    @Test
    fun `la primera vez cuenta el ultimo peso y despues el inicial`() = runBlocking {
        trainBench(1, 20.0, 30.0, 40.0)
        assertEquals(Weight(42.5, WeightUnit.KG), plannedBench(1))
        trainBench(1, 42.5, 50.0)
        assertEquals(Weight(45.0, WeightUnit.KG), plannedBench(1))
    }

    @Test
    fun `parte de la misma rutina y si no hay de cualquier otra`() = runBlocking {
        repository.addExerciseToRoutine(2, 1)
        trainBench(1, 60.0)
        assertEquals(Weight(62.5, WeightUnit.KG), plannedBench(2))
        trainBench(2, 80.0)
        assertEquals(Weight(62.5, WeightUnit.KG), plannedBench(1))
        assertEquals(Weight(82.5, WeightUnit.KG), plannedBench(2))
    }

    @Test
    fun `el peso se busca en el gimnasio en uso y si no tiene ninguno se puede entrenar igual`() = runBlocking {
        trainBench(1, 60.0)
        repository.createGymProfile("Casa", UnitSystem.LB)
        val home = gyms().single { it.name == "Casa" }
        repository.setActiveProfile(home.id)
        assertEquals(Weight(140.0, WeightUnit.LB), plannedBench(1))

        repository.addInventory(Inventory(gymProfileId = home.id, equipmentTypeId = 1, weightValue = 45.0, unit = WeightUnit.LB))
        repository.addInventory(Inventory(gymProfileId = home.id, equipmentTypeId = 2, weightValue = 25.0, unit = WeightUnit.LB))
        assertEquals(Weight(145.0, WeightUnit.LB), plannedBench(1))
    }

    @Test
    fun `las placas y los kilos llevan cada uno su historia`() = runBlocking {
        val triceps = 3
        val pulley = 4
        suspend fun train(value: Double, unit: WeightUnit) = repository.insertSetRecord(
            SetRecord(
                sessionId = repository.createWorkoutSession(1), exerciseId = triceps, setNumber = 1, targetReps = 15,
                weightUsed = value, unit = unit, repsCompleted = 15, rir = 0
            )
        )
        suspend fun planned() = repository.getPlan(1).first().single { it.item.exercise.id == triceps }

        train(25.0, WeightUnit.KG)
        assertEquals(Weight(30.0, WeightUnit.KG), planned().weight)

        // Con placas no se sabe a cuánto equivale: se elige como la primera vez.
        repository.countStack(1, pulley)
        repository.changeStack(1, pulley, -3)
        assertNull(planned().weight)
        assertEquals((1..12).map { Weight(it.toDouble(), WeightUnit.STACK) }, planned().weights)
        train(5.0, WeightUnit.STACK)
        assertEquals(Weight(6.0, WeightUnit.STACK), planned().weight)

        // Al volver a los números, los pesos y su historia siguen ahí.
        repository.stopCountingStack(1, pulley, LoadType.DIRECT)
        assertEquals(Weight(30.0, WeightUnit.KG), planned().weight)
    }

    @Test
    fun `la cantidad de placas no sale de sus limites`() = runBlocking {
        suspend fun size() = repository.getWeights(4).size
        repository.countStack(1, 4)
        repository.changeStack(1, 4, -100)
        assertEquals(1, size())
        repository.changeStack(1, 4, 100)
        assertEquals(50, size())
    }

    // --- Historial ---

    @Test
    fun `el historial muestra lo entrenado, tambien de rutinas borradas, y no lo que quedo vacio`() = runBlocking {
        val first = repository.createWorkoutSession(routineId = 1)
        registerSet(first)
        val second = repository.createWorkoutSession(routineId = 2)
        registerSet(second)
        repository.createWorkoutSession(routineId = 3)
        repository.removeRoutine(repository.routines.first().first { it.id == 1 })

        assertEquals(listOf(second to "Tirón", first to "Empuje"), repository.pastWorkouts.first().map { it.id to it.routineName })
    }

    @Test
    fun `corregir una serie sin peso corrige el objetivo que dejo en la rutina`() = runBlocking {
        val pullUps = repository.createExercise("Dominadas", equipmentTypeId = 6, isUnilateral = false)
        repository.addExerciseToRoutine(1, pullUps)
        suspend fun target() = repository.getExercisesWithDetailsForRoutine(1).first().last().routineExercise.targetReps
        suspend fun train(): SetRecord {
            val session = repository.createWorkoutSession(routineId = 1)
            val set = repository.insertSetRecord(
                SetRecord(
                    sessionId = session, exerciseId = pullUps, setNumber = 1, targetReps = target(),
                    weightUsed = 0.0, unit = WeightUnit.KG, repsCompleted = target(), rir = 0
                )
            )
            repository.progressTargetReps(1, listOf(set))
            return set
        }

        val first = train()
        assertEquals(11, target())
        repository.correctSet(first.copy(repsCompleted = 8))
        assertEquals(10, target())
        repository.correctSet(first)
        assertEquals(11, target())

        // Con otra sesión después, la vieja ya no decide nada.
        val second = train()
        assertEquals(12, target())
        repository.correctSet(first.copy(repsCompleted = 8))
        assertEquals(12, target())

        // Tampoco se pisa un objetivo elegido a mano.
        val inRoutine = repository.getExercisesWithDetailsForRoutine(1).first().last().routineExercise
        repository.changeTargetReps(inRoutine.id, 3)
        repository.correctSet(second.copy(repsCompleted = 5))
        assertEquals(15, target())
    }

    @Test
    fun `borrar una serie la saca de la cuenta y la ultima se lleva el entrenamiento`() = runBlocking {
        val session = repository.createWorkoutSession(routineId = 1)
        val good = registerSet(session)
        val wrong = repository.insertSetRecord(good.copy(id = 0, setNumber = 2, repsCompleted = 1))
        suspend fun proposed() = repository.getPlan(1).first().first().weight?.value
        assertEquals(52.5, proposed())

        repository.deleteSet(wrong)
        assertEquals(62.5, proposed())
        assertEquals(1, repository.pastWorkouts.first().size)

        repository.deleteSet(good)
        assertNull(proposed())
        assertTrue(db.workoutDao().getSessions().isEmpty())
    }
}
