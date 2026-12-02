
package com.example.gestionpsdm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gestionpsdm.model.EstadoClima
import com.example.gestionpsdm.repository.ClimaRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ClimaViewModel(
    private val repository: ClimaRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoClima())

    val estado = _estado.asStateFlow()

    private var consultaActual: Job? = null

    fun consultarPronostico(fecha: String) {

        consultaActual?.cancel()

        _estado.value = EstadoClima(
            fecha = fecha,
            cargando = true
        )

        consultaActual = viewModelScope.launch {

            try {

                val pronostico =
                    repository.obtenerPronostico(fecha)

                ensureActive()

                if (pronostico == null) {

                    _estado.value = EstadoClima(
                        fecha = fecha,
                        mensaje = "No hay pronóstico disponible para esta fecha."
                    )

                } else {

                    _estado.value = EstadoClima(
                        fecha = fecha,
                        pronostico = pronostico
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                ensureActive()

                _estado.value = EstadoClima(
                    fecha = fecha,
                    mensaje = "No se pudo consultar el pronóstico meteorológico."
                )
            }
        }
    }

    fun limpiarPronostico() {

        consultaActual?.cancel()

        _estado.value = EstadoClima()
    }
}
