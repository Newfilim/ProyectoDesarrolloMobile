package com.example.gestionpsdm.repository

import com.example.gestionpsdm.model.Espacio
import com.example.gestionpsdm.remote.api.ReservasApi
import com.example.gestionpsdm.remote.dto.EstadoEspacio
import com.google.gson.reflect.TypeToken

class EspaciosRoomRepository(private val api: ReservasApi, private val cache: CacheRepository) {
    suspend fun espacios() = cache.leer("espacios", object : TypeToken<List<Espacio>>() {}) { api.espacios().map { it.modelo() } }
    suspend fun cambiarEstado(id: String, habilitado: Boolean) { api.habilitar(id, EstadoEspacio(habilitado)).modelo() }
}
