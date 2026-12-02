package com.example.gestionpsdm

import com.example.gestionpsdm.model.*
import com.example.gestionpsdm.remote.api.*
import com.example.gestionpsdm.remote.dto.*
import com.example.gestionpsdm.repository.*
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.*
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

class OperacionesRemotasTest : FunSpec({
    val id = "000000000000000000000021"
    val vecino = UsuarioResponse(id, "Vecino", "vecino@example.invalid", "RESIDENTE", true)

    test("Al revalidar una cuenta deshabilitada se cierra la sesión") {
        val api = mockk<AuthApi>()
        val auth = SesionRepository(AuthRemoteRepository(api)) { 100L }
        coEvery { api.login(LoginRequest(vecino.correo, "sintética")) } returns
            Response.success(LoginResponse("simulado", "Bearer", 60, vecino))
        coEvery { api.obtenerUsuarioActual("Bearer simulado") } returnsMany listOf(
            Response.success(vecino), Response.success(vecino.copy(activo = false))
        )
        auth.iniciar(vecino.correo, "sintética")

        auth.validar(requireNotNull(auth.sesion.value))

        auth.sesion.value shouldBe null
        coVerify(exactly = 2) { api.obtenerUsuarioActual("Bearer simulado") }
    }

    test("Revalidar conserva la sesión ante un 503 y la cierra ante un 401") {
        val api = mockk<AuthApi>()
        val auth = SesionRepository(AuthRemoteRepository(api)) { 0L }
        coEvery { api.login(any()) } returns Response.success(LoginResponse("simulado", "Bearer", 60, vecino))
        coEvery { api.obtenerUsuarioActual("Bearer simulado") } returnsMany listOf(
            Response.success(vecino),
            Response.error(503, "{}".toResponseBody()),
            Response.error(401, "{}".toResponseBody())
        )
        auth.iniciar(vecino.correo, "sintética")
        val sesion = requireNotNull(auth.sesion.value)

        shouldThrow<HttpException> { auth.validar(sesion) }.code() shouldBe 503
        auth.sesion.value shouldBe sesion
        shouldThrow<HttpException> { auth.validar(sesion) }.code() shouldBe 401
        auth.sesion.value shouldBe null
    }

    test("Deshabilitar un espacio envía su identificador y valida la respuesta") {
        val api = mockk<ReservasApi>()
        val repo = EspaciosRoomRepository(api, mockk())
        coEvery { api.habilitar(id, EstadoEspacio(false)) } returns EspacioResponse(id, "Sala", null, false)

        shouldThrow<IllegalArgumentException> { repo.cambiarEstado(id, false) }

        coVerify(exactly = 1) { api.habilitar(id, EstadoEspacio(false)) }
    }

    test("Crear, editar y desactivar una cuenta usan los cuerpos de sus operaciones") {
        val api = mockk<UsuariosApi>()
        val alta = CrearUsuario(vecino.nombre, vecino.correo, "sintética", RolUsuario.RESIDENTE)
        val cambio = EditarUsuario("Otra persona", vecino.correo)
        coEvery { api.crear(alta) } returns vecino
        coEvery { api.editar(id, cambio) } returns vecino.copy(nombre = cambio.nombre)
        coEvery { api.estado(id, EstadoUsuario(false)) } returns vecino.copy(activo = false)
        val repo = UsuariosRepository(api)

        repo.crear(alta)
        repo.editar(id, cambio)
        repo.estado(id, false)

        coVerifySequence {
            api.crear(alta)
            api.editar(id, cambio)
            api.estado(id, EstadoUsuario(false))
        }
    }

    test("Descargar un comprobante exige la ruta de su reserva y conserva los bytes") {
        val api = mockk<ReservasApi>()
        val repo = PagosRoomRepository(api, mockk(), mockk())
        val pago = Pago(id, EstadoPago.EN_REVISION, "/api/pagos/$id/comprobante")
        val bytes = byteArrayOf(1, 3, 5)
        coEvery { api.descargar(id) } returns bytes.toResponseBody()

        shouldThrow<IllegalArgumentException> { repo.descargar(pago.copy(comprobante = "/otra/ruta")) }
        repo.descargar(pago).toList() shouldBe listOf<Byte>(1, 3, 5)

        coVerify(exactly = 1) { api.descargar(id) }
    }

    test("La revisión de pago envía una única decisión por operación") {
        val api = mockk<ReservasApi>()
        val pago = PagoResponse(id, id, "Vecino", id, "Sala", "2024-02-29",
            "2024-02-29T14:00:00Z", "2024-02-29T15:00:00Z", EstadoReserva.APROBADA,
            EstadoPago.CONFIRMADO, "/api/pagos/$id/comprobante")
        coEvery { api.confirmarPago(id) } returns pago
        coEvery { api.rechazarPago(id) } returns pago.copy(estadoPago = EstadoPago.RECHAZADO)
        val repo = PagosRoomRepository(api, mockk(), mockk())

        repo.revisar(id, EstadoPago.CONFIRMADO)
        repo.revisar(id, EstadoPago.RECHAZADO)

        coVerifySequence { api.confirmarPago(id); api.rechazarPago(id) }
    }
})
