
package com.example.gestionpsdm

import com.example.gestionpsdm.model.RolUsuario
import com.example.gestionpsdm.remote.api.UsuariosApi
import com.example.gestionpsdm.remote.dto.UsuarioResponse
import com.example.gestionpsdm.repository.UsuariosRepository
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk
import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import java.io.IOException
import io.kotest.assertions.throwables.shouldThrow

@OptIn(ExperimentalCoroutinesApi::class)
class UsuariosRepositoryTest : FunSpec({

    test("El repositorio obtiene y convierte correctamente un usuario") {

        // Arrange
        val api = mockk<UsuariosApi>()

        val respuesta = UsuarioResponse(
            id = "000000000000000000000001",
            nombre = "Residente de prueba",
            correo = "residente@zaror.cl",
            rol = "RESIDENTE",
            activo = true
        )

        coEvery { api.listar() } returns listOf(respuesta)

        val repository = UsuariosRepository(api)

        // Act
        val resultado = repository.usuarios()

        // Assert
        resultado.size shouldBe 1
        resultado[0].id shouldBe respuesta.id
        resultado[0].nombre shouldBe "Residente de prueba"
        resultado[0].correo shouldBe "residente@zaror.cl"
        resultado[0].rol shouldBe RolUsuario.RESIDENTE
        resultado[0].activo shouldBe true

        coVerify(exactly = 1) { api.listar() }
    }

    test("La API devuelve dos usuarios") {

        // Arrange
        val api = mockk<UsuariosApi>()

        val respuesta = listOf(UsuarioResponse(
            id = "000000000000000000000001",
            nombre = "Administrador de prueba",
            correo = "admin@zaror.cl",
            rol = "ADMINISTRADOR",
            activo = true
        ),
            UsuarioResponse(
                id ="000000000000000000000002",
                nombre = "Residente de prueba",
                correo = "residente@zaror.cl",
                rol = "RESIDENTE",
                activo = false
            ))

        coEvery { api.listar() } returns respuesta

        val repository = UsuariosRepository(api)

        // Act
        val resultado = repository.usuarios()

        // Assert
        resultado.size shouldBe 2
        resultado[0].id shouldBe "000000000000000000000001"
        resultado[0].nombre shouldBe "Administrador de prueba"
        resultado[0].correo shouldBe "admin@zaror.cl"
        resultado[0].rol shouldBe RolUsuario.ADMINISTRADOR
        resultado[0].activo shouldBe true
        resultado[1].id shouldBe "000000000000000000000002"
        resultado[1].nombre shouldBe "Residente de prueba"
        resultado[1].correo shouldBe "residente@zaror.cl"
        resultado[1].rol shouldBe RolUsuario.RESIDENTE
        resultado[1].activo shouldBe false

        coVerify(exactly = 1) { api.listar() }
    }

    test("La API devuelve una lista vacía") {

        // Arrange
        val api = mockk<UsuariosApi>()

        val respuesta = emptyList<UsuarioResponse>()

        coEvery { api.listar() } returns respuesta

        val repository = UsuariosRepository(api)

        // Act
        val resultado = repository.usuarios()

        // Assert
        resultado.size shouldBe 0

        coVerify(exactly = 1) { api.listar() }
    }




    test("El repositorio obtiene usuarios después de una demora") {

        runTest {

            // Arrange
            val api = mockk<UsuariosApi>()

            val respuesta = UsuarioResponse(
                id = "000000000000000000000001",
                nombre = "Residente de prueba",
                correo = "residente@zaror.cl",
                rol = "RESIDENTE",
                activo = true
            )

            coEvery { api.listar() } coAnswers {

                delay(5000)

                listOf(respuesta)
            }

            val repository = UsuariosRepository(api)

            // Act
            val resultado = repository.usuarios()

            // Assert
            resultado.size shouldBe 1
            resultado[0].rol shouldBe RolUsuario.RESIDENTE

            testScheduler.currentTime shouldBe 5000L

            coVerify(exactly = 1) { api.listar() }
        }
    }

    test("Respuesta lenta sin usuarios") {

        runTest {

            // Arrange
            val api = mockk<UsuariosApi>()

            val respuesta = emptyList<UsuarioResponse>()

            coEvery { api.listar() } coAnswers {

                delay(3000)

                respuesta
            }

            val repository = UsuariosRepository(api)

            // Act
            val resultado = repository.usuarios()

            // Assert
            resultado.size shouldBe 0

            testScheduler.currentTime shouldBe 3000L

            coVerify(exactly = 1) { api.listar() }
        }
    }



    test("El repositorio propaga un error de conexión") {

        runTest {

            // Arrange
            val api = mockk<UsuariosApi>()

            coEvery { api.listar() } throws
                    IOException("Sin conexión con el servidor")

            val repository = UsuariosRepository(api)

            // Act y Assert
            val error = shouldThrow<IOException> {

                repository.usuarios()
            }

            error.message shouldBe "Sin conexión con el servidor"

            coVerify(exactly = 1) { api.listar() }
        }
    }


    test("Pérdida de conexión después de una demora") {

        runTest {

            // Arrange
            val api = mockk<UsuariosApi>()

            coEvery { api.listar() } coAnswers {
                delay(2000)
                throw IOException("Tiempo de espera agotado")
            }

            val repository = UsuariosRepository(api)

            // Act y Assert
            val error = shouldThrow<IOException> {
                repository.usuarios()
            }

            error.message shouldBe "Tiempo de espera agotado"

            testScheduler.currentTime shouldBe 2000L

            coVerify(exactly = 1) { api.listar() }
        }
    }
})
