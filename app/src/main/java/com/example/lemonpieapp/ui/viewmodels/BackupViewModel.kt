package com.example.lemonpieapp.ui.viewmodels

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

    fun export(file: Uri) {
        viewModelScope.launch {
            // "wt" vacía el archivo primero, por si se eligió reemplazar uno más largo.
            val saved = orNull { files.openOutputStream(file, "wt")?.use { store.export(it) } }
            _notice.value = if (saved != null) "Datos exportados." else "No se pudo guardar el archivo."
        }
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
