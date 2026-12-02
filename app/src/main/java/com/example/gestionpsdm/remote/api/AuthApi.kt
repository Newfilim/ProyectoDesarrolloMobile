
package com.example.gestionpsdm.remote.api

import com.example.gestionpsdm.remote.dto.LoginRequest
import com.example.gestionpsdm.remote.dto.LoginResponse
import com.example.gestionpsdm.remote.dto.UsuarioResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApi {

    @POST("api/auth/login")
    suspend fun login(
        @Body solicitud: LoginRequest
    ): Response<LoginResponse>

    @GET("api/auth/me")
    suspend fun obtenerUsuarioActual(
        @Header("Authorization") token: String
    ): Response<UsuarioResponse>
}
