package com.example.gestionpsdm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gestionpsdm.model.ReservaFormularioUiState
import com.example.gestionpsdm.repository.ReservasRoomRepository
import com.example.gestionpsdm.remote.client.mensaje
import com.example.gestionpsdm.utils.FechasApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Date

class ReservaViewModel(private val repository: ReservasRoomRepository) : ViewModel() {
    private val actual = MutableStateFlow(ReservaFormularioUiState())
    val estado = actual.asStateFlow()
    private val enviando = MutableStateFlow(false)
    val guardando = enviando.asStateFlow()
    private var consulta = 0

    suspend fun observarFecha(idEspacio: String, fecha: String?) {
        val turno = ++consulta
        actual.value = ReservaFormularioUiState(fecha = fecha, cargando = fecha != null)
        if (fecha == null) return
        try {
            val bloques = repository.disponibilidad(idEspacio, FechasApi.aIso(fecha))
            if (turno == consulta) actual.value = actual.value.copy(bloques = bloques, cargando = false)
        } catch (e: Exception) {
            val mensaje = e.mensaje()
            if (turno == consulta) actual.value = actual.value.copy(cargando = false, error = mensaje)
        }
    }

    fun seleccionarBloque(indice: Int): Boolean {
        val anterior = actual.value
        actual.value = anterior.seleccionar(indice)
        return anterior !== actual.value
    }

    fun limpiarSeleccion() { actual.value = actual.value.copy(seleccion = null) }

    fun registrarReserva(idEspacio: String, resultado: (Boolean, String) -> Unit) {
        val datos = actual.value
        val rango = datos.seleccion ?: return
        val fecha = datos.fecha ?: return
        if (enviando.value || !datos.rangoDisponible) return
        val primero = datos.bloques[rango.first]
        val inicio = primero.inicioUtc ?: return
        val fin = datos.bloques[rango.last].finUtc ?: return
        enviando.value = true
        viewModelScope.launch {
            try {
                val error = try {
                    if (!primero.inicio.after(Date())) "El bloque ya comenzó." else {
                        repository.solicitar(idEspacio, fecha, inicio, fin)
                        null
                    }
                } catch (e: Exception) { e.mensaje(escritura = true) }
                val aviso = try {
                    repository.propias().let { if (it.guardado != null) " Revisa Mis reservas al recuperar conexión." else "" }
                } catch (e: Exception) { " Revisa Mis reservas. " + e.mensaje() }
                if (actual.value.fecha == fecha) observarFecha(idEspacio, fecha)
                resultado(error == null, (error ?: "Solicitud confirmada por el servidor.") + aviso)
            } finally { enviando.value = false }
        }
    }
}
