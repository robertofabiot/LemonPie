package com.example.lemonpieapp.ui

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** El día como se lee en una lista de un mes: "Viernes 8". */
fun formatDay(millis: Long): String = format("EEEE d", millis)

/** "Diciembre" o, si no es de este año, "Diciembre de 2025". */
fun formatMonth(millis: Long, now: Long = System.currentTimeMillis()): String = format("MMMM" + yearIfOther(millis, now), millis)

/** "Lunes 4 de enero" o, si no es de este año, "Lunes 4 de enero de 2025". */
fun formatDate(millis: Long, now: Long = System.currentTimeMillis()): String =
    format("EEEE d 'de' MMMM" + yearIfOther(millis, now), millis)

private fun yearIfOther(millis: Long, now: Long) = if (yearOf(millis) == yearOf(now)) "" else " 'de' yyyy"

private fun yearOf(millis: Long) = Calendar.getInstance().run { timeInMillis = millis; get(Calendar.YEAR) }

/** El nombre que se propone para un respaldo. Con la fecha así, los archivos se ordenan solos. */
fun backupName(now: Long = System.currentTimeMillis()): String = "LemonPie ${SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date(now))}.json"

/** Siempre en español, como el resto de la app, aunque el teléfono esté en otro idioma. */
private fun format(pattern: String, millis: Long): String =
    SimpleDateFormat(pattern, Locale.forLanguageTag("es")).format(Date(millis)).replaceFirstChar { it.uppercase() }
