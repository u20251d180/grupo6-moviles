package com.romero.cedicard.data.remote.api

import com.romero.cedicard.data.remote.dto.ApiResponseDto
import com.romero.cedicard.data.remote.dto.DuenoDto
import com.romero.cedicard.data.remote.dto.DuenoRequestDto
import com.romero.cedicard.data.remote.dto.LoginRequestDto
import retrofit2.http.Body
import retrofit2.http.POST

interface DuenoApiService {

    @POST("duenos")
    suspend fun crearDueno(@Body body: DuenoRequestDto): ApiResponseDto<DuenoDto>

    @POST("login")
    suspend fun login(@Body body: LoginRequestDto): ApiResponseDto<DuenoDto>
}