package com.example.gestionpsdm.viewmodel

import com.example.gestionpsdm.model.Espacio
import com.example.gestionpsdm.repository.EspaciosRoomRepository

class EspaciosViewModel(private val repository: EspaciosRoomRepository) : PantallaRemotaViewModel<List<Espacio>>() {
    override suspend fun leer() = repository.espacios()
    fun cambiarEstado(id: String, habilitado: Boolean) = modificar { repository.cambiarEstado(id, habilitado) }
}
