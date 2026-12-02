
package com.example.gestionpsdm.remote.client

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.example.gestionpsdm.remote.api.AuthApi

object RetrofitClient {

    private const val HOST = "10.0.2.2"

    private const val AUTH_URL = "http://$HOST:8080/"
    private const val USUARIOS_URL = "http://$HOST:8081/"
    private const val RESERVAS_URL = "http://$HOST:8082/"
    private const val FINANZAS_URL = "http://$HOST:8083/"

    private fun crearRetrofit(url: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(url)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val auth: Retrofit by lazy {
        crearRetrofit(AUTH_URL)
    }

    val usuarios: Retrofit by lazy {
        crearRetrofit(USUARIOS_URL)
    }

    val reservas: Retrofit by lazy {
        crearRetrofit(RESERVAS_URL)
    }

    val finanzas: Retrofit by lazy {
        crearRetrofit(FINANZAS_URL)
    }
    val authApi: AuthApi by lazy {
        auth.create(AuthApi::class.java)
    }
}
