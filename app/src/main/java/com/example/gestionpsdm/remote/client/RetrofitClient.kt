package com.example.gestionpsdm.remote.client

import com.example.gestionpsdm.BuildConfig
import com.example.gestionpsdm.remote.api.*
import com.example.gestionpsdm.repository.Sesion
import com.example.gestionpsdm.repository.SesionRepository
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private val cliente = OkHttpClient.Builder()
        .addInterceptor { cadena ->
            val original = cadena.request()
            val cuerpo = original.body
            if (cuerpo == null) cadena.proceed(original) else {
                // Impide también un segundo envío ante un 503 con Retry-After: 0.
                val unicoEnvio = object : okhttp3.RequestBody() {
                    override fun contentType() = cuerpo.contentType()
                    override fun contentLength() = cuerpo.contentLength()
                    override fun writeTo(sink: okio.BufferedSink) = cuerpo.writeTo(sink)
                    override fun isOneShot() = true
                }
                cadena.proceed(original.newBuilder().method(original.method, unicoEnvio).build())
            }
        }
        .retryOnConnectionFailure(false)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    private fun retrofit(puerto: Int, http: OkHttpClient) = Retrofit.Builder()
        .baseUrl("http://${BuildConfig.ZAROR_HOST}:$puerto/")
        .client(http)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val authApi: AuthApi by lazy { retrofit(8080, cliente).create(AuthApi::class.java) }

    class Servicios(sesion: Sesion) {
        private val http = cliente.newBuilder().addInterceptor { cadena ->
            val solicitud = cadena.request().newBuilder()
                .header("Authorization", "Bearer " + SesionRepository.compartida.tokenVigente(sesion))
                .build()
            val respuesta = cadena.proceed(solicitud)
            if (respuesta.code == 401) SesionRepository.compartida.cerrar(sesion)
            respuesta
        }.build()
        val usuarios = retrofit(8081, http).create(UsuariosApi::class.java)
        val reservas = retrofit(8082, http).create(ReservasApi::class.java)
        val finanzas = retrofit(8083, http).create(FinanzasApi::class.java)
    }
}
