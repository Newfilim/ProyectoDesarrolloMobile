
package com.example.gestionpsdm.repository

import com.example.gestionpsdm.remote.client.RetrofitClient
import com.example.gestionpsdm.remote.dto.LoginRequest
import com.example.gestionpsdm.remote.dto.LoginResponse
import com.example.gestionpsdm.remote.dto.UsuarioResponse
import retrofit2.Response

object AuthRemoteRepository {

    private val api = RetrofitClient.authApi

    suspend fun login(
        correo: String,
        contrasena: String
    ): Response<LoginResponse> {

        val solicitud = LoginRequest(
            correo = correo,
            contrasena = contrasena
        )

        return api.login(solicitud)
    }

    suspend fun obtenerUsuarioActual(
        token: String
    ): Response<UsuarioResponse> {

        return api.obtenerUsuarioActual("Bearer $token")
    }
}
