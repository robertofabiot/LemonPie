package com.example.lemonpieapp.data

import android.content.Context
import android.database.sqlite.SQLiteException
import androidx.room.Room
import com.example.lemonpieapp.data.entities.WeightUnit
import com.example.lemonpieapp.domain.MAX_STACK
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream
import kotlinx.serialization.json.encodeToStream
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject

/** Guarda todos los datos en un archivo y los recupera de él. */
@OptIn(ExperimentalSerializationApi::class)
class BackupStore @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: AppDatabase,
    private val settings: Settings
) {
    private val json = Json { encodeDefaults = true }

    suspend fun export(file: OutputStream, now: Long = System.currentTimeMillis()) = withContext(Dispatchers.IO) {
        json.encodeToStream(database.backupDao().read(AppDatabase.VERSION, now, settings.restSeconds.value), file)
    }

    /**
     * Lee un respaldo sin tocar los datos. Devuelve null si el archivo no es uno o si está dañado.
     * Un archivo cualquiera, como un video, se descarta al primer byte y no se carga entero.
     */
    suspend fun read(file: InputStream): Backup? = withContext(Dispatchers.IO) {
        try {
            json.decodeFromStream<Backup>(file).takeIf { it.isValid() && fits(it) }
        } catch (_: SerializationException) {
            null
        }
    }

    /** Reemplaza todos los datos de la app por los del respaldo. */
    suspend fun restore(backup: Backup) {
        database.backupDao().replaceAll(backup)
        settings.setRest(backup.restSeconds)
    }

    /** Los valores que la app no podría haber guardado, y que la base sí aceptaría. */
    private fun Backup.isValid() = version in 1..AppDatabase.VERSION &&
        gyms.count { it.isActive } <= 1 &&
        inventory.all { it.weightValue > 0 && (it.unit != WeightUnit.STACK || it.weightValue <= MAX_STACK) } &&
        routineExercises.all { it.targetSets > 0 && it.targetReps > 0 } &&
        sets.all { it.weightUsed >= 0 && it.repsCompleted >= 0 && it.targetReps > 0 && it.rir in 0..3 }

    /** Lo prueba en una base vacía en memoria, para saber si entra antes de borrar nada. */
    private suspend fun fits(backup: Backup): Boolean {
        val trial = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        return try {
            trial.backupDao().replaceAll(backup)
            true
        } catch (_: SQLiteException) {
            false
        } finally {
            trial.close()
        }
    }
}
