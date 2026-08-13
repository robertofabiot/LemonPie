package com.example.lemonpieapp.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.lemonpieapp.data.entities.GymProfile
import com.example.lemonpieapp.data.entities.Inventory
import kotlinx.coroutines.flow.Flow

@Dao
@JvmSuppressWildcards
interface InventoryDao {
    // Gym Profile
    @Query("SELECT * FROM gym_profiles")
    fun getAllGymProfiles(): Flow<List<GymProfile>>

    @Query("SELECT * FROM gym_profiles WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveGymProfile(): GymProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGymProfile(profile: GymProfile): Long

    @Update
    suspend fun updateGymProfile(profile: GymProfile): Int

    @Delete
    suspend fun deleteGymProfile(profile: GymProfile): Int

    @Query("UPDATE gym_profiles SET isActive = 0")
    suspend fun deactivateAllProfiles(): Int

    @Query("UPDATE gym_profiles SET isActive = 1 WHERE id = :profileId")
    suspend fun activateProfile(profileId: Int): Int

    // Inventory
    @Query("SELECT * FROM inventory WHERE gymProfileId = :gymProfileId")
    fun getInventoryForProfile(gymProfileId: Int): Flow<List<Inventory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventory(inventory: Inventory): Long

    @Delete
    suspend fun deleteInventory(inventory: Inventory): Int
}
