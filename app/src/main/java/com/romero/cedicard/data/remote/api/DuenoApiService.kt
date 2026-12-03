package com.romero.cedicard.data.remote.api

import com.romero.cedicard.data.remote.dto.ApiResponseDto
import com.romero.cedicard.data.remote.dto.CambiarClaveRequestDto
import com.romero.cedicard.data.remote.dto.DuenoDto
import com.romero.cedicard.data.remote.dto.DuenoRequestDto
import com.romero.cedicard.data.remote.dto.DuenosDataDto
import com.romero.cedicard.data.remote.dto.LoginRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface DuenoApiService {

    @GET("duenos")
    suspend fun getDuenos(
        @Query("dni") dni: String? = null
    ): ApiResponseDto<DuenosDataDto>

    @POST("duenos")
    suspend fun crearDueno(@Body body: DuenoRequestDto): ApiResponseDto<DuenoDto>

    @POST("login")
    suspend fun login(@Body body: LoginRequestDto): ApiResponseDto<DuenoDto>

    @POST("duenos/{id}/clave")
    suspend fun cambiarClave(
        @Path("id") id: String,
        @Body body: CambiarClaveRequestDto
    ): ApiResponseDto<DuenoDto>
}