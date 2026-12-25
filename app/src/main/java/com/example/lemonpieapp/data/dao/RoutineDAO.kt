package com.example.lemonpieapp.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.lemonpieapp.data.entities.EquipmentType
import com.example.lemonpieapp.data.entities.Exercise
import com.example.lemonpieapp.data.entities.LoadType
import com.example.lemonpieapp.data.entities.Routine
import com.example.lemonpieapp.data.entities.RoutineExercise
import com.example.lemonpieapp.data.entities.RoutineExerciseWithExercise
import kotlinx.coroutines.flow.Flow

@Dao
@JvmSuppressWildcards
interface RoutineDao {
    @Insert
    suspend fun insertRoutine(routine: Routine): Long

    @Insert
    suspend fun insertEquipmentType(equipmentType: EquipmentType): Long

    @Insert
    suspend fun insertExercise(exercise: Exercise): Long

    @Insert
    suspend fun insertRoutineExercise(routineExercise: RoutineExercise): Long

    /** También los archivados, para poder corregir el historial. */
    @Query("SELECT * FROM equipment_types")
    fun getAllEquipmentTypes(): Flow<List<EquipmentType>>

    @Query("SELECT * FROM equipment_types WHERE isArchived = 0")
    fun getActiveEquipmentTypes(): Flow<List<EquipmentType>>

    @Query("UPDATE equipment_types SET name = :name WHERE id = :equipmentTypeId")
    suspend fun renameEquipmentType(equipmentTypeId: Int, name: String): Int

    @Query("UPDATE equipment_types SET loadType = :loadType WHERE id = :equipmentTypeId")
    suspend fun setLoadType(equipmentTypeId: Int, loadType: LoadType): Int

    @Query("SELECT COUNT(*) FROM exercises WHERE equipmentTypeId = :equipmentTypeId AND isArchived = :areArchived")
    suspend fun countExercises(equipmentTypeId: Int, areArchived: Boolean): Int

    @Query("UPDATE equipment_types SET isArchived = 1 WHERE id = :equipmentTypeId")
    suspend fun archiveEquipmentType(equipmentTypeId: Int): Int

    @Query("DELETE FROM equipment_types WHERE id = :equipmentTypeId")
    suspend fun deleteEquipmentTypeRow(equipmentTypeId: Int): Int

    /** Lo borra, o lo archiva si queda algún ejercicio archivado con él. Si se usa en alguno activo, no hace nada. */
    @Transaction
    suspend fun removeEquipmentType(equipmentTypeId: Int) {
        if (countExercises(equipmentTypeId, areArchived = false) > 0) return
        if (countExercises(equipmentTypeId, areArchived = true) > 0) archiveEquipmentType(equipmentTypeId)
        else deleteEquipmentTypeRow(equipmentTypeId)
    }

    @Query("SELECT * FROM routines WHERE isArchived = 0")
    fun getActiveRoutines(): Flow<List<Routine>>

    @Query("SELECT * FROM routines WHERE id = :routineId")
    suspend fun getRoutineById(routineId: Int): Routine?

    @Query("UPDATE routines SET name = :name WHERE id = :routineId")
    suspend fun renameRoutine(routineId: Int, name: String): Int

    /** Agrega el día si no estaba y lo quita si estaba. */
    @Query("UPDATE routines SET weekDays = (weekDays | :day) - (weekDays & :day) WHERE id = :routineId")
    suspend fun toggleWeekDay(routineId: Int, day: Int): Int

    @Transaction
    @Query("SELECT * FROM routine_exercises WHERE routineId = :routineId ORDER BY orderIndex, id")
    fun getExercisesWithDetailsForRoutine(routineId: Int): Flow<List<RoutineExerciseWithExercise>>

    @Query("SELECT COALESCE(MAX(orderIndex), 0) FROM routine_exercises WHERE routineId = :routineId")
    suspend fun getLastOrderIndex(routineId: Int): Int

    /** Agrega el ejercicio al final de la rutina. */
    @Transaction
    suspend fun addExercise(routineId: Int, exerciseId: Int, sets: Int, reps: Int) {
        val order = getLastOrderIndex(routineId) + 1
        insertRoutineExercise(
            RoutineExercise(routineId = routineId, exerciseId = exerciseId, targetSets = sets, targetReps = reps, orderIndex = order)
        )
    }

    @Delete
    suspend fun deleteRoutineExercise(routineExercise: RoutineExercise): Int

