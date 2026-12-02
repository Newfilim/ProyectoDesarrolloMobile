
package com.example.gestionpsdm.remote.dto

import com.google.gson.annotations.SerializedName

data class ClimaResponse(
    val daily: ClimaDiarioResponse?
)

data class ClimaDiarioResponse(
    val time: List<String>?,

    @SerializedName("temperature_2m_max")
    val temperaturaMaxima: List<Double?>?,

    @SerializedName("temperature_2m_min")
    val temperaturaMinima: List<Double?>?,

    @SerializedName("weather_code")
    val codigoClima: List<Int?>?,

    @SerializedName("precipitation_probability_max")
    val probabilidadPrecipitacion: List<Int?>?,

    @SerializedName("wind_speed_10m_max")
    val velocidadViento: List<Double?>?
)
