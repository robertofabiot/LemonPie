package com.example.lemonpieapp.ui

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class DatesTest {

    private fun at(year: Int, month: Int, day: Int) = Calendar.getInstance().run { set(year, month - 1, day, 23, 30); timeInMillis }

    @Test
    fun `las fechas se leen en español y solo dicen el año si es otro`() {
        val now = at(2027, 1, 8)
        assertEquals("Viernes 8", formatDay(now))
        assertEquals("Lunes 4 de enero", formatDate(at(2027, 1, 4), now))
        assertEquals("Miércoles 30 de diciembre de 2026", formatDate(at(2026, 12, 30), now))
        assertEquals("Enero", formatMonth(now, now))
        assertEquals("Diciembre de 2026", formatMonth(at(2026, 12, 30), now))
        assertEquals("LemonPie 2027-01-08.json", backupName(now))
    }
}
