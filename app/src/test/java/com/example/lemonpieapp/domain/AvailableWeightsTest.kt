package com.example.lemonpieapp.domain

import com.example.lemonpieapp.data.entities.LoadType
import com.example.lemonpieapp.data.entities.WeightUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AvailableWeightsTest {

    private fun kg(vararg values: Double) = values.map { Weight(it, WeightUnit.KG) }
    private fun lb(vararg values: Double) = values.map { Weight(it, WeightUnit.LB) }

    private fun bar(bars: List<Weight>, plates: List<Weight>) = availableWeights(LoadType.PLATE_LOADED, bars, plates)

    @Test
    fun `las mancuernas se ordenan por peso real aunque mezclen unidades`() {
        val weights = availableWeights(LoadType.DIRECT, kg(20.0, 10.0) + lb(45.0, 15.0), plates = kg(5.0))
        assertEquals(lb(15.0) + kg(10.0, 20.0) + lb(45.0), weights)
    }

    @Test
    fun `la barra se carga con discos iguales a cada lado`() {
        assertEquals(kg(20.0, 30.0, 40.0, 50.0), bar(kg(20.0), kg(5.0)).take(4))
        assertEquals(kg(20.0, 22.5, 25.0, 27.5, 30.0), bar(kg(20.0), kg(1.25, 2.5, 5.0, 10.0, 20.0)).take(5))
        // Con discos de 10 y 15 no hay forma de armar 30 kg.
        assertEquals(kg(20.0, 40.0, 50.0, 60.0), bar(kg(20.0), kg(10.0, 15.0)).take(4))
    }

    @Test
    fun `varias barras suman sus combinaciones sin repetir`() =
        assertEquals(kg(10.0, 20.0, 30.0, 40.0), bar(kg(10.0, 20.0), kg(5.0)).take(4))

    @Test
    fun `sin discos solo queda la barra y sin barra solo los discos`() {
        assertEquals(kg(20.0), bar(kg(20.0), emptyList()))
        assertEquals(kg(10.0, 20.0, 30.0), bar(emptyList(), kg(5.0)).take(3))
        assertEquals(emptyList<Weight>(), bar(emptyList(), emptyList()))
    }

    @Test
    fun `usa los discos de la unidad de la barra y si no hay convierte los otros`() {
        assertEquals(kg(20.0, 40.0, 60.0), bar(kg(20.0), kg(10.0) + lb(45.0)).take(3))
        assertEquals(kg(20.0, 60.824), bar(kg(20.0), lb(45.0)).take(2))
        assertEquals(lb(45.0, 135.0, 225.0), bar(lb(45.0), lb(45.0)).take(3))
    }

    @Test
    fun `las combinaciones llegan hasta 500 kg`() {
        val weights = bar(kg(20.0), kg(1.25, 2.5, 5.0, 10.0, 15.0, 20.0, 25.0))
        assertEquals(500.0, weights.last().load, 0.0)
        assertEquals(193, weights.size)
        assertTrue(bar(lb(45.0), lb(2.5)).last().load <= 500.0)
    }

    @Test
    fun `el peso corporal no tiene pesos`() =
        assertEquals(emptyList<Weight>(), availableWeights(LoadType.BODYWEIGHT, kg(20.0), kg(5.0)))

    @Test
    fun `se avanza de un peso real al siguiente y en los extremos se queda`() {
        val weights = kg(10.0, 12.5, 20.0)
        assertEquals(Weight(20.0, WeightUnit.KG), weights.step(weights[1], up = true))
        assertEquals(Weight(10.0, WeightUnit.KG), weights.step(weights[1], up = false))
        assertEquals(weights.last(), weights.step(weights.last(), up = true))
        assertEquals(weights.first(), weights.step(weights.first(), up = false))
        // 30 lb son 13,6 kg: no está en la lista, así que va al vecino de cada lado.
        assertEquals(Weight(20.0, WeightUnit.KG), weights.step(Weight(30.0, WeightUnit.LB), up = true))
        assertEquals(Weight(12.5, WeightUnit.KG), weights.step(Weight(30.0, WeightUnit.LB), up = false))
    }

    @Test
    fun `un equipo sin numeros ofrece de una placa a todas, aunque tenga pesos guardados`() {
        val stack = Weight(4.0, WeightUnit.STACK)
        val weights = availableWeights(LoadType.DIRECT, kg(5.0, 10.0) + stack, emptyList())
        assertEquals(listOf(1.0, 2.0, 3.0, 4.0), weights.map { it.value })
        assertTrue(weights.all { it.unit == WeightUnit.STACK })
        // En una barra, las placas no pintan nada.
        assertEquals(kg(20.0), availableWeights(LoadType.PLATE_LOADED, kg(20.0) + stack, emptyList()))
    }
}
