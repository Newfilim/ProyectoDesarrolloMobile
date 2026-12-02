package com.example.gestionpsdm.repository

import com.example.gestionpsdm.remote.api.UsuariosApi
import com.example.gestionpsdm.remote.dto.*

class UsuariosRepository(private val api: UsuariosApi) {
    suspend fun usuarios() = api.listar().map { it.modelo() }
    suspend fun crear(datos: CrearUsuario) { api.crear(datos).modelo() }
    suspend fun editar(id: String, datos: EditarUsuario) { api.editar(id, datos).modelo() }
    suspend fun estado(id: String, activo: Boolean) { api.estado(id, EstadoUsuario(activo)).modelo() }
}
