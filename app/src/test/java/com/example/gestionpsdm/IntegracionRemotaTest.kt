package com.example.gestionpsdm

import com.example.gestionpsdm.model.*
import com.example.gestionpsdm.remote.api.AuthApi
import com.example.gestionpsdm.remote.client.mensaje
import com.example.gestionpsdm.remote.dto.*
import com.example.gestionpsdm.repository.*
import com.example.gestionpsdm.utils.*
import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.util.UUID

class IntegracionRemotaTest {
    private val id = "000000000000000000000001"
    private val identidad = UsuarioResponse(id, "Vecino", "vecino@example.invalid", "RESIDENTE", true)
    private class AuthSimulada(var identidad: UsuarioResponse) : AuthApi {
        var vigente = identidad
        val token = UUID.randomUUID().toString()
        override suspend fun login(solicitud: LoginRequest) = Response.success(LoginResponse(token, "Bearer", 60, identidad))
        override suspend fun obtenerUsuarioActual(token: String): Response<UsuarioResponse> {
            assertEquals("Bearer ${this.token}", token)
            return Response.success(vigente)
        }
    }

    @Test fun verificaMeYExpiraSinPersistir() = runBlocking {
        val api = AuthSimulada(identidad)
        api.vigente = identidad.copy(nombre = "Nombre vigente")
        var tiempo = 0L
        val sesiones = SesionRepository(AuthRemoteRepository(api)) { tiempo }
        sesiones.iniciar("a", UUID.randomUUID().toString())
        val sesion = requireNotNull(sesiones.sesion.value)
        assertEquals("Nombre vigente", sesion.usuario.nombre)
        assertTrue(sesion.usuario.puedeSolicitarReserva())
        assertFalse(sesion.usuario.puedeAdministrarEspacios())
        tiempo = 60000
        assertThrows(IOException::class.java) { sesiones.tokenVigente(sesion) }
        assertNull(sesiones.sesion.value)
    }

    @Test fun meDeOtraCuentaImpideLogin() {
        val api = AuthSimulada(identidad)
        api.vigente = identidad.copy(id = "000000000000000000000002")
        val sesiones = SesionRepository(AuthRemoteRepository(api)) { 0 }
        assertThrows(IllegalArgumentException::class.java) { runBlocking { sesiones.iniciar("a", "x") } }
        assertNull(sesiones.sesion.value)
    }

    @Test fun rechazoTardioNoCierraOtraSesion(): Unit = runBlocking {
        val sesiones = SesionRepository(AuthRemoteRepository(AuthSimulada(identidad))) { 0 }
        sesiones.iniciar("a", "x")
        val anterior = requireNotNull(sesiones.sesion.value)
        sesiones.cerrar(anterior)
        sesiones.iniciar("b", "x")
        sesiones.cerrar(anterior)
        assertNotNull(sesiones.sesion.value)
        assertThrows(IOException::class.java) { sesiones.tokenVigente(anterior) }
    }

    @Test fun conservaUtcFechaOperativaYNombreAlCruzarMedianoche() {
        val r = ReservaResponse(id, id, "Vecino", id, "Quincho", "2026-12-04",
            "2026-12-05T02:00:00Z", "2026-12-05T05:00:00Z", EstadoReserva.APROBADA,
            PagoEmbebido(EstadoPago.PENDIENTE, null)).modelo()
        assertEquals("04/12/2026", r.fecha)
        assertEquals("23:00", r.horaInicio)
        assertEquals("02:00", r.horaFin)
        assertEquals("2026-12-05T05:00:00Z", r.finUtc)
        assertTrue(r.pago!!.permiteEnvio())
    }

    @Test fun exigeIdBooleanoYUrlAutorizada() {
        assertThrows(IllegalArgumentException::class.java) { identidad.copy(id = "1").modelo() }
        assertThrows(IllegalArgumentException::class.java) { identidad.copy(activo = null).modelo() }
        assertThrows(IllegalArgumentException::class.java) {
            PagoEmbebido(EstadoPago.EN_REVISION, "https://example.invalid/img").modelo(id)
        }
        assertTrue(identidad.copy(rol = "ADMINISTRADOR").modelo().puedeAdministrarEspacios())
    }

    @Test fun mantieneLongYRechazaImporteAusente() {
        val dto = IngresoResponse(id, "Aporte", 3_000_000_000, "2026-12-02")
        assertEquals(3_000_000_000, dto.modelo().monto)
        assertThrows(IllegalArgumentException::class.java) { dto.copy(monto = null).modelo() }
    }

    @Test fun distingueConflictoRespuestaInciertaYCancelacion() {
        fun error(codigo: Int, cuerpo: String) = HttpException(Response.error<Unit>(codigo, cuerpo.toResponseBody()))
        assertEquals("Horario ocupado", error(409, """{"mensaje":"Horario ocupado"}""").mensaje(true))
        assertTrue(error(503, "").mensaje(true).contains("incierto"))
        assertTrue(error(403, "<html>").mensaje().contains("permiso"))
        assertThrows(kotlinx.coroutines.CancellationException::class.java) { kotlinx.coroutines.CancellationException().mensaje(true) }
    }

    @Test fun solicitudNoIncluyeIdentidadLocal() {
        val datos = SolicitudReserva(id, "2026-12-04", "2026-12-04T12:00:00Z", "2026-12-04T13:00:00Z")
        val claves = Gson().toJsonTree(datos).asJsonObject.keySet()
        assertEquals(setOf("espacioId", "fechaOperativa", "inicio", "fin"), claves)
    }
}