    // Suman sobre el valor guardado, y no sobre el que se ve, para no perder pasos al ir rápido.
    @Query("UPDATE routine_exercises SET targetSets = MIN(MAX(targetSets + :change, 1), :max) WHERE id = :id")
    suspend fun changeTargetSets(id: Int, change: Int, max: Int): Int

    @Query("UPDATE routine_exercises SET targetReps = MIN(MAX(targetReps + :change, 1), :max) WHERE id = :id")
    suspend fun changeTargetReps(id: Int, change: Int, max: Int): Int

    @Query("UPDATE routine_exercises SET targetReps = :reps WHERE routineId = :routineId AND exerciseId = :exerciseId")
    suspend fun setTargetReps(routineId: Int, exerciseId: Int, reps: Int): Int

    /** Corrige el objetivo que dejó una sesión, salvo que se haya cambiado a mano o haya habido otra después. */
    @Query(
        """
        UPDATE routine_exercises SET targetReps = :after
        WHERE exerciseId = :exerciseId AND targetReps = :before
        AND routineId = (SELECT routineId FROM workout_sessions WHERE id = :sessionId)
        AND NOT EXISTS (
            SELECT 1 FROM set_records s JOIN workout_sessions ws ON ws.id = s.sessionId
            WHERE s.exerciseId = :exerciseId AND ws.id > :sessionId AND ws.routineId = routine_exercises.routineId
        )
        """
    )
    suspend fun correctTargetReps(sessionId: Int, exerciseId: Int, before: Int, after: Int): Int

    @Query("UPDATE routine_exercises SET orderIndex = :orderIndex WHERE id = :id")
    suspend fun setOrderIndex(id: Int, orderIndex: Int): Int

    /** Deja los ejercicios de una rutina en el orden de [ids]. */
    @Transaction
    suspend fun reorderExercises(ids: List<Int>) = ids.forEachIndexed { index, id -> setOrderIndex(id, index + 1) }

    // --- Ejercicios ---
    @Query("SELECT * FROM exercises WHERE isArchived = 0")
    fun getActiveExercises(): Flow<List<Exercise>>

    @Query("UPDATE exercises SET name = :name WHERE id = :exerciseId")
    suspend fun renameExercise(exerciseId: Int, name: String): Int

    @Query("UPDATE exercises SET equipmentTypeId = :equipmentTypeId WHERE id = :exerciseId")
    suspend fun setExerciseEquipment(exerciseId: Int, equipmentTypeId: Int): Int

    @Query("UPDATE exercises SET isUnilateral = :isUnilateral WHERE id = :exerciseId")
    suspend fun setExerciseUnilateral(exerciseId: Int, isUnilateral: Boolean): Int

    @Query("DELETE FROM routine_exercises WHERE exerciseId = :exerciseId")
    suspend fun removeExerciseFromRoutines(exerciseId: Int): Int

    @Query("SELECT COUNT(*) FROM set_records WHERE exerciseId = :exerciseId")
    suspend fun countSets(exerciseId: Int): Int

    @Query("UPDATE exercises SET isArchived = 1 WHERE id = :exerciseId")
    suspend fun archiveExercise(exerciseId: Int): Int

    @Query("DELETE FROM exercises WHERE id = :exerciseId")
    suspend fun deleteExerciseRow(exerciseId: Int): Int

    /** Lo quita de las rutinas y lo borra, o lo archiva si tiene series registradas. */
    @Transaction
    suspend fun removeExercise(exerciseId: Int) {
        removeExerciseFromRoutines(exerciseId)
        if (countSets(exerciseId) > 0) archiveExercise(exerciseId) else deleteExerciseRow(exerciseId)
    }

    // --- Borrar rutinas ---
    @Query("DELETE FROM workout_sessions WHERE routineId = :routineId AND id NOT IN (SELECT sessionId FROM set_records)")
    suspend fun deleteEmptySessions(routineId: Int): Int

    @Query("SELECT COUNT(*) FROM workout_sessions WHERE routineId = :routineId")
    suspend fun countSessions(routineId: Int): Int

    @Query("UPDATE routines SET isArchived = 1 WHERE id = :routineId")
    suspend fun archiveRoutine(routineId: Int): Int

    @Query("DELETE FROM routines WHERE id = :routineId")
    suspend fun deleteRoutineRow(routineId: Int): Int

    /** Borra la rutina, o la archiva si tiene series registradas para no perder el historial. */
    @Transaction
    suspend fun removeRoutine(routineId: Int) {
        deleteEmptySessions(routineId)
        if (countSessions(routineId) > 0) archiveRoutine(routineId) else deleteRoutineRow(routineId)
    }
}
