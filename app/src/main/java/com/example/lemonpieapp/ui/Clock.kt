package com.example.lemonpieapp.ui

/** Una duración como la muestra un reloj: "1:30". */
fun formatClock(seconds: Long): String = "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
