package com.romero.cedicard.data.remote.api

import com.romero.cedicard.data.remote.dto.ApiResponseDto
import com.romero.cedicard.data.remote.dto.MascotaDto
import com.romero.cedicard.data.remote.dto.MascotaRequestDto
import com.romero.cedicard.data.remote.dto.MascotasDataDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface MascotaApiService {

    @GET("mascotas")
    suspend fun getMascotas(
        @Query("id_dueno") idDueno: String? = null
    ): ApiResponseDto<MascotasDataDto>

    @POST("mascotas")
    suspend fun crearMascota(@Body body: MascotaRequestDto): ApiResponseDto<MascotaDto>
}