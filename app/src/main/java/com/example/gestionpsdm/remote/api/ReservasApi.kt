package com.example.gestionpsdm.remote.api

import com.example.gestionpsdm.remote.dto.*
import retrofit2.http.*

interface ReservasApi {
    @GET("api/espacios")
    suspend fun espacios(): List<EspacioResponse>

    @GET("api/espacios/{id}")
    suspend fun espacio(@Path("id") id: String): EspacioResponse

    @PATCH("api/espacios/{id}/estado")
    suspend fun habilitar(@Path("id") id: String, @Body datos: EstadoEspacio): EspacioResponse

    @GET("api/espacios/{id}/disponibilidad")
    suspend fun disponibilidad(@Path("id") id: String, @Query("fecha") fecha: String): DisponibilidadResponse

    @GET("api/reservas/mis-reservas")
    suspend fun propias(): List<ReservaResponse>

    @GET("api/reservas")
    suspend fun todas(): List<ReservaResponse>

    @GET("api/reservas/{id}")
    suspend fun reserva(@Path("id") id: String): ReservaResponse

    @POST("api/reservas")
    suspend fun solicitar(@Body datos: SolicitudReserva): ReservaResponse

    @PATCH("api/reservas/{id}/aprobar")
    suspend fun aprobar(@Path("id") id: String): ReservaResponse

    @PATCH("api/reservas/{id}/rechazar")
    suspend fun rechazar(@Path("id") id: String): ReservaResponse

    @PATCH("api/reservas/{id}/rechazar-impago")
    suspend fun impago(@Path("id") id: String): ReservaResponse

    @GET("api/pagos")
    suspend fun pagos(): List<PagoResponse>

    @Multipart
    @POST("api/pagos/{id}/comprobante")
    suspend fun subir(@Path("id") id: String, @Part archivo: okhttp3.MultipartBody.Part): ReservaResponse

    @Streaming
    @GET("api/pagos/{id}/comprobante")
    suspend fun descargar(@Path("id") id: String): okhttp3.ResponseBody

    @PATCH("api/pagos/{id}/confirmar")
    suspend fun confirmarPago(@Path("id") id: String): PagoResponse

    @PATCH("api/pagos/{id}/rechazar")
    suspend fun rechazarPago(@Path("id") id: String): PagoResponse
}
