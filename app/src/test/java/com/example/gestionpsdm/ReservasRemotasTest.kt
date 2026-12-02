package com.example.gestionpsdm

import com.example.gestionpsdm.data.local.CacheDao
import com.example.gestionpsdm.data.local.Instantanea
import com.example.gestionpsdm.model.*
import com.example.gestionpsdm.remote.api.AuthApi
import com.example.gestionpsdm.remote.api.ReservasApi
import com.example.gestionpsdm.remote.dto.*
import com.example.gestionpsdm.repository.*
import com.example.gestionpsdm.utils.HorariosReserva
import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.Assert.*
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.Instant
import java.util.UUID

class ReservasRemotasTest {
    private val espacio = "000000000000000000000001"
    private val usuario = "000000000000000000000002"
    private val gson = Gson()

    /** La cadena de Retrofit procesa JSON y HTTP en memoria. No llega a un socket. */
    private suspend fun repositorio(responder: (Request) -> Pair<Int, String>): ReservasRoomRepository {
        val cliente = OkHttpClient.Builder().addInterceptor { cadena ->
            val (codigo, json) = responder(cadena.request())
            Response.Builder().request(cadena.request()).protocol(Protocol.HTTP_1_1)
                .code(codigo).message("fixture").body(json.toResponseBody("application/json".toMediaType())).build()
        }.build()
        val api = Retrofit.Builder().baseUrl("http://example.invalid/").client(cliente)
            .addConverterFactory(GsonConverterFactory.create()).build().create(ReservasApi::class.java)
        val identidad = UsuarioResponse(usuario, "Vecino", "a@example.invalid", "RESIDENTE", true)
        val auth = object : AuthApi {
            override suspend fun login(solicitud: LoginRequest) =
                retrofit2.Response.success(LoginResponse(UUID.randomUUID().toString(), "Bearer", 60, identidad))
            override suspend fun obtenerUsuarioActual(token: String) = retrofit2.Response.success(identidad)
        }
        val sesiones = SesionRepository(AuthRemoteRepository(auth)) { 0 }
        sesiones.iniciar("a", "x")
        val dao = object : CacheDao {
            override suspend fun reemplazar(datos: Instantanea) = Unit
            override suspend fun leer(cuenta: String, rol: String, recurso: String): Instantanea? = null
            override suspend fun retirar(cuenta: String, rol: String, recurso: String) = Unit
        }
        return ReservasRoomRepository(api, CacheRepository(dao, requireNotNull(sesiones.sesion.value), sesiones))
    }

    @Test fun calendarioConservaLosBloquesRemotosYElCierreNocturno() = runBlocking {
        val apertura = Instant.parse("2099-12-04T11:00:00Z")
        val bloques = (0 until 18).map { indice ->
            val inicio = apertura.plusSeconds(indice * 3600L)
            BloqueResponse(inicio.toString(), inicio.plusSeconds(3600).toString(), indice != 3)
        }
        var ruta = ""
        var fechaSolicitada: String? = null
        val repo = repositorio { request ->
            ruta = request.url.encodedPath
            fechaSolicitada = request.url.queryParameter("fecha")
            200 to gson.toJson(DisponibilidadResponse(espacio, "2099-12-04", true, bloques))
        }
        val horario = repo.disponibilidad(espacio, "2099-12-04")
        assertEquals("/api/espacios/$espacio/disponibilidad", ruta)
        assertEquals("2099-12-04", fechaSolicitada)
        assertEquals(18, horario.size)
        assertFalse(horario[3].disponible)
        assertTrue(horario.last().disponible)
        assertEquals(bloques.last().fin, horario.last().finUtc)
        assertEquals("02:00", HorariosReserva.hora(horario.last().fin))
    }

    @Test fun conflictoDeCreacionNoDuplicaElPostNiEnviaUsuario() = runBlocking {
        var envios = 0
        var cuerpo = ""
        val repo = repositorio { request ->
            envios++
            val buffer = Buffer()
            requireNotNull(request.body).writeTo(buffer)
            cuerpo = buffer.readUtf8()
            409 to """{"estado":409,"codigo":"HORARIO_OCUPADO","mensaje":"Horario ocupado"}"""
        }
        try {
            repo.solicitar(espacio, "04/12/2026", "2026-12-05T03:00:00Z", "2026-12-05T05:00:00Z")
            fail("El conflicto debe llegar al ViewModel")
        } catch (e: HttpException) { assertEquals(409, e.code()) }
        assertEquals(1, envios)
        val json = com.google.gson.JsonParser.parseString(cuerpo).asJsonObject
        assertEquals(setOf("espacioId", "fechaOperativa", "inicio", "fin"), json.keySet())
        assertEquals("2026-12-04", json["fechaOperativa"].asString)
        assertEquals("2026-12-05T05:00:00Z", json["fin"].asString)
    }

    @Test fun residenteConsultaExclusivamenteSuHistorial() = runBlocking {
        var ruta = ""
        val repo = repositorio { request -> ruta = request.url.encodedPath; 200 to "[]" }
        val lectura = repo.propias()
        assertEquals("/api/reservas/mis-reservas", ruta)
        assertTrue(lectura.datos.isEmpty())
        assertNull(lectura.guardado)
    }
}
