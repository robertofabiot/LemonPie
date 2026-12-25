package com.example.lemonpieapp.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.lemonpieapp.data.entities.GymProfile
import com.example.lemonpieapp.data.entities.Inventory
import com.example.lemonpieapp.data.entities.UnitSystem
import kotlinx.coroutines.flow.Flow

@Dao
@JvmSuppressWildcards
interface InventoryDao {
    // Gym Profile
    @Query("SELECT * FROM gym_profiles")
    fun getAllGymProfiles(): Flow<List<GymProfile>>

    @Query("SELECT * FROM gym_profiles WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveGymProfile(): GymProfile?

    @Query("SELECT * FROM gym_profiles WHERE isActive = 1 LIMIT 1")
    fun observeActiveGymProfile(): Flow<GymProfile?>

    @Insert
    suspend fun insertGymProfile(profile: GymProfile): Long

    @Delete
    suspend fun deleteGymProfile(profile: GymProfile): Int

    @Query("UPDATE gym_profiles SET isActive = (id = :profileId)")
    suspend fun setActiveProfile(profileId: Int): Int

    @Query("UPDATE gym_profiles SET name = :name WHERE id = :profileId")
    suspend fun renameProfile(profileId: Int, name: String): Int

    @Query("UPDATE gym_profiles SET unitSystem = :unitSystem WHERE id = :profileId")
    suspend fun setUnitSystem(profileId: Int, unitSystem: UnitSystem): Int

    @Query("SELECT id FROM gym_profiles ORDER BY id LIMIT 1")
    suspend fun getFirstProfileId(): Int?

    /** El primer gimnasio que se crea queda activo. */
    @Transaction
    suspend fun createProfile(profile: GymProfile) {
        insertGymProfile(profile.copy(isActive = getActiveGymProfile() == null))
    }

    /** Si se borra el gimnasio activo, pasa a estarlo el más antiguo de los que quedan. */
    @Transaction
    suspend fun deleteProfile(profile: GymProfile) {
        deleteGymProfile(profile)
        if (getActiveGymProfile() == null) {
            getFirstProfileId()?.let { setActiveProfile(it) }
        }
    }

    // Inventory
    @Query("SELECT * FROM inventory WHERE gymProfileId = :gymProfileId")
    fun getInventoryForProfile(gymProfileId: Int): Flow<List<Inventory>>

    /** Un peso repetido se ignora: el inventario solo dice qué pesos existen. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertInventory(inventory: Inventory): Long

    @Delete
    suspend fun deleteInventory(inventory: Inventory): Int

    // Placas: una sola fila con cuántas tiene el equipo.
    @Query("DELETE FROM inventory WHERE gymProfileId = :gymProfileId AND equipmentTypeId = :equipmentTypeId AND unit = 'STACK'")
    suspend fun deleteStack(gymProfileId: Int, equipmentTypeId: Int): Int

    /** Suma sobre el valor guardado, y no sobre el que se ve, para no perder pasos al ir rápido. */
    @Query(
        """
        UPDATE inventory SET weightValue = MIN(MAX(weightValue + :change, 1), :max)
        WHERE gymProfileId = :gymProfileId AND equipmentTypeId = :equipmentTypeId AND unit = 'STACK'
        """
    )
    suspend fun changeStack(gymProfileId: Int, equipmentTypeId: Int, change: Int, max: Int): Int
}
