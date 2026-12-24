package com.example.lemonpieapp.ui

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
}
