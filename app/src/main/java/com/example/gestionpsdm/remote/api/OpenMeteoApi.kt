
package com.example.gestionpsdm.remote.api

import com.example.gestionpsdm.remote.dto.ClimaResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoApi {

    @GET("v1/forecast")
    suspend fun obtenerPronostico(
        @Query("latitude")
        latitud: Double,

        @Query("longitude")
        longitud: Double,

        @Query("daily")
        variables: String,

        @Query("timezone")
        zonaHoraria: String,

        @Query("forecast_days")
        dias: Int
    ): ClimaResponse
}
