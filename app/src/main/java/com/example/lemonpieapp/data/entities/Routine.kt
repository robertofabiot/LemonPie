package com.example.lemonpieapp.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "routines")
data class Routine(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    /** Días asignados, un bit por día: lunes = 1, martes = 2, miércoles = 4… domingo = 64. */
    val weekDays: Int = 0,
    val isArchived: Boolean = false
)
