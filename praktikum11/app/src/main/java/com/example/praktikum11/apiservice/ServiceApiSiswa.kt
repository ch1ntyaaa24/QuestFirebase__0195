package com.example.praktikum11.apiservice

import com.example.praktikum11.modeldata.DataSiswa
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface ServiceApiSiswa {

    /** Mengambil seluruh data siswa (bacaTeman.php). */
    @GET("bacaTeman.php")
    suspend fun getSiswa(): List<DataSiswa>

    /** Menambah satu data siswa (insertTM.php). */
    @POST("insertTM.php")
    suspend fun postSiswa(@Body dataSiswa: DataSiswa): Response<Void>

    /** Mengambil satu data siswa berdasarkan id (baca1Teman.php?id=...). */
    @GET("baca1Teman.php")
    suspend fun getSatuSiswa(@Query("id") id: Int): DataSiswa

    /** Mengubah data siswa berdasarkan id (editTM.php?id=...). */
    @PUT("editTM.php")
    suspend fun editSatuSiswa(
        @Query("id") id: Int,
        @Body dataSiswa: DataSiswa
    ): Response<Void>

    /** Menghapus data siswa berdasarkan id (deleteTM.php?id=...). */
    @DELETE("deleteTM.php")
    suspend fun hapusSatuSiswa(@Query("id") id: Int): Response<Void>
}