package com.example.gestionpsdm

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.gestionpsdm.data.local.*
import com.example.gestionpsdm.model.*
import com.example.gestionpsdm.remote.api.AuthApi
import com.example.gestionpsdm.remote.dto.*
import com.example.gestionpsdm.repository.*
import com.google.gson.reflect.TypeToken
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.Response

@RunWith(AndroidJUnit4::class)
class DisponibilidadReservasTest {
    private val contexto = InstrumentationRegistry.getInstrumentation().targetContext
    private val cuenta = "000000000000000000000001"
    private val otra = "000000000000000000000002"
    private fun copia(id: String, rol: String, contenido: String, recurso: String = "mis-reservas") =
        Instantanea(id, rol, recurso, System.currentTimeMillis(), contenido)

    private inline fun ZarorDatabase.usar(accion: (ZarorDatabase) -> Unit) {
        try { accion(this) } finally { close() }
    }

    @Test fun reabrirConservaSoloElUltimoListadoConfirmado() = runBlocking {
        val nombre = "cache-prueba-" + UUID.randomUUID()
        try {
            Room.databaseBuilder(contexto, ZarorDatabase::class.java, nombre).build().usar { db ->
                db.cache().reemplazar(copia(cuenta, "RESIDENTE", "pendiente"))
                db.cache().reemplazar(copia(cuenta, "RESIDENTE", "aprobada"))
            }
            Room.databaseBuilder(contexto, ZarorDatabase::class.java, nombre).build().usar { db ->
                assertEquals("aprobada", db.cache().leer(cuenta, "RESIDENTE", "mis-reservas")?.contenido)
            }
        } finally { contexto.deleteDatabase(nombre) }
        Unit
    }

    @Test fun reemplazosConcurrentesMantienenInstantaneasCompletas() = runBlocking {
        Room.inMemoryDatabaseBuilder(contexto, ZarorDatabase::class.java).build().usar { db ->
            val contenidos = (1..12).map { "[\"inicio-$it\",\"fin-$it\"]" }
            coroutineScope { contenidos.forEach { launch { db.cache().reemplazar(copia(cuenta, "RESIDENTE", it)) } } }
            assertTrue(db.cache().leer(cuenta, "RESIDENTE", "mis-reservas")?.contenido in contenidos)
        }
    }

    @Test fun identidadYRolAislanReservasPrevias() = runBlocking {
        Room.inMemoryDatabaseBuilder(contexto, ZarorDatabase::class.java).build().usar { db ->
            db.cache().reemplazar(copia(cuenta, "ADMINISTRADOR", "general", "reservas"))
            assertNull(db.cache().leer(otra, "ADMINISTRADOR", "reservas"))
            assertNull(db.cache().leer(cuenta, "RESIDENTE", "reservas"))
            assertNull(db.cache().leer(cuenta, "ADMINISTRADOR", "mis-reservas"))
        }
    }

    @Test fun retirarPagosNoModificaFinanzas() = runBlocking {
        Room.inMemoryDatabaseBuilder(contexto, ZarorDatabase::class.java).build().usar { db ->
            val resumen = copia(cuenta, "TESORERIA", "balance", "resumen")
            db.cache().reemplazar(resumen)
            db.cache().reemplazar(copia(cuenta, "TESORERIA", "pendiente", "pagos"))
            db.cache().retirar(cuenta, "TESORERIA", "pagos")
            assertNull(db.cache().leer(cuenta, "TESORERIA", "pagos"))
            assertEquals(resumen, db.cache().leer(cuenta, "TESORERIA", "resumen"))
        }
    }

    @Test fun redCaidaMuestraFechaDeCopiaYLogoutImpideLeerla() = runBlocking {
        val identidad = UsuarioResponse(cuenta, "Prueba", "a@example.invalid", "RESIDENTE", true)
        val api = object : AuthApi {
            override suspend fun login(solicitud: LoginRequest) =
                Response.success(LoginResponse(UUID.randomUUID().toString(), "Bearer", 60, identidad))
            override suspend fun obtenerUsuarioActual(token: String) = Response.success(identidad)
        }
        val sesiones = SesionRepository(AuthRemoteRepository(api)) { 0 }
        sesiones.iniciar("a", "x")
        val sesion = requireNotNull(sesiones.sesion.value)
        Room.inMemoryDatabaseBuilder(contexto, ZarorDatabase::class.java).build().usar { db ->
            val cache = CacheRepository(db.cache(), sesion, sesiones)
            val tipo = object : TypeToken<List<Espacio>>() {}
            val espacios = listOf(Espacio(otra, "Quincho", 12, true))
            assertNull(cache.leer("espacios", tipo) { espacios }.guardado)
            val copia = cache.leer("espacios", tipo) { throw IOException() }
            assertEquals(espacios, copia.datos)
            assertNotNull(copia.guardado)
            sesiones.cerrar(sesion)
            try {
                cache.leer("espacios", tipo) { throw IOException() }
                fail("Una sesión cerrada no debe acceder a la copia.")
            } catch (_: IOException) { }
        }
    }
}
