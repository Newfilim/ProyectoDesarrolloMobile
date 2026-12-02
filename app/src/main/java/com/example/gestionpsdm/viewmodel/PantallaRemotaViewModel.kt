package com.example.gestionpsdm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gestionpsdm.remote.client.mensaje
import com.example.gestionpsdm.repository.Lectura
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EstadoRemoto<T>(val datos: T? = null, val ocupado: Boolean = false, val aviso: String? = null, val guardado: Long? = null)

abstract class PantallaRemotaViewModel<T> : ViewModel() {
    private val actual = MutableStateFlow(EstadoRemoto<T>())
    val pantalla = actual.asStateFlow()
    protected abstract suspend fun leer(): Lectura<T>

    fun actualizar() {
        if (actual.value.ocupado) return
        actual.value = actual.value.copy(ocupado = true)
        viewModelScope.launch { refrescar() }
    }

    private suspend fun refrescar(aviso: String? = null) {
        try {
            val lectura = leer()
            val mensaje = if (aviso != null && lectura.guardado != null) "$aviso La lectura actual falló." else aviso
            actual.value = EstadoRemoto(lectura.datos, aviso = mensaje, guardado = lectura.guardado)
        } catch (e: Exception) {
            actual.value = EstadoRemoto(aviso = listOfNotNull(aviso, e.mensaje()).joinToString(" "))
        }
    }

    protected fun modificar(alTerminar: (String?) -> Unit = {}, accion: suspend () -> Unit) {
        if (actual.value.ocupado) {
            alTerminar("Hay una operación en curso.")
            return
        }
        if (actual.value.guardado != null || actual.value.datos == null) {
            actual.value = actual.value.copy(aviso = "Actualiza los datos antes de continuar.")
            alTerminar("Actualiza los datos antes de continuar.")
            return
        }
        actual.value = actual.value.copy(ocupado = true)
        viewModelScope.launch {
            val error = try {
                accion()
                null
            } catch (e: Exception) {
                e.mensaje(escritura = true)
            }
            refrescar(error ?: "Cambio confirmado por el servidor.")
            alTerminar(error)
        }
    }
}
