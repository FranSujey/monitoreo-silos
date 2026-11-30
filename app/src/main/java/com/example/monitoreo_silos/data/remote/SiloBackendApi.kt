package com.example.monitoreo_silos.data.remote

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

data class SiloRemoteDto(
    val id: Int? = null,
    val granjaId: Int,
    val capacidadTotal: Double,
    val cantidadDisponible: Double,
    val porcentajeLlenado: Double,
    val tipoAlimento: String,
    val estado: String
)

interface SiloBackendService {
    @GET("api/silos")
    suspend fun obtenerSilos(): List<SiloRemoteDto>

    @POST("api/silos")
    suspend fun crearSilo(@Body silo: SiloRemoteDto): SiloRemoteDto

    @PUT("api/silos/{id}")
    suspend fun actualizarSilo(@Path("id") id: Int, @Body silo: SiloRemoteDto): SiloRemoteDto

    @DELETE("api/silos/{id}")
    suspend fun eliminarSilo(@Path("id") id: Int): Response<Unit>
}

object BackendRetrofitInstance {
    // 10.0.2.2 redirige desde el emulador Android hacia el localhost (puerto 8080) de tu computadora
    private const val BASE_URL = "http://10.0.2.2:8080/"

    val api: SiloBackendService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SiloBackendService::class.java)
    }
}