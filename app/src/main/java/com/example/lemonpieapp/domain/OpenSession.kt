package com.example.lemonpieapp.domain

import com.example.lemonpieapp.data.entities.WorkoutSession

/** Hasta cuánto después de empezado se puede seguir un entrenamiento que quedó a medias: 12 horas. */
const val RESUME_MILLIS = 12 * 60 * 60 * 1000L

fun WorkoutSession.canResume(now: Long): Boolean = finishedAt == null && now - startedAt < RESUME_MILLIS
