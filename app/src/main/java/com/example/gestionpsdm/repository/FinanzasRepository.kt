package com.example.gestionpsdm.repository

import com.example.gestionpsdm.model.*
import com.example.gestionpsdm.remote.api.FinanzasApi
import com.example.gestionpsdm.remote.dto.*
import com.example.gestionpsdm.utils.FechasApi
import com.google.gson.reflect.TypeToken

class FinanzasRepository(private val api: FinanzasApi, private val cache: CacheRepository) {
    private suspend fun resumen() = api.resumen().let {
        ResumenFinanciero(requireNotNull(it.ingresos), requireNotNull(it.gastos), requireNotNull(it.balance))
    }

    suspend fun informe(detallado: Boolean) = cache.leer(if (detallado) "informe" else "resumen",
        object : TypeToken<InformeFinanciero>() {}) {
        if (detallado) InformeFinanciero(resumen(), api.ingresos().map { it.modelo() },
            api.gastos().map { it.modelo() }, api.categorias().map { GastoPorCategoria(it.categoria.name, requireNotNull(it.total)) })
        else InformeFinanciero(resumen(), emptyList(), emptyList(), emptyList())
    }

    suspend fun ingresos() = cache.leer("ingresos", object : TypeToken<List<Ingreso>>() {}) { api.ingresos().map { it.modelo() } }
    suspend fun gastos() = cache.leer("gastos", object : TypeToken<List<Gasto>>() {}) { api.gastos().map { it.modelo() } }
    suspend fun agregarIngreso(descripcion: String, monto: Long, fecha: String) {
        api.ingresar(CrearIngreso(descripcion.trim(), monto, FechasApi.aIso(fecha))).modelo()
    }
    suspend fun agregarGasto(descripcion: String, monto: Long, fecha: String, categoria: CategoriaGasto) {
        api.gastar(CrearGasto(descripcion.trim(), monto, FechasApi.aIso(fecha), categoria)).modelo()
    }
}
