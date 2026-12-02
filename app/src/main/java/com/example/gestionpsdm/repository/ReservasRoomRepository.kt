package com.example.gestionpsdm.repository

import com.example.gestionpsdm.model.Reserva
import com.example.gestionpsdm.remote.api.ReservasApi
import com.example.gestionpsdm.remote.dto.SolicitudReserva
import com.example.gestionpsdm.utils.FechasApi
import com.google.gson.reflect.TypeToken

class ReservasRoomRepository(private val api: ReservasApi, private val cache: CacheRepository) {
    private val lista = object : TypeToken<List<Reserva>>() {}
    suspend fun propias() = cache.leer("mis-reservas", lista) { api.propias().map { it.modelo() } }
    suspend fun todas() = cache.leer("reservas", lista) { api.todas().map { it.modelo() } }
    suspend fun disponibilidad(id: String, fecha: String) = api.disponibilidad(id, fecha).let { respuesta ->
        require(respuesta.espacioId == id && respuesta.fechaOperativa == fecha)
        val habilitado = requireNotNull(respuesta.habilitado)
        respuesta.bloques.map { it.modelo(habilitado) }
    }
    suspend fun solicitar(id: String, fecha: String, inicio: String, fin: String) {
        api.solicitar(SolicitudReserva(id, FechasApi.aIso(fecha), inicio, fin)).modelo()
    }
    suspend fun aprobar(id: String) { api.aprobar(id).modelo() }
    suspend fun rechazar(id: String) { api.rechazar(id).modelo() }
    suspend fun rechazarImpago(id: String) { api.impago(id).modelo() }
}
