package com.example.lemonpieapp.ui

import com.example.lemonpieapp.data.entities.WeightUnit
import com.example.lemonpieapp.domain.Weight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WeightInputTest {

    @Test
    fun `acepta coma y punto decimal`() {
        assertEquals(20.5, parseWeight("20,5")!!, 0.0)
        assertEquals(20.5, parseWeight(" 20.5 ")!!, 0.0)
        assertEquals(20.0, parseWeight("20")!!, 0.0)
    }

    @Test
    fun `rechaza lo que no es un peso`() {
        listOf("", " ", "abc", "0", "-5", "1,2,3", "NaN", "Infinity").forEach { assertNull(it, parseWeight(it)) }
    }

    @Test
    fun `un peso se lee con su unidad, y una sola placa en singular`() {
        assertEquals("62,5\u00A0kg", formatWeight(Weight(62.5, WeightUnit.KG)))
        assertEquals("1\u00A0placa", formatWeight(Weight(1.0, WeightUnit.STACK)))
        assertEquals("8\u00A0placas", formatWeight(Weight(8.0, WeightUnit.STACK)))
    }
}
