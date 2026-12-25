package com.example.lemonpieapp.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.lemonpieapp.data.entities.LastSet
import com.example.lemonpieapp.data.entities.PastWorkout
import com.example.lemonpieapp.data.entities.SetRecord
import com.example.lemonpieapp.data.entities.SetWithExercise
import com.example.lemonpieapp.data.entities.WorkoutSession
import kotlinx.coroutines.flow.Flow

@Dao
@JvmSuppressWildcards
interface WorkoutDao {
    /** Hace varios cambios como si fueran uno: o quedan todos o ninguno, y nada se mete en el medio. */
    @Transaction
    suspend fun inTransaction(changes: suspend () -> Unit) = changes()

    @Insert
    suspend fun insertSession(session: WorkoutSession): Long

    @Query("SELECT * FROM workout_sessions ORDER BY id")
    suspend fun getSessions(): List<WorkoutSession>

    /** Las sesiones empezadas desde [since], de la más nueva a la más vieja. */
    @Query("SELECT * FROM workout_sessions WHERE startedAt >= :since ORDER BY id DESC")
    fun getSessionsSince(since: Long): Flow<List<WorkoutSession>>

    /** Los entrenamientos con alguna serie, del más nuevo al más viejo. También los de rutinas archivadas. */
    @Query(
        """
        SELECT ws.id, r.name AS routineName, ws.startedAt FROM workout_sessions ws JOIN routines r ON r.id = ws.routineId
        WHERE ws.id IN (SELECT sessionId FROM set_records) ORDER BY ws.id DESC
        """
    )
    fun getPastWorkouts(): Flow<List<PastWorkout>>

    @Query("SELECT * FROM set_records WHERE sessionId = :sessionId ORDER BY id")
    suspend fun getSets(sessionId: Int): List<SetRecord>

    /** Las series de un entrenamiento con su ejercicio, en el orden en que se anotaron. */
    @Transaction
    @Query("SELECT * FROM set_records WHERE sessionId = :sessionId ORDER BY id")
    fun getSetsWithExercise(sessionId: Int): Flow<List<SetWithExercise>>

    @Transaction
    @Query("SELECT * FROM set_records WHERE id = :setId")
    suspend fun getSetWithExercise(setId: Int): SetWithExercise?

    @Query("UPDATE workout_sessions SET finishedAt = :finishedAt WHERE id = :sessionId")
    suspend fun finishSession(sessionId: Int, finishedAt: Long): Int

    @Insert
    suspend fun insertSetRecord(setRecord: SetRecord): Long

    @Update
    suspend fun updateSetRecord(setRecord: SetRecord): Int

    @Delete
    suspend fun deleteSetRecord(setRecord: SetRecord): Int

    @Query("DELETE FROM workout_sessions WHERE id = :sessionId AND id NOT IN (SELECT sessionId FROM set_records)")
    suspend fun deleteSessionIfEmpty(sessionId: Int): Int

    @Query("SELECT * FROM set_records WHERE sessionId = :sessionId AND exerciseId = :exerciseId ORDER BY setNumber")
    suspend fun getSetsForExerciseInSession(sessionId: Int, exerciseId: Int): List<SetRecord>

    /**
     * Las series de la última sesión de cada ejercicio de la rutina: la última hecha en esa rutina
     * o, si no hay ninguna, en cualquier otra. No cuenta [openSessionId], la que está en curso.
     * Las placas no se comparan con kilos, así que si hay de las dos trae la última sesión de cada una.
     */
    @Query(
        """
        SELECT s.*, s.sessionId = (
            SELECT MIN(sessionId) FROM set_records WHERE exerciseId = s.exerciseId AND (unit = 'STACK') = kind.isStack
        ) AS wasFirstTime
        FROM routine_exercises re JOIN (SELECT 0 AS isStack UNION ALL SELECT 1) kind
        JOIN set_records s ON s.exerciseId = re.exerciseId AND (s.unit = 'STACK') = kind.isStack
        WHERE re.routineId = :routineId AND s.sessionId = (
            SELECT ws.id FROM workout_sessions ws JOIN set_records r ON r.sessionId = ws.id
            WHERE r.exerciseId = re.exerciseId AND (r.unit = 'STACK') = kind.isStack AND ws.id != :openSessionId
            ORDER BY ws.routineId = :routineId DESC, ws.id DESC LIMIT 1
        )
        ORDER BY s.setNumber
        """
    )
    fun getLastSets(routineId: Int, openSessionId: Int): Flow<List<LastSet>>
}
