package com.example.lemonpieapp.domain

/** Un día de la semana. Una rutina guarda los suyos en un solo número, con un [bit] por día. */
enum class WeekDay(val initial: String, val short: String, val full: String) {
    MONDAY("L", "lun", "lunes"),
    TUESDAY("M", "mar", "martes"),
    WEDNESDAY("X", "mié", "miércoles"),
    THURSDAY("J", "jue", "jueves"),
    FRIDAY("V", "vie", "viernes"),
    SATURDAY("S", "sáb", "sábado"),
    SUNDAY("D", "dom", "domingo");

    val bit: Int = 1 shl ordinal

    fun isIn(weekDays: Int): Boolean = weekDays and bit != 0
}

/** Los días como se leen en una lista: "Lunes", "Lunes y jueves", "Lun, mié y vie" o "Lunes a viernes". */
fun describeWeekDays(weekDays: Int): String {
    val days = WeekDay.entries.filter { it.isIn(weekDays) }
    val isRun = days.isNotEmpty() && days.last().ordinal - days.first().ordinal == days.size - 1
    val text = when {
        days.size == WeekDay.entries.size -> "todos los días"
        days.size >= 3 && isRun -> "${days.first().full} a ${days.last().full}"
        days.size >= 3 -> days.dropLast(1).joinToString { it.short } + " y ${days.last().short}"
        else -> days.joinToString(" y ") { it.full }
    }
    return text.replaceFirstChar { it.uppercase() }
}
