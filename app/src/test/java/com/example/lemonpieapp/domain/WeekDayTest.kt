package com.example.lemonpieapp.domain

import com.example.lemonpieapp.domain.WeekDay.FRIDAY
import com.example.lemonpieapp.domain.WeekDay.MONDAY
import com.example.lemonpieapp.domain.WeekDay.SUNDAY
import com.example.lemonpieapp.domain.WeekDay.THURSDAY
import com.example.lemonpieapp.domain.WeekDay.TUESDAY
import com.example.lemonpieapp.domain.WeekDay.WEDNESDAY
import org.junit.Assert.assertEquals
import org.junit.Test

class WeekDayTest {

    private fun describe(vararg days: WeekDay) = describeWeekDays(days.sumOf { it.bit })

    @Test
    fun `cada dia usa el bit documentado en la base`() {
        assertEquals(listOf(1, 2, 4, 8, 16, 32, 64), WeekDay.entries.map { it.bit })
    }

    @Test
    fun `los dias se describen como se dirian`() {
        assertEquals("", describe())
        assertEquals("Miércoles", describe(WEDNESDAY))
        assertEquals("Lunes y jueves", describe(MONDAY, THURSDAY))
        assertEquals("Lunes a viernes", describe(MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY))
        assertEquals("Lun, mié y vie", describe(MONDAY, WEDNESDAY, FRIDAY))
        assertEquals("Lun, mar y dom", describe(MONDAY, TUESDAY, SUNDAY))
        assertEquals("Todos los días", describe(*WeekDay.entries.toTypedArray()))
    }
}
