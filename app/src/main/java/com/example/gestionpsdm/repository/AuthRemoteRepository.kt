package com.example.gestionpsdm.repository

import com.example.gestionpsdm.remote.api.AuthApi
import com.example.gestionpsdm.remote.dto.LoginRequest
import com.example.gestionpsdm.remote.dto.LoginResponse
import com.example.gestionpsdm.remote.dto.UsuarioResponse
import retrofit2.Response

class AuthRemoteRepository(private val api: AuthApi) {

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
