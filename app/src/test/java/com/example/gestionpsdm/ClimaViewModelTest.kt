
package com.example.gestionpsdm

import com.example.gestionpsdm.model.EstadoClima
import com.example.gestionpsdm.model.Pronostico
import com.example.gestionpsdm.repository.ClimaRepository
import com.example.gestionpsdm.viewmodel.ClimaViewModel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ClimaViewModelTest : FunSpec({

    val pronostico = Pronostico(
        fecha = "2026-12-06",
        temperaturaMaxima = 27.0,
        temperaturaMinima = 15.0,
        codigoClima = 2,
        probabilidadPrecipitacion = 10,
        velocidadViento = 12.0
    )

    test("Gestiona el estado inicial, carga y respuesta exitosa") {
        runTest {

            Dispatchers.setMain(
                StandardTestDispatcher(testScheduler)
            )

            try {

                val repository = mockk<ClimaRepository>()

                coEvery {
                    repository.obtenerPronostico("2026-12-06")
                } coAnswers {
                    delay(3000)
                    pronostico
                }

                val viewModel = ClimaViewModel(repository)

                viewModel.estado.value shouldBe EstadoClima()

                viewModel.consultarPronostico("2026-12-06")

                runCurrent()

                viewModel.estado.value.cargando shouldBe true
                viewModel.estado.value.pronostico shouldBe null

                advanceUntilIdle()

                viewModel.estado.value.cargando shouldBe false
                viewModel.estado.value.fecha shouldBe "2026-12-06"
                viewModel.estado.value.pronostico shouldBe pronostico
                viewModel.estado.value.mensaje shouldBe null

            } finally {
                Dispatchers.resetMain()
            }
        }
    }

    test("Informa cuando no existe pronostico") {
        runTest {

            Dispatchers.setMain(
                StandardTestDispatcher(testScheduler)
            )

            try {

                val repository = mockk<ClimaRepository>()

                coEvery {
                    repository.obtenerPronostico("2027-01-15")
                } returns null

                val viewModel = ClimaViewModel(repository)

                viewModel.consultarPronostico("2027-01-15")

                advanceUntilIdle()

                viewModel.estado.value.cargando shouldBe false
                viewModel.estado.value.pronostico shouldBe null

                viewModel.estado.value.mensaje shouldBe
                        "No hay pronóstico disponible para esta fecha."

            } finally {
                Dispatchers.resetMain()
            }
        }
    }

    test("Gestiona correctamente los errores de conexion") {
        runTest {

            Dispatchers.setMain(
                StandardTestDispatcher(testScheduler)
            )

            try {

                val repository = mockk<ClimaRepository>()

                coEvery {
                    repository.obtenerPronostico("2026-12-06")
                } coAnswers {
                    delay(2000)
                    throw IOException("Sin conexion")
                }

                val viewModel = ClimaViewModel(repository)

                viewModel.consultarPronostico("2026-12-06")

                advanceUntilIdle()

                viewModel.estado.value.cargando shouldBe false
                viewModel.estado.value.pronostico shouldBe null

                viewModel.estado.value.mensaje shouldBe
                        "No se pudo consultar el pronóstico meteorológico."

            } finally {
                Dispatchers.resetMain()
            }
        }
    }

    test("Cancela la consulta anterior al cambiar de fecha") {
        runTest {

            Dispatchers.setMain(
                StandardTestDispatcher(testScheduler)
            )

            try {

                val repository = mockk<ClimaRepository>()

                val segundoPronostico = pronostico.copy(
                    fecha = "2026-12-07",
                    temperaturaMaxima = 30.0
                )

                var primeraConsultaCancelada = false

                coEvery {
                    repository.obtenerPronostico("2026-12-06")
                } coAnswers {

                    try {
                        delay(5000)
                        pronostico
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        primeraConsultaCancelada = true
                        throw e
                    }
                }

                coEvery {
                    repository.obtenerPronostico("2026-12-07")
                } coAnswers {
                    delay(1000)
                    segundoPronostico
                }

                val viewModel = ClimaViewModel(repository)

                viewModel.consultarPronostico("2026-12-06")

                runCurrent()

                viewModel.consultarPronostico("2026-12-07")

                advanceUntilIdle()

                primeraConsultaCancelada shouldBe true
                viewModel.estado.value.fecha shouldBe "2026-12-07"

                viewModel.estado.value.pronostico shouldBe
                        segundoPronostico

                viewModel.estado.value.cargando shouldBe false
                viewModel.estado.value.mensaje shouldBe null

                coVerify(exactly = 1) {
                    repository.obtenerPronostico("2026-12-06")
                }

                coVerify(exactly = 1) {
                    repository.obtenerPronostico("2026-12-07")
                }

            } finally {
                Dispatchers.resetMain()
            }
        }
    }

    test("Limpiar pronostico cancela la consulta y reinicia el estado") {
        runTest {

            Dispatchers.setMain(
                StandardTestDispatcher(testScheduler)
            )

            try {

                val repository = mockk<ClimaRepository>()

                coEvery {
                    repository.obtenerPronostico("2026-12-06")
                } coAnswers {
                    delay(5000)
                    pronostico
                }

                val viewModel = ClimaViewModel(repository)

                viewModel.consultarPronostico("2026-12-06")

                runCurrent()

                viewModel.limpiarPronostico()

                advanceUntilIdle()

                viewModel.estado.value shouldBe EstadoClima()

            } finally {
                Dispatchers.resetMain()
            }
        }
    }
})
