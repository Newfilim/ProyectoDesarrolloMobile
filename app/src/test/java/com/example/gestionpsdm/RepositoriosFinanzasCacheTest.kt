package com.example.gestionpsdm

import com.example.gestionpsdm.data.local.CacheDao
import com.example.gestionpsdm.data.local.Instantanea
import com.example.gestionpsdm.model.*
import com.example.gestionpsdm.remote.api.FinanzasApi
import com.example.gestionpsdm.remote.dto.*
import com.example.gestionpsdm.repository.*
import com.google.gson.reflect.TypeToken
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.*
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

private const val cuenta = "000000000000000000000011"
private const val movimiento = "000000000000000000000012"
private class EntornoCache {
    val dao = mockk<CacheDao>()
    val sesiones = mockk<SesionRepository>()
    val sesion = Sesion(Usuario(cuenta, "Tesorería", "t@example.invalid", RolUsuario.TESORERIA, true), "simulado", 100)
    val cache = CacheRepository(dao, sesion, sesiones)
    init {
        every { sesiones.tokenVigente(sesion) } returns "simulado"
        coJustRun { dao.reemplazar(any()) }
    }
}

class RepositoriosFinanzasCacheTest : FunSpec({
    val ingreso = IngresoResponse(movimiento, "Aporte", 3_000_000_000, "2024-02-29")
    val gasto = GastoResponse(movimiento, "Pintura", 500, "2024-02-28", CategoriaGasto.MEJORAS)

    test("El resumen consulta solo los totales y se guarda bajo la cuenta y el rol") {
        val entorno = EntornoCache()
        val api = mockk<FinanzasApi>()
        coEvery { api.resumen() } returns ResumenResponse(10, 30, -20)

        val lectura = FinanzasRepository(api, entorno.cache).informe(false)

        lectura shouldBe Lectura(InformeFinanciero(ResumenFinanciero(10, 30, -20), emptyList(), emptyList(), emptyList()))
        coVerify(exactly = 1) { api.resumen() }
        confirmVerified(api)
        coVerify(exactly = 1) { entorno.dao.reemplazar(match {
            it.cuenta == cuenta && it.rol == "TESORERIA" && it.recurso == "resumen"
        }) }
    }

    test("El informe detallado reúne movimientos, categorías y balance de 64 bits") {
        val entorno = EntornoCache()
        val api = mockk<FinanzasApi>()
        coEvery { api.resumen() } returns ResumenResponse(3_000_000_000, 500, 2_999_999_500)
        coEvery { api.ingresos() } returns listOf(ingreso)
        coEvery { api.gastos() } returns listOf(gasto)
        coEvery { api.categorias() } returns listOf(CategoriaResponse(CategoriaGasto.MEJORAS, 500))

        val informe = FinanzasRepository(api, entorno.cache).informe(true)

        informe.datos shouldBe InformeFinanciero(
            ResumenFinanciero(3_000_000_000, 500, 2_999_999_500),
            listOf(Ingreso(movimiento, "Aporte", 3_000_000_000, "29/02/2024")),
            listOf(Gasto(movimiento, "Pintura", 500, "28/02/2024", CategoriaGasto.MEJORAS)),
            listOf(GastoPorCategoria("MEJORAS", 500))
        )
        coVerify(exactly = 1) { entorno.dao.reemplazar(match { it.recurso == "informe" }) }
    }

    test("Los registros manuales convierten fecha e importe y cada lista usa su propio recurso") {
        val entorno = EntornoCache()
        val api = mockk<FinanzasApi>()
        val repo = FinanzasRepository(api, entorno.cache)
        val entrada = CrearIngreso("Aporte", 3_000_000_000, "2024-02-29")
        val salida = CrearGasto("Pintura", 500, "2024-02-28", CategoriaGasto.MEJORAS)
        coEvery { api.ingresar(entrada) } returns ingreso
        coEvery { api.gastar(salida) } returns gasto
        coEvery { api.ingresos() } returns listOf(ingreso)
        coEvery { api.gastos() } returns listOf(gasto)

        repo.agregarIngreso(" Aporte ", 3_000_000_000, "29/02/2024")
        repo.agregarGasto(" Pintura ", 500, "28/02/2024", CategoriaGasto.MEJORAS)

        repo.ingresos().datos.single() shouldBe Ingreso(movimiento, "Aporte", 3_000_000_000, "29/02/2024")
        repo.gastos().datos.single() shouldBe Gasto(movimiento, "Pintura", 500, "28/02/2024", CategoriaGasto.MEJORAS)
        coVerify(exactly = 1) { api.ingresar(entrada) }
        coVerify(exactly = 1) { api.gastar(salida) }
        for (recurso in listOf("ingresos", "gastos")) {
            coVerify(exactly = 1) { entorno.dao.reemplazar(match { it.recurso == recurso }) }
        }
    }

    test("Una desconexión recupera la copia exacta con su fecha sin sobrescribirla") {
        val entorno = EntornoCache()
        val copia = Instantanea(cuenta, "TESORERIA", "ingresos", 1234L, """["aporte anterior"]""")
        coEvery { entorno.dao.leer(cuenta, "TESORERIA", "ingresos") } returns copia
        val tipo = object : TypeToken<List<String>>() {}

        val lectura = entorno.cache.leer("ingresos", tipo) { throw IOException() }

        lectura shouldBe Lectura(listOf("aporte anterior"), guardado = 1234L)
        coVerify(exactly = 1) { entorno.dao.leer(cuenta, "TESORERIA", "ingresos") }
        confirmVerified(entorno.dao)
    }

    test("Un permiso revocado retira solo la copia correspondiente y propaga el rechazo") {
        val entorno = EntornoCache()
        coJustRun { entorno.dao.retirar(cuenta, "TESORERIA", "informe") }

        val error = shouldThrow<HttpException> {
            entorno.cache.leer("informe", object : TypeToken<String>() {}) {
                throw HttpException(Response.error<Unit>(403, "{}".toResponseBody()))
            }
        }

        error.code() shouldBe 403
        coVerify(exactly = 1) { entorno.dao.retirar(cuenta, "TESORERIA", "informe") }
        confirmVerified(entorno.dao)
    }

    test("Si termina la sesión durante la consulta la respuesta nunca se almacena") {
        val entorno = EntornoCache()
        every { entorno.sesiones.tokenVigente(entorno.sesion) } returns "simulado" andThenThrows IOException("Sesión finalizada")

        val error = shouldThrow<IOException> {
            entorno.cache.leer("resumen", object : TypeToken<String>() {}) { "respuesta tardía" }
        }

        error.message shouldBe "Sesión finalizada"
        confirmVerified(entorno.dao)
    }
})
