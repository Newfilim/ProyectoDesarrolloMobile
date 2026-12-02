
package com.example.gestionpsdm

import com.example.gestionpsdm.remote.api.OpenMeteoApi
import com.example.gestionpsdm.remote.dto.ClimaResponse
import com.example.gestionpsdm.remote.dto.ClimaDiarioResponse
import com.example.gestionpsdm.repository.ClimaRepository
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.assertions.throwables.shouldThrow
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import java.io.IOException

class ClimaRepositoryTest : FunSpec({

    val datos = ClimaDiarioResponse(
        time = listOf("2026-12-06", "2026-12-07"),
        temperaturaMaxima = listOf(27.0, 30.0),
        temperaturaMinima = listOf(15.0, 17.0),
        codigoClima = listOf(2, 0),
        probabilidadPrecipitacion = listOf(10, 0),
        velocidadViento = listOf(12.0, 15.0)
    )

    test("Obtiene el pronostico de la fecha seleccionada") {
        runTest {

            val api = mockk<OpenMeteoApi>()

            coEvery {
                api.obtenerPronostico(
                    any(), any(), any(), any(), any()
                )
            } returns ClimaResponse(datos)

            val repository = ClimaRepository(
                api, -33.45, -70.66
            )

            val resultado =
                repository.obtenerPronostico("2026-12-07")

            resultado?.fecha shouldBe "2026-12-07"
            resultado?.temperaturaMaxima shouldBe 30.0
            resultado?.temperaturaMinima shouldBe 17.0
            resultado?.codigoClima shouldBe 0
            resultado?.probabilidadPrecipitacion shouldBe 0
            resultado?.velocidadViento shouldBe 15.0

            coVerify(exactly = 1) {
                api.obtenerPronostico(
                    -33.45,
                    -70.66,
                    "temperature_2m_max," +
                            "temperature_2m_min," +
                            "weather_code," +
                            "precipitation_probability_max," +
                            "wind_speed_10m_max",
                    "America/Santiago",
                    16
                )
            }
        }
    }

    test("Devuelve null cuando la fecha no existe") {
        runTest {

            val api = mockk<OpenMeteoApi>()

            coEvery {
                api.obtenerPronostico(
                    any(), any(), any(), any(), any()
                )
            } returns ClimaResponse(datos)

            val repository = ClimaRepository(
                api, -33.45, -70.66
            )

            repository.obtenerPronostico("2027-01-15") shouldBe null
        }
    }

    test("Devuelve null cuando no existen datos diarios") {
        runTest {

            val api = mockk<OpenMeteoApi>()

            coEvery {
                api.obtenerPronostico(
                    any(), any(), any(), any(), any()
                )
            } returns ClimaResponse(null)

            val repository = ClimaRepository(
                api, -33.45, -70.66
            )

            repository.obtenerPronostico("2026-12-06") shouldBe null
        }
    }

    test("Devuelve null cuando la lista de fechas es nula") {
        runTest {

            val api = mockk<OpenMeteoApi>()

            coEvery {
                api.obtenerPronostico(
                    any(), any(), any(), any(), any()
                )
            } returns ClimaResponse(
                datos.copy(time = null)
            )

            val repository = ClimaRepository(
                api, -33.45, -70.66
            )

            repository.obtenerPronostico("2026-12-06") shouldBe null
        }
    }

    test("Procesa listas incompletas sin lanzar excepciones") {
        runTest {

            val api = mockk<OpenMeteoApi>()

            val datosIncompletos = datos.copy(
                temperaturaMaxima = listOf(27.0),
                temperaturaMinima = null,
                codigoClima = emptyList(),
                probabilidadPrecipitacion = listOf(10, null),
                velocidadViento = null
            )

            coEvery {
                api.obtenerPronostico(
                    any(), any(), any(), any(), any()
                )
            } returns ClimaResponse(datosIncompletos)

            val repository = ClimaRepository(
                api, -33.45, -70.66
            )

            val resultado =
                repository.obtenerPronostico("2026-12-07")

            resultado?.fecha shouldBe "2026-12-07"
            resultado?.temperaturaMaxima shouldBe null
            resultado?.temperaturaMinima shouldBe null
            resultado?.codigoClima shouldBe null
            resultado?.probabilidadPrecipitacion shouldBe null
            resultado?.velocidadViento shouldBe null
        }
    }

    test("Propaga los errores de conexion") {
        runTest {

            val api = mockk<OpenMeteoApi>()

            coEvery {
                api.obtenerPronostico(
                    any(), any(), any(), any(), any()
                )
            } throws IOException("Sin conexion")

            val repository = ClimaRepository(
                api, -33.45, -70.66
            )

            shouldThrow<IOException> {
                repository.obtenerPronostico("2026-12-06")
            }
        }
    }
})
