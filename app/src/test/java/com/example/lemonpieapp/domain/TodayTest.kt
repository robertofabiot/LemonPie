package com.example.lemonpieapp.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class TodayTest {

    private fun time(day: Int, hour: Int = 0, minute: Int = 0) =
        Calendar.getInstance().apply { clear(); set(2026, Calendar.DECEMBER, day, hour, minute) }.timeInMillis

    @Test
    fun `cada fecha cae en su dia de la semana`() {
        // El 21 de diciembre de 2026 es lunes.
        assertEquals(WeekDay.entries, (21..27).map { weekDayOf(time(it, hour = 23, minute = 59)) })
    }

    @Test
    fun `el dia empieza a medianoche`() {
        assertEquals(time(24), startOfDay(time(24, hour = 23, minute = 59)))
        assertEquals(time(24), startOfDay(time(24)))
    }
}
