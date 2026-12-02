package com.example.gestionpsdm.remote.dto

data class LoginResponse (
    val token: String,
    val tipoToken: String,
    val expiraEn: Long,
    val usuario: UsuarioResponse
)