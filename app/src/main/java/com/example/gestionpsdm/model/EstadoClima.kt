package com.example.gestionpsdm.model

data class EstadoClima(
    val fecha: String? = null,
    val cargando: Boolean = false,
    val pronostico: Pronostico? = null,
    val mensaje: String? = null
)