package com.example.lemonpieapp.domain

import com.example.lemonpieapp.data.entities.Routine
import java.util.Calendar

/** La medianoche con que empezó el día de [millis], en la hora del teléfono. Identifica al día. */
fun startOfDay(millis: Long): Long = Calendar.getInstance().run {
    timeInMillis = millis
    listOf(Calendar.HOUR_OF_DAY, Calendar.MINUTE, Calendar.SECOND, Calendar.MILLISECOND).forEach { set(it, 0) }
    timeInMillis
}

fun weekDayOf(millis: Long): WeekDay {
    val sundayFirst = Calendar.getInstance().run { timeInMillis = millis; get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY }
    return WeekDay.entries[(sundayFirst + 6) % 7]
}

/** La próxima rutina asignada a un día. */
data class NextRoutine(val routine: Routine, val day: WeekDay, val daysAhead: Int)

/** Busca desde mañana hasta el mismo día de la semana que viene. Null si ninguna rutina tiene días. */
fun nextRoutine(routines: List<Routine>, today: WeekDay): NextRoutine? = (1..WeekDay.entries.size).firstNotNullOfOrNull { ahead ->
    val day = WeekDay.entries[(today.ordinal + ahead) % WeekDay.entries.size]
    routines.find { day.isIn(it.weekDays) }?.let { NextRoutine(it, day, ahead) }
}
