package com.example.monitoreo_silos.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface ClimaApiService {
    @GET("v1/forecast")
    suspend fun obtenerClimaActual(
        @Query("latitude") lat: Double = -33.4489,  // Santiago, Chile
        @Query("longitude") lon: Double = -70.6693,
        @Query("current_weather") current: Boolean = true
    ): ClimaResponse
}

object ClimaRetrofitInstance {
    val api: ClimaApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ClimaApiService::class.java)
    }
}