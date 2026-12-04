package com.romero.cedicard.data.remote.api

import com.romero.cedicard.data.remote.dto.ApiResponseDto
import com.romero.cedicard.data.remote.dto.RegistroDto
import com.romero.cedicard.data.remote.dto.RegistroRequestDto
import com.romero.cedicard.data.remote.dto.RegistrosDataDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface RegistroApiService {

    @GET("registros")
    suspend fun getRegistros(
        @Query("id_mascota") idMascota: String? = null
    ): ApiResponseDto<RegistrosDataDto>

    @POST("registros")
    suspend fun crearRegistro(@Body body: RegistroRequestDto): ApiResponseDto<RegistroDto>
}