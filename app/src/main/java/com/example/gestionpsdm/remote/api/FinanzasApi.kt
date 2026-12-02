package com.example.gestionpsdm.remote.api

import com.example.gestionpsdm.remote.dto.*
import retrofit2.http.*

interface FinanzasApi {
    @GET("api/ingresos")
    suspend fun ingresos(): List<IngresoResponse>

    @POST("api/ingresos")
    suspend fun ingresar(@Body datos: CrearIngreso): IngresoResponse

    @GET("api/gastos")
    suspend fun gastos(): List<GastoResponse>

    @POST("api/gastos")
    suspend fun gastar(@Body datos: CrearGasto): GastoResponse

    @GET("api/finanzas/resumen")
    suspend fun resumen(): ResumenResponse

    @GET("api/finanzas/gastos-por-categoria")
    suspend fun categorias(): List<CategoriaResponse>
}
