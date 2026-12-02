
package com.example.gestionpsdm.remote.client

import com.example.gestionpsdm.remote.api.OpenMeteoApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object OpenMeteoClient {

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: OpenMeteoApi =
        retrofit.create(OpenMeteoApi::class.java)
}
