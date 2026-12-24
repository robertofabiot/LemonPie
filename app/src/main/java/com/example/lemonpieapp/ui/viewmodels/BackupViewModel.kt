package com.example.lemonpieapp.ui.viewmodels

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemonpieapp.data.Backup
import com.example.lemonpieapp.data.BackupStore
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BackupViewModel @Inject constructor(
    @ApplicationContext context: Context,
    private val store: BackupStore
) : ViewModel() {

    private val files = context.contentResolver

    private val _notice = MutableStateFlow<String?>(null)

    /** Cómo salió lo último que se hizo. */
    val notice: StateFlow<String?> = _notice

    private val _found = MutableStateFlow<Backup?>(null)

    /** El respaldo que se eligió, a la espera de que se confirme. */
    val found: StateFlow<Backup?> = _found

    fun export(file: Uri) {
        viewModelScope.launch {
            // "wt" vacía el archivo primero, por si se eligió reemplazar uno más largo.
            val saved = orNull { files.openOutputStream(file, "wt")?.use { store.export(it) } }
            _notice.value = if (saved != null) "Datos exportados." else "No se pudo guardar el archivo."
        }
    }

    /** Lee el archivo y, si es un respaldo, lo deja en [found]. Todavía no cambia nada. */
    fun open(file: Uri) {
        viewModelScope.launch {
            _found.value = orNull { files.openInputStream(file)?.use { store.read(it) } }
            _notice.value = if (_found.value != null) null else "Ese archivo no es un respaldo de LemonPie, o está dañado."
        }
    }

    fun restore(backup: Backup) {
        viewModelScope.launch {
            val restored = orNull { store.restore(backup) }
            _notice.value = if (restored != null) "Datos importados." else "No se pudieron importar los datos."
        }
    }

    fun discard() {
        _found.value = null
    }

    fun clearNotice() {
        _notice.value = null
    }

    /** El archivo puede estar en otra app o en la nube, y cada una falla a su manera. */
    private suspend fun <T> orNull(action: suspend () -> T?): T? = try {
        action()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }
}
