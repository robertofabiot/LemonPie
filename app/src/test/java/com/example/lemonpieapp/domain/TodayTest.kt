package com.example.lemonpieapp.domain

import com.example.lemonpieapp.data.entities.Routine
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

    @Test
    fun `la proxima rutina se busca desde mañana`() {
        val push = Routine(id = 1, name = "Empuje", weekDays = WeekDay.MONDAY.bit or WeekDay.THURSDAY.bit)
        val pull = Routine(id = 2, name = "Tirón", weekDays = WeekDay.TUESDAY.bit)
        val free = Routine(id = 3, name = "Pierna")
        val all = listOf(free, push, pull)
        assertEquals(NextRoutine(pull, WeekDay.TUESDAY, 1), nextRoutine(all, WeekDay.MONDAY))
        assertEquals(NextRoutine(push, WeekDay.THURSDAY, 2), nextRoutine(all, WeekDay.TUESDAY))
        assertEquals(NextRoutine(push, WeekDay.MONDAY, 3), nextRoutine(all, WeekDay.FRIDAY))
        assertEquals(NextRoutine(pull, WeekDay.TUESDAY, 7), nextRoutine(listOf(pull), WeekDay.TUESDAY))
        assertEquals(null, nextRoutine(listOf(free), WeekDay.MONDAY))
    }
}
