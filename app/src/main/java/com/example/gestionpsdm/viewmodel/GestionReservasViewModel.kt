package com.example.gestionpsdm.viewmodel

import com.example.gestionpsdm.model.*
import com.example.gestionpsdm.repository.ReservasRoomRepository

class GestionReservasViewModel(private val repository: ReservasRoomRepository) : PantallaRemotaViewModel<List<Reserva>>() {
    override suspend fun leer() = repository.todas()
    fun cambiarEstado(id: String, estado: EstadoReserva, resultado: (Boolean) -> Unit) =
        modificar({ resultado(it == null) }) {
            if (estado == EstadoReserva.APROBADA) repository.aprobar(id) else repository.rechazar(id)
        }
    fun rechazarImpago(id: String, resultado: (Boolean) -> Unit) =
        modificar({ resultado(it == null) }) { repository.rechazarImpago(id) }
}
