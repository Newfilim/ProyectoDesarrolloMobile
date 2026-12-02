
package com.example.gestionpsdm.repository

import com.example.gestionpsdm.model.Pronostico
import com.example.gestionpsdm.remote.api.OpenMeteoApi

class ClimaRepository(
    private val api: OpenMeteoApi,
    private val latitud: Double,
    private val longitud: Double
) {

    suspend fun obtenerPronostico(fecha: String): Pronostico? {

        val respuesta = api.obtenerPronostico(
            latitud = latitud,
            longitud = longitud,
            variables = "temperature_2m_max," +
                    "temperature_2m_min," +
                    "weather_code," +
                    "precipitation_probability_max," +
                    "wind_speed_10m_max",
            zonaHoraria = "America/Santiago",
            dias = 16
        )

        val datos = respuesta.daily ?: return null

        val fechas = datos.time ?: return null

        val indice = fechas.indexOf(fecha)

        if (indice == -1) {
            return null
        }

        return Pronostico(
            fecha = fecha,
            temperaturaMaxima =
                datos.temperaturaMaxima?.getOrNull(indice),
            temperaturaMinima =
                datos.temperaturaMinima?.getOrNull(indice),
            codigoClima =
                datos.codigoClima?.getOrNull(indice),
            probabilidadPrecipitacion =
                datos.probabilidadPrecipitacion?.getOrNull(indice),
            velocidadViento =
                datos.velocidadViento?.getOrNull(indice)
        )
    }
}
