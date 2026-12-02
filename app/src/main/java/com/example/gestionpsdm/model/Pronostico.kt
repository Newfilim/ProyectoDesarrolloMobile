package com.example.gestionpsdm.model

data class Pronostico(
    val fecha: String,
    val temperaturaMaxima: Double?,
    val temperaturaMinima: Double?,
    val codigoClima: Int?,
    val probabilidadPrecipitacion: Int?,
    val velocidadViento: Double?
)