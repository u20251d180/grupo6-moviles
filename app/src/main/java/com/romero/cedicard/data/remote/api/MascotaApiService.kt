package com.romero.cedicard.data.remote.api

import com.romero.cedicard.data.remote.dto.ApiResponseDto
import com.romero.cedicard.data.remote.dto.MascotasDataDto
import retrofit2.http.GET

interface MascotaApiService {

    @GET("mascotas")
    suspend fun getMascotas(): ApiResponseDto<MascotasDataDto>
}