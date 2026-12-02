
package com.example.gestionpsdm

import com.example.gestionpsdm.model.RolUsuario
import com.example.gestionpsdm.model.Usuario
import com.example.gestionpsdm.repository.UsuariosRepository
import com.example.gestionpsdm.viewmodel.GestionUsuariosViewModel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk
import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.advanceUntilIdle
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class GestionUsuariosViewModelTest : FunSpec({

    test("El ViewModel carga correctamente los usuarios") {

        runTest {

            val dispatcher = StandardTestDispatcher(testScheduler)

            Dispatchers.setMain(dispatcher)

            try {

                // Arrange
                val repository = mockk<UsuariosRepository>()

                val usuario = Usuario(
                    id = "000000000000000000000001",
                    nombre = "Residente de prueba",
                    correo = "residente@zaror.cl",
                    rol = RolUsuario.RESIDENTE,
                    activo = true
                )

                coEvery { repository.usuarios() } coAnswers {
                    delay(3000)
                    listOf(usuario)
                }

                val viewModel =
                    GestionUsuariosViewModel(repository)

                // Comprobar estado inicial
                viewModel.pantalla.value.ocupado shouldBe false
                viewModel.pantalla.value.datos shouldBe null

                // Act
                viewModel.actualizar()

                runCurrent()

                // Comprobar estado de carga
                viewModel.pantalla.value.ocupado shouldBe true
                viewModel.pantalla.value.datos shouldBe null

                advanceUntilIdle()

                // Assert
                viewModel.pantalla.value.ocupado shouldBe false
                viewModel.pantalla.value.datos shouldBe listOf(usuario)
                viewModel.pantalla.value.aviso shouldBe null

                testScheduler.currentTime shouldBe 3000L

                coVerify(exactly = 1) {
                    repository.usuarios()
                }

            } finally {

                Dispatchers.resetMain()
            }
        }
    }

    test("Error de conexión en el ViewModel") {

        runTest {

            val dispatcher = StandardTestDispatcher(testScheduler)

            Dispatchers.setMain(dispatcher)

            try {

                // Arrange
                val repository = mockk<UsuariosRepository>()

                coEvery { repository.usuarios() } coAnswers {
                    delay(2000)
                    throw IOException("Error de red")
                }

                val viewModel =
                    GestionUsuariosViewModel(repository)

                // Comprobar estado inicial
                viewModel.pantalla.value.ocupado shouldBe false
                viewModel.pantalla.value.datos shouldBe null

                // Act
                viewModel.actualizar()

                runCurrent()

                // Comprobar estado de carga
                viewModel.pantalla.value.ocupado shouldBe true
                viewModel.pantalla.value.datos shouldBe null

                advanceUntilIdle()

                // Assert
                viewModel.pantalla.value.ocupado shouldBe false
                viewModel.pantalla.value.datos shouldBe null
                viewModel.pantalla.value.aviso shouldBe
                        "No se pudo conectar con el servicio."

                testScheduler.currentTime shouldBe 2000L

                coVerify(exactly = 1) {
                    repository.usuarios()
                }

            } finally {

                Dispatchers.resetMain()
            }
        }
    }


    test("Impedir consultas simultaneas") {

        runTest {

            val dispatcher = StandardTestDispatcher(testScheduler)

            Dispatchers.setMain(dispatcher)

            try {

                // Arrange
                val repository = mockk<UsuariosRepository>()

                val usuario = Usuario(
                    id = "000000000000000000000001",
                    nombre = "Residente de prueba",
                    correo = "residente@zaror.cl",
                    rol = RolUsuario.RESIDENTE,
                    activo = true
                )

                coEvery { repository.usuarios() } coAnswers {
                    delay(3000)
                    listOf(usuario)
                }

                val viewModel =
                    GestionUsuariosViewModel(repository)

                // Comprobar estado inicial
                viewModel.pantalla.value.ocupado shouldBe false
                viewModel.pantalla.value.datos shouldBe null

                // Act
                viewModel.actualizar()
                viewModel.actualizar()

                runCurrent()

                // Comprobar estado de carga
                viewModel.pantalla.value.ocupado shouldBe true
                viewModel.pantalla.value.datos shouldBe null

                advanceUntilIdle()

                // Assert
                viewModel.pantalla.value.ocupado shouldBe false
                viewModel.pantalla.value.datos shouldBe listOf(usuario)
                viewModel.pantalla.value.aviso shouldBe null

                testScheduler.currentTime shouldBe 3000L

                coVerify(exactly = 1) {
                    repository.usuarios()
                }

            } finally {

                Dispatchers.resetMain()
            }
        }
    }


})
