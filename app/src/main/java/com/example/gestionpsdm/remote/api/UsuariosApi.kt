package com.example.gestionpsdm.remote.api

import com.example.gestionpsdm.remote.dto.*
import retrofit2.http.*

interface UsuariosApi {
    @GET("api/usuarios")
    suspend fun listar(): List<UsuarioResponse>

    @GET("api/usuarios/{id}")
    suspend fun consultar(@Path("id") id: String): UsuarioResponse

    @POST("api/usuarios")
    suspend fun crear(@Body datos: CrearUsuario): UsuarioResponse

    @PUT("api/usuarios/{id}")
    suspend fun editar(@Path("id") id: String, @Body datos: EditarUsuario): UsuarioResponse

    @PATCH("api/usuarios/{id}/estado")
    suspend fun estado(@Path("id") id: String, @Body datos: EstadoUsuario): UsuarioResponse
}
