package com.example.lemonpieapp.ui

import android.app.AlarmManager
import android.app.Application
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.lemonpieapp.data.AppDatabase
import com.example.lemonpieapp.data.DatabaseSeed
import com.example.lemonpieapp.data.Settings
import com.example.lemonpieapp.data.entities.Inventory
import com.example.lemonpieapp.data.entities.LoadType
import com.example.lemonpieapp.data.entities.SetRecord
import com.example.lemonpieapp.data.entities.UnitSystem
import com.example.lemonpieapp.data.entities.WeightUnit
import com.example.lemonpieapp.data.entities.WorkoutSession
import com.example.lemonpieapp.data.repository.LemonPieRepository
import com.example.lemonpieapp.domain.RESUME_MILLIS
import com.example.lemonpieapp.domain.SetResult
import com.example.lemonpieapp.domain.WeekDay
import com.example.lemonpieapp.domain.Weight
import com.example.lemonpieapp.domain.weekDayOf
import com.example.lemonpieapp.rest.RestAlarm
import com.example.lemonpieapp.ui.viewmodels.Equipment
import com.example.lemonpieapp.ui.viewmodels.EquipmentKind
import com.example.lemonpieapp.ui.viewmodels.ExerciseViewModel
import com.example.lemonpieapp.ui.viewmodels.ExercisesViewModel
import com.example.lemonpieapp.ui.viewmodels.GymState
import com.example.lemonpieapp.ui.viewmodels.GymViewModel
import com.example.lemonpieapp.ui.viewmodels.HistoryViewModel
import com.example.lemonpieapp.ui.viewmodels.HomeViewModel
import com.example.lemonpieapp.ui.viewmodels.RoutineViewModel
import com.example.lemonpieapp.ui.viewmodels.SetViewModel
import com.example.lemonpieapp.ui.viewmodels.WorkoutState
import com.example.lemonpieapp.ui.viewmodels.WorkoutViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.concurrent.CopyOnWriteArrayList

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class ViewModelsTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: LemonPieRepository
    private lateinit var settings: Settings
    private val viewModels = mutableListOf<ViewModel>()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        db = Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), AppDatabase::class.java)
            .addCallback(DatabaseSeed)
            .allowMainThreadQueries()
            .build()
        repository = LemonPieRepository(db.routineDao(), db.workoutDao(), db.inventoryDao())
        settings = Settings(RuntimeEnvironment.getApplication())
    }

    @After
    fun tearDown() {
        // Un modelo abierto sigue escuchando la base y puede usar Main justo cuando se cambia para la prueba siguiente.
        runBlocking { withTimeout(5_000) { viewModels.forEach { it.viewModelScope.coroutineContext.job.cancelAndJoin() } } }
        db.close()
        Dispatchers.resetMain()
    }

    /** Lo deja anotado para cerrarlo al terminar la prueba. */
    private fun <T : ViewModel> T.tracked(): T = also { viewModels += it }

    private suspend fun <T : Any> Flow<T?>.await(condition: (T) -> Boolean): T =
        withTimeout(5_000) { first { it != null && condition(it) }!! }

    // --- Gimnasio ---

    private fun gymViewModel(id: Int) = GymViewModel(repository, SavedStateHandle(mapOf("gymId" to id))).tracked()

    private fun GymState.weights(): List<Inventory> = equipment.flatMap { it.weights }

    @Test
    fun `un gimnasio solo muestra sus propios pesos`() = runBlocking {
        repository.createGymProfile("Casa", UnitSystem.KG)
        val casa = repository.getAllGymProfiles().first().single { it.name == "Casa" }
        val viewModel = gymViewModel(casa.id)
        val shown = CopyOnWriteArrayList<GymState>()
        val collector = launch(Dispatchers.IO) { viewModel.state.collect { if (it != null) shown += it } }

        // Cada cambio en la tabla vuelve a emitir todas las lecturas que sigan abiertas.
        repeat(10) { i ->
            val weight = 1.0 + i
            repository.addInventory(Inventory(gymProfileId = 1, equipmentTypeId = 3, weightValue = 100 + weight, unit = WeightUnit.KG))
            viewModel.addWeight(equipmentTypeId = 3, value = weight, unit = WeightUnit.KG)
            viewModel.state.await { state -> state.weights().any { it.weightValue == weight } }
        }
        collector.cancel()

        assertTrue(shown.flatMap { it.weights() }.all { it.gymProfileId == casa.id })
    }

    @Test
    fun `los pesos se ordenan por lo que pesan aunque mezclen unidades`() = runBlocking {
        repository.createGymProfile("Casa", UnitSystem.HYBRID)
        val viewModel = gymViewModel(repository.getAllGymProfiles().first().single { it.name == "Casa" }.id)
        viewModel.addWeight(3, 20.0, WeightUnit.KG)
        viewModel.addWeight(3, 25.0, WeightUnit.LB)
        viewModel.addWeight(3, 10.0, WeightUnit.KG)

        val state = viewModel.state.await { it.weights().size == 3 }
        assertEquals(listOf(10.0, 25.0, 20.0), state.weights().map { it.weightValue })
    }

    @Test
    fun `los cambios del gimnasio se guardan al hacerlos y un nombre vacio no`() = runBlocking {
        val viewModel = gymViewModel(1)
        viewModel.rename("Casa ")
        viewModel.rename("")
        viewModel.setUnits(UnitSystem.LB)
        viewModel.addEquipment(" Hammer ", EquipmentKind.WITH_PLATES) {}

        val state = viewModel.state.await { state -> state.gym.unitSystem == UnitSystem.LB && state.equipment.any { it.type.name == "Hammer" } }
        assertEquals("Casa", state.gym.name)
        assertEquals(LoadType.PLATE_LOADED, state.equipment.single { it.type.name == "Hammer" }.type.loadType)
    }

    @Test
    fun `un equipo cambia de nombre y de carga, y un nombre vacio no se guarda`() = runBlocking {
        val viewModel = gymViewModel(1)
        viewModel.renameEquipment(5, "Prensa ")
        viewModel.renameEquipment(5, " ")
        viewModel.setKind(viewModel.state.await { true }.equipment.single { it.type.id == 5 }, EquipmentKind.WITH_PLATES)

        val state = viewModel.state.await { state -> state.equipment.any { it.type.name == "Prensa" && it.type.loadType == LoadType.PLATE_LOADED } }
        assertEquals(10, state.equipment.single { it.type.id == 5 }.weights.size)
    }

    @Test
    fun `un equipo pasa a placas y al volver recupera sus pesos`() = runBlocking {
        val viewModel = gymViewModel(1)
        suspend fun pulley(condition: (Equipment) -> Boolean) =
            viewModel.state.await { state -> state.equipment.any { it.type.id == 4 && condition(it) } }.equipment.single { it.type.id == 4 }

        viewModel.setKind(pulley { true }, EquipmentKind.STACK)
        repeat(3) { viewModel.changeStack(4, -1) }
        val stack = pulley { it.stack == 12 }
        assertEquals(EquipmentKind.STACK, stack.kind)

        // Tocar otra vez la opción elegida no la reinicia.
        viewModel.setKind(stack, EquipmentKind.STACK)
        assertEquals(12, pulley { true }.stack)

        viewModel.setKind(stack, EquipmentKind.FIXED)
        assertEquals(10, pulley { it.stack == null }.weights.size)
    }

    @Test
    fun `un equipo se puede crear ya con placas`() = runBlocking {
        val viewModel = gymViewModel(1)
        viewModel.addEquipment("Polea vieja", EquipmentKind.STACK) {}
        val state = viewModel.state.await { state -> state.equipment.any { it.type.name == "Polea vieja" && it.stack != null } }
        assertEquals(EquipmentKind.STACK, state.equipment.last().kind)
    }

    // --- Hoy ---

    private fun homeViewModel() = HomeViewModel(repository, SavedStateHandle()).tracked()

    @Test
    fun `hoy se abre con la rutina del dia y al otro dia olvida la elegida`() = runBlocking {
        fun december(day: Int) = Calendar.getInstance().apply { clear(); set(2026, Calendar.DECEMBER, day, 18, 0) }.timeInMillis
        repository.toggleWeekDay(1, WeekDay.MONDAY)
        repository.toggleWeekDay(2, WeekDay.TUESDAY)
        val home = homeViewModel()

        home.refresh(december(21)) // Lunes
        home.state.await { it.chosen?.routine?.name == "Empuje" }
        home.choose(repository.routines.first().single { it.name == "Pierna" })
        home.state.await { it.chosen?.routine?.name == "Pierna" }

        home.refresh(december(21))
        assertEquals("Pierna", home.state.await { true }.chosen?.routine?.name)
        home.refresh(december(22))
        assertNotNull(home.state.await { it.chosen?.routine?.name == "Tirón" })
        home.refresh(december(23))
        assertNotNull(home.state.await { it.chosen == null })
    }

    @Test
    fun `hoy ofrece seguir el entrenamiento que quedo a medias`() = runBlocking {
        val home = homeViewModel()
        assertNotNull(home.state.await { it.chosen == null })
        val workout = workoutViewModel()
        workout.start(80.0)
        workout.saveSet(rir = 0)

        val started = home.state.await { it.chosen != null }.chosen!!
        assertEquals("Empuje", started.routine.name)
        assertTrue(started.isStarted)
        // Lo de hoy todavía no es historial: el peso sigue siendo el que se eligió al empezar.
        assertNull(started.exercises.first().weight)

        repository.finishWorkoutSession(1)
        assertTrue(home.state.await { it.chosen == null }.isDone)
        // Igual se puede volver a elegir, ya con el peso de la próxima vez.
        home.choose(started.routine)
        val next = home.state.await { it.chosen?.isStarted == false }.chosen!!
        assertEquals(kg(82.5), next.exercises.first().weight)
    }

    @Test
    fun `al terminar la rutina del dia no la vuelve a ofrecer`() = runBlocking {
        val today = weekDayOf(System.currentTimeMillis())
        val tomorrow = WeekDay.entries[(today.ordinal + 1) % 7]
        repository.toggleWeekDay(1, today)
        repository.toggleWeekDay(2, tomorrow)
        val home = homeViewModel()
        assertEquals("Empuje", home.state.await { it.chosen != null }.chosen!!.routine.name)

        repository.finishWorkoutSession(repository.createWorkoutSession(1))
        val done = home.state.await { it.chosen == null }
        assertTrue(done.isDone)
        assertEquals("Tirón", done.next!!.routine.name)
    }

    @Test
    fun `hoy muestra el peso que toca en cada ejercicio`() = runBlocking {
        val home = homeViewModel()
        home.choose(repository.routines.first().first())
        assertEquals(listOf(null, null, null), home.state.await { it.chosen != null }.chosen!!.exercises.map { it.weight })

        val workout = workoutViewModel()
        workout.start(80.0)
        workout.saveSet(rir = 0)
        workout.training { it.setNumber == 2 }
        repository.finishWorkoutSession(1)
        home.choose(repository.routines.first().first())
        val exercises = home.state.await { state -> state.chosen?.exercises.orEmpty().any { it.weight != null } }.chosen!!.exercises
        assertEquals(listOf(kg(82.5), null, null), exercises.map { it.weight })
    }

    // --- Entrenamiento ---

    private fun kg(value: Double) = Weight(value, WeightUnit.KG)

    private fun workoutViewModel(routineId: Int = 1, saved: SavedStateHandle = SavedStateHandle(mapOf("routineId" to routineId))) =
        WorkoutViewModel(repository, settings, RestAlarm(RuntimeEnvironment.getApplication()), saved).tracked()

    /** Espera la primera serie y, como nunca se hizo el ejercicio, elige con qué peso empezar. */
    private suspend fun WorkoutViewModel.start(weight: Double = 20.0): WorkoutState.Training {
        assertTrue(training().mustChooseWeight)
        chooseWeight(kg(weight))
        return training()
    }

    private suspend fun WorkoutViewModel.training(condition: (WorkoutState.Training) -> Boolean = { true }) =
        state.await { it is WorkoutState.Training && condition(it) } as WorkoutState.Training

    private suspend fun savedSets(exerciseId: Int): List<SetRecord> =
        db.workoutDao().getSetsForExerciseInSession(sessionId = 1, exerciseId = exerciseId)

    @Test
    fun `anotar una serie la guarda, empieza el descanso y prepara la siguiente`() = runBlocking {
        val viewModel = workoutViewModel()
        val first = viewModel.start()
        viewModel.changeWeight(up = true)
        viewModel.changeReps(-2)
        viewModel.saveSet(rir = 2)
        viewModel.saveSet(rir = 0) // Un segundo toque no anota otra serie

        val next = viewModel.training { it.setNumber == 2 }
        assertEquals(kg(22.5), next.weight)
        assertEquals(first.reps, next.reps)
        assertNotNull(viewModel.rest.await { true })
        val saved = savedSets(first.exerciseId).single()
        assertEquals(listOf(22.5, first.reps - 2, 2), listOf(saved.weightUsed, saved.repsCompleted, saved.rir))
    }

    @Test
    fun `el entrenamiento se guarda recien con la primera serie`() = runBlocking {
        val viewModel = workoutViewModel()
        viewModel.start()
        assertTrue(db.workoutDao().getSessions().isEmpty())

        viewModel.saveSet(rir = 1)
        viewModel.training { it.setNumber == 2 }
        assertNull(db.workoutDao().getSessions().single().finishedAt)
    }

    @Test
    fun `el selector solo pasa por los pesos del equipo de cada ejercicio`() = runBlocking {
        val dumbbells = repository.createExercise("Vuelos", equipmentTypeId = 3, isUnilateral = false)
        repository.addExerciseToRoutine(2, dumbbells)
        val viewModel = workoutViewModel(routineId = 2)
        viewModel.start()

        // Las mancuernas del gimnasio llegan hasta 30 kg.
        repeat(40) { viewModel.changeWeight(up = true) }
        assertEquals(kg(30.0), viewModel.training().weight)
        viewModel.changeWeight(up = false)
        assertEquals(kg(27.5), viewModel.training().weight)
    }

    @Test
    fun `la primera vez no anota nada hasta elegir el peso`() = runBlocking {
        val viewModel = workoutViewModel()
        assertNull(viewModel.training().weight)
        viewModel.changeWeight(up = true)
        viewModel.saveSet(rir = 1)
        assertTrue(viewModel.training().mustChooseWeight)
        assertTrue(db.workoutDao().getSessions().isEmpty())
    }

    @Test
    fun `cada ejercicio empieza con el peso que propone el algoritmo`() = runBlocking {
        val first = workoutViewModel()
        first.start(40.0)
        first.saveSet(rir = 2)
        first.training { it.setNumber == 2 }

        // 40 kg, 10 de 10 y con margen: un 5 % más son 42 kg, y el primero que hay es 42,5.
        repository.finishWorkoutSession(1)
        assertEquals(kg(42.5), workoutViewModel().training().weight)
    }

    /**
     * Entrena la rutina 1 completa y devuelve el peso con que empezó cada ejercicio.
     *
     * @param sets las series de cada ejercicio, como "10@2": diez repeticiones y dos en reserva.
     * @param chosen los pesos que se eligen la primera vez.
     */
    private suspend fun trainRoutine(sets: List<List<String>>, chosen: List<Double> = emptyList()): List<Weight?> {
        val viewModel = workoutViewModel()
        return sets.mapIndexed { exercise, results ->
            if (viewModel.training().mustChooseWeight) viewModel.chooseWeight(kg(chosen[exercise]))
            val start = viewModel.training().weight
            results.forEachIndexed { i, result ->
                val (reps, rir) = result.split("@").map { it.toInt() }
                viewModel.changeReps(reps - viewModel.training().reps)
                viewModel.saveSet(rir)
                if (exercise < sets.lastIndex || i < results.lastIndex) viewModel.rest.await { true }
                viewModel.endRest()
            }
            start
        }.also { viewModel.state.await { it is WorkoutState.Finished } }
    }

    @Test
    fun `cada sesion empieza con los pesos que predice el algoritmo`() = runBlocking {
        // Press de banca 4 × 10, press militar 3 × 12 y extensión de tríceps 3 × 15.
        trainRoutine(
            listOf(listOf("10@2", "10@1", "10@0", "10@0"), listOf("12@0", "12@0", "12@0"), listOf("15@0", "13@0", "12@0")),
            chosen = listOf(80.0, 40.0, 25.0)
        )
        // Con margen +5 %, justo +2,5 % y por poco igual.
        val second = trainRoutine(
            listOf(listOf("10@0", "9@0", "8@0", "8@0"), listOf("9@0", "9@0", "8@0"), listOf("15@0", "15@0", "15@0"))
        )
        assertEquals(listOf(kg(85.0), kg(42.5), kg(25.0)), second)
        // Por poco igual, lejos −10 % y justo al siguiente de la polea.
        val third = trainRoutine(
            listOf(listOf("10@0", "10@0", "10@0", "10@0"), listOf("12@0", "12@0", "12@0"), listOf("15@0", "15@0", "15@0"))
        )
        assertEquals(listOf(kg(85.0), kg(37.5), kg(30.0)), third)
    }

    @Test
    fun `despues de una serie fallida baja al peso anterior y dice por que`() = runBlocking {
        val viewModel = workoutViewModel()
        viewModel.start(60.0)
        viewModel.changeReps(-6) // 4 de 10
        viewModel.saveSet(rir = 0)

        val next = viewModel.training { it.setNumber == 2 }
        assertEquals(kg(57.5), next.weight)
        assertEquals(SetResult(kg(60.0), reps = 4, rir = 0), next.failedSet)
        assertEquals(10, next.reps)

        // Al corregirla con las repeticiones que faltaban, el peso ya no baja.
        viewModel.rest.await { true }
        viewModel.correctLastSet()
        assertEquals(kg(60.0), viewModel.training { it.setNumber == 1 }.weight)
        viewModel.changeReps(3)
        viewModel.saveSet(rir = 0)
        val corrected = viewModel.training { it.setNumber == 2 }
        assertEquals(kg(60.0), corrected.weight)
        assertNull(corrected.failedSet)
    }

    @Test
    fun `corregir una serie la cambia en lugar de anotar otra`() = runBlocking {
        val viewModel = workoutViewModel()
        val first = viewModel.start()
        viewModel.saveSet(rir = 3)
        viewModel.training { it.setNumber == 2 }
        viewModel.rest.await { true }

        viewModel.correctLastSet()
        assertEquals(1, viewModel.training { it.setNumber == 1 }.setNumber)
        viewModel.changeReps(-3)
        viewModel.saveSet(rir = 0)
        viewModel.training { it.setNumber == 2 }

        val saved = savedSets(first.exerciseId).single()
        assertEquals(first.reps - 3, saved.repsCompleted)
        assertEquals(0, saved.rir)
    }

    @Test
    fun `al anotar la ultima serie termina el entrenamiento`() = runBlocking {
        val total = repository.getExercisesWithDetailsForRoutine(1).first().sumOf { it.routineExercise.targetSets }
        val viewModel = workoutViewModel()
        repeat(total) { i ->
            if (viewModel.training().mustChooseWeight) viewModel.start()
            viewModel.saveSet(rir = 1)
            if (i < total - 1) viewModel.rest.await { true }
            viewModel.endRest()
        }

        viewModel.state.await { it is WorkoutState.Finished }
        assertEquals(total, (1..20).sumOf { savedSets(it).size })
    }

    @Test
    fun `un ejercicio sin peso no pide peso ni cambia el de los demas`() = runBlocking {
        val id = repository.createExercise("Fondos", equipmentTypeId = 6, isUnilateral = true)
        repository.addExerciseToRoutine(2, id)
        repository.addExerciseToRoutine(2, 1)
        repeat(2) { repository.changeTargetSets(repository.getExercisesWithDetailsForRoutine(2).first().first().routineExercise.id, -1) }
        val viewModel = workoutViewModel(routineId = 2)

        val fondos = viewModel.training()
        assertNull(fondos.weight)
        assertTrue(fondos.isUnilateral)
        viewModel.saveSet(rir = 1)

        assertTrue(viewModel.training { it.exerciseId == 1 }.mustChooseWeight)
        assertEquals(0.0, savedSets(id).single().weightUsed, 0.0)
    }

    @Test
    fun `un entrenamiento a medias sigue donde quedo`() = runBlocking {
        val before = workoutViewModel()
        before.start(60.0)
        before.saveSet(rir = 0)
        before.training { it.setNumber == 2 }

        // Otra instancia, como después de que el sistema cierre la app.
        val after = workoutViewModel()
        assertEquals(kg(60.0), after.training { it.setNumber == 2 }.weight)
        after.changeReps(-6)
        after.saveSet(rir = 0)
        assertEquals(kg(57.5), after.training { it.setNumber == 3 }.weight)
        assertEquals(listOf(10, 4), savedSets(1).map { it.repsCompleted })
        assertEquals(1, db.workoutDao().getSessions().size)
    }

    @Test
    fun `si el sistema cierra la app el descanso sigue corriendo`() = runBlocking {
        val saved = SavedStateHandle(mapOf("routineId" to 1))
        val before = workoutViewModel(saved = saved)
        before.start()
        before.saveSet(rir = 0)
        val rest = before.rest.await { true }

        val after = workoutViewModel(saved = saved)
        assertEquals(rest, after.rest.value)
        after.endRest()
        assertNull(workoutViewModel(saved = saved).rest.value)
    }

    @Test
    fun `uno de hace dias no se retoma y cuenta como historial`() = runBlocking {
        val old = db.workoutDao().insertSession(
            WorkoutSession(routineId = 1, gymProfileId = 1, startedAt = System.currentTimeMillis() - 2 * RESUME_MILLIS)
        ).toInt()
        repository.insertSetRecord(
            SetRecord(
                sessionId = old, exerciseId = 1, setNumber = 1, targetReps = 10,
                weightUsed = 60.0, unit = WeightUnit.KG, repsCompleted = 10, rir = 0
            )
        )
        val first = workoutViewModel().training()
        assertEquals(1, first.setNumber)
        assertEquals(kg(62.5), first.weight)
    }

    @Test
    fun `si a mitad del entrenamiento el equipo pasa a placas se vuelve a elegir`() = runBlocking {
        val before = workoutViewModel()
        before.start()
        before.saveSet(rir = 0)
        before.training { it.setNumber == 2 }

        repository.countStack(1, 1)
        val after = workoutViewModel()
        assertTrue(after.training { it.setNumber == 2 }.mustChooseWeight)
        after.chooseWeight(Weight(3.0, WeightUnit.STACK))
        after.changeWeight(up = true)
        after.saveSet(rir = 0)
        assertEquals(Weight(4.0, WeightUnit.STACK), after.training { it.setNumber == 3 }.weight)
    }

    @Test
    fun `una serie en placas se corrige en placas aunque el equipo ya tenga numeros`() = runBlocking {
        val id = repository.insertSetRecord(
            SetRecord(
                sessionId = repository.createWorkoutSession(1), exerciseId = 3, setNumber = 1, targetReps = 15,
                weightUsed = 5.0, unit = WeightUnit.STACK, repsCompleted = 15, rir = 0
            )
        ).id
        val viewModel = SetViewModel(repository, SavedStateHandle(mapOf("setId" to id))).tracked()
        viewModel.correction.await { true }
        viewModel.changeWeight(up = true)
        assertEquals(Weight(6.0, WeightUnit.STACK), viewModel.correction.await { it.record.weightUsed != 5.0 }.weight)
    }

    @Test
    fun `si ya estaban todas las series lo da por terminado`() = runBlocking {
        val viewModel = workoutViewModel()
        viewModel.start()
        viewModel.saveSet(rir = 0)
        viewModel.training { it.setNumber == 2 }
        val (bench, others) = repository.getExercisesWithDetailsForRoutine(1).first().partition { it.exercise.id == 1 }
        others.forEach { repository.removeFromRoutine(it.routineExercise) }
        repeat(3) { repository.changeTargetSets(bench.single().routineExercise.id, -1) }

        workoutViewModel().state.await { it is WorkoutState.Finished }
        assertNotNull(db.workoutDao().getSessions().single().finishedAt)
    }

    @Test
    fun `sin peso la proxima vez pide una repeticion mas si se cumplio el objetivo`() = runBlocking {
        val id = repository.createExercise("Fondos", equipmentTypeId = 6, isUnilateral = false)
        repository.addExerciseToRoutine(2, id)
        suspend fun nextTarget() = repository.getPlan(2).first().single().item.routineExercise.targetReps
        val viewModel = workoutViewModel(routineId = 2)

        viewModel.training()
        viewModel.saveSet(rir = 0)
        // El objetivo de hoy no cambia a mitad del entrenamiento.
        assertEquals(10, viewModel.training { it.setNumber == 2 }.targetReps)
        assertEquals(11, nextTarget())

        viewModel.rest.await { true }
        viewModel.correctLastSet()
        viewModel.changeReps(-1)
        viewModel.saveSet(rir = 0)
        viewModel.training { it.setNumber == 2 }
        assertEquals(10, nextTarget())
    }

    @Test
    fun `el descanso dura lo que dicen los ajustes y se recuerda`() = runBlocking {
        settings.changeRest(steps = 4)
        val viewModel = workoutViewModel()
        viewModel.start()
        viewModel.saveSet(rir = 0)
        assertEquals(150_000L, viewModel.rest.await { true }.totalMillis)

        settings.changeRest(steps = -100)
        assertEquals(15, Settings(RuntimeEnvironment.getApplication()).restSeconds.value)
    }

    @Test
    fun `el aviso del descanso sigue a los cambios y se quita al saltarlo`() = runBlocking {
        val alarms = shadowOf(RuntimeEnvironment.getApplication().getSystemService(AlarmManager::class.java))
        val viewModel = workoutViewModel()
        viewModel.start()
        assertNull(alarms.peekNextScheduledAlarm())

        viewModel.saveSet(rir = 0)
        val rest = viewModel.rest.await { true }
        assertEquals(rest.endsAt, alarms.peekNextScheduledAlarm()!!.triggerAtMs)

        viewModel.changeRest(seconds = 30)
        assertEquals(rest.endsAt + 30_000, alarms.scheduledAlarms.single().triggerAtMs)

        viewModel.endRest()
        assertNull(alarms.peekNextScheduledAlarm())
    }

    @Test
    fun `si el descanso termina solo el aviso no se quita`() = runBlocking {
        val alarms = shadowOf(RuntimeEnvironment.getApplication().getSystemService(AlarmManager::class.java))
        val viewModel = workoutViewModel()
        viewModel.start()
        viewModel.saveSet(rir = 0)
        viewModel.rest.await { true }
        viewModel.changeRest(seconds = -600)
        viewModel.endRest()
        assertNotNull(alarms.peekNextScheduledAlarm())
    }

    // --- Rutinas y ejercicios ---

    @Test
    fun `al agregar un ejercicio solo ofrece los que faltan y lo deja abierto en la rutina`() = runBlocking {
        val inRoutine = SavedStateHandle(mapOf("routineId" to 1))
        val routine = RoutineViewModel(repository, inRoutine).tracked()
        val picker = ExercisesViewModel(repository, inRoutine).tracked()
        routine.plan.await { it.exercises.size == 3 }
        assertTrue(picker.exercises.await { true }.isEmpty())
        assertNull(routine.openId.value)

        picker.create(" Aperturas ", equipmentTypeId = 3, isUnilateral = false) {}

        val added = routine.plan.await { it.exercises.size == 4 }.exercises.last()
        assertEquals("Aperturas", added.exercise.name)
        assertEquals(added.routineExercise.id, routine.openId.await { true })
        assertTrue(picker.exercises.await { it.isEmpty() }.isEmpty())
    }

    @Test
    fun `mis ejercicios se ordenan por nombre sin separar los acentos`() = runBlocking {
        repository.createExercise("Zancadas", 3, false)
        repository.createExercise("Ángel invertido", 6, false)
        val names = ExercisesViewModel(repository, SavedStateHandle()).tracked().exercises.await { it.size == 5 }.map { it.name }
        assertEquals(listOf("Ángel invertido", "Extensión de tríceps", "Press de banca", "Press militar", "Zancadas"), names)
    }

    @Test
    fun `los cambios de un ejercicio se guardan al hacerlos`() = runBlocking {
        val viewModel = ExerciseViewModel(repository, SavedStateHandle(mapOf("exerciseId" to 1))).tracked()
        viewModel.rename("Banca plana")
        viewModel.rename("  ")
        viewModel.setEquipment(3)
        viewModel.setUnilateral(true)

        val state = viewModel.state.await { it.exercise.isUnilateral && it.exercise.equipmentTypeId == 3 }
        assertEquals("Banca plana", state.exercise.name)
        assertTrue(state.equipment.none { it.loadType == LoadType.PLATES })
    }

    // --- Historial ---

    /** Un entrenamiento terminado de Empuje, con una serie de 10 repeticiones por cada peso. */
    private suspend fun train(exerciseId: Int = 1, weights: List<Double> = listOf(60.0), startedAt: Long = System.currentTimeMillis()): List<SetRecord> {
        val session = WorkoutSession(routineId = 1, gymProfileId = 1, startedAt = startedAt, finishedAt = startedAt)
        val sessionId = db.workoutDao().insertSession(session).toInt()
        return weights.mapIndexed { index, weight ->
            repository.insertSetRecord(
                SetRecord(
                    sessionId = sessionId, exerciseId = exerciseId, setNumber = index + 1, targetReps = 10,
                    weightUsed = weight, unit = WeightUnit.KG, repsCompleted = 10, rir = 0
                )
            )
        }
    }

    private fun setViewModel(set: SetRecord) = SetViewModel(repository, SavedStateHandle(mapOf("setId" to set.id))).tracked()

    private suspend fun proposedWeight() = repository.getPlan(1).first().first().weight?.value

    @Test
    fun `el historial separa los entrenamientos por mes`() = runBlocking {
        val now = System.currentTimeMillis()
        val lastYear = Calendar.getInstance().run { timeInMillis = now; add(Calendar.YEAR, -1); timeInMillis }
        listOf(lastYear, now, now).forEach { train(startedAt = it) }

        val months = HistoryViewModel(repository).tracked().months.await { it.isNotEmpty() }
        assertEquals(listOf(formatMonth(now), formatMonth(lastYear)), months.keys.toList())
        assertEquals(listOf(2, 1), months.values.map { it.size })
    }

    @Test
    fun `la siguiente propuesta usa la serie corregida`() = runBlocking {
        train()
        val set = train().single()
        assertEquals(62.5, proposedWeight())

        val viewModel = setViewModel(set)
        viewModel.correction.await { true }
        repeat(6) { viewModel.changeReps(up = false) }
        withTimeout(5_000) { repository.getPlan(1).first { it.first().weight?.value == 52.5 } }
        assertEquals(4, db.workoutDao().getSets(set.sessionId).single().repsCompleted)
    }

    @Test
    fun `al corregir se puede volver al peso anotado aunque no este en el gimnasio`() = runBlocking {
        val viewModel = setViewModel(train(weights = listOf(61.0)).single())
        viewModel.correction.await { true }
        viewModel.changeWeight(up = true)
        assertEquals(62.5, viewModel.correction.value?.weight?.value)
        viewModel.changeWeight(up = false)
        assertEquals(61.0, viewModel.correction.value?.weight?.value)
    }
}
