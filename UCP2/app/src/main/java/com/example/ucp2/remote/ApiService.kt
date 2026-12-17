package com.example.ucp2.remote

import com.example.ucp2.model.Katalog
import com.example.ucp2.model.KatalogListResponse
import com.example.ucp2.model.KatalogResponse
import com.example.ucp2.model.LoginRequest
import com.example.ucp2.model.LoginResponse
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("api/v1/auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @GET("api/v1/hewan")
    suspend fun getKatalog(@Query("search") search: String? = null): Response<KatalogListResponse>

    @GET("api/v1/hewan/{id}")
    suspend fun getKatalogById(@Path("id") id: Int): Response<KatalogResponse>

    @POST("api/v1/hewan")
    suspend fun createKatalog(@Body body: Katalog): Response<KatalogResponse>

    @PUT("api/v1/hewan/{id}")
    suspend fun updateKatalog(@Path("id") id: Int, @Body body: Katalog): Response<KatalogResponse>

    @DELETE("api/v1/hewan/{id}")
    suspend fun deleteKatalog(@Path("id") id: Int): Response<Unit>
}