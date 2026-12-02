package com.example.gestionpsdm.remote.dto

data class UsuarioResponse(
    val id: String,
    val nombre: String,
    val correo: String,
    val rol: String,
    val activo: Boolean?
)
