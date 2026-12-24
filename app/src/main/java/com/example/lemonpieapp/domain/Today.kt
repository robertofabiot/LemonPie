package com.example.lemonpieapp.domain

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
