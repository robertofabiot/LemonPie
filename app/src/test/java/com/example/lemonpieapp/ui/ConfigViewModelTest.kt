package com.example.lemonpieapp.ui

import android.app.Application
import androidx.room.Room
import com.example.lemonpieapp.data.AppDatabase
import com.example.lemonpieapp.data.DatabaseSeed
import com.example.lemonpieapp.data.entities.Inventory
import com.example.lemonpieapp.data.entities.UnitSystem
import com.example.lemonpieapp.data.entities.WeightUnit
import com.example.lemonpieapp.data.repository.LemonPieRepository
import com.example.lemonpieapp.ui.viewmodels.ConfigViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.concurrent.CopyOnWriteArrayList

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class ConfigViewModelTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: LemonPieRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        db = Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), AppDatabase::class.java)
            .addCallback(DatabaseSeed)
            .allowMainThreadQueries()
            .build()
        repository = LemonPieRepository(db.routineDao(), db.workoutDao(), db.inventoryDao())
    }

    @After
    fun tearDown() {
        db.close()
        Dispatchers.resetMain()
    }

    @Test
    fun `al cambiar de gimnasio no vuelve a aparecer el inventario del anterior`() = runBlocking {
        val viewModel = ConfigViewModel(repository)
        val shown = CopyOnWriteArrayList<List<Inventory>>()
        val collector = launch(Dispatchers.IO) { viewModel.inventoryList.collect { shown += it } }
        withTimeout(5_000) { viewModel.inventoryList.first { it.size == 40 } }

        repository.createGymProfile("Casa", UnitSystem.KG)
        val casa = repository.getAllGymProfiles().first().single { it.name == "Casa" }
        viewModel.setActiveProfile(casa.id)
        withTimeout(5_000) { viewModel.inventoryList.first { it.isEmpty() } }
        shown.clear()

        // Cada cambio en la tabla vuelve a emitir todas las lecturas que sigan abiertas.
        repeat(10) { i ->
            val weight = 1.0 + i
            repository.addInventory(Inventory(gymProfileId = 1, equipmentTypeId = 3, weightValue = 100 + weight, unit = WeightUnit.KG))
            viewModel.addInventory(equipmentTypeId = 3, weightValue = weight, unit = WeightUnit.KG)
            withTimeout(5_000) { viewModel.inventoryList.first { list -> list.any { it.weightValue == weight } } }
        }
        collector.cancel()

        assertTrue(shown.flatten().all { it.gymProfileId == casa.id })
    }
}
