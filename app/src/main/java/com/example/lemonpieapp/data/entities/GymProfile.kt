package com.example.lemonpieapp.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gym_profiles")
data class GymProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val isActive: Boolean = false,
    val unitSystem: String = "HYBRID" // "LB", "KG", "HYBRID"
)
