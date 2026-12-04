package com.romero.cedicard.data.repository

import com.google.gson.Gson
import com.romero.cedicard.data.remote.api.RegistroApiService
import com.romero.cedicard.data.remote.dto.ApiResponseDto
import com.romero.cedicard.data.remote.dto.toDomain
import com.romero.cedicard.data.remote.dto.toRequestDto
import com.romero.cedicard.domain.model.NuevoRegistro
import com.romero.cedicard.domain.model.RegistrosMascota
import com.romero.cedicard.domain.repository.RegistroRepository
import retrofit2.HttpException
import javax.inject.Inject

class RegistroRepositoryImpl @Inject constructor(
    private val api: RegistroApiService
) : RegistroRepository {

    override suspend fun getRegistros(idMascota: String): Result<RegistrosMascota> =
        try {
            val response = api.getRegistros(idMascota)
            if (response.success) {
                Result.success(response.data?.items.orEmpty().toDomain())
            } else {
                Result.failure(Exception(response.message ?: "No se pudo obtener los registros"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }

    override suspend fun registrar(nuevo: NuevoRegistro): Result<Unit> =
        try {
            val response = api.crearRegistro(nuevo.toRequestDto())
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message ?: "No se pudo guardar el registro"))
            }
        } catch (e: HttpException) {
            // La Lambda responde 400 con {"message": "..."} cuando falta un campo
            val mensaje = try {
                Gson().fromJson(e.response()?.errorBody()?.string(), ApiResponseDto::class.java)?.message
            } catch (ignorado: Exception) { null }
            Result.failure(Exception(mensaje ?: "Error ${e.code()} al guardar el registro"))
        } catch (e: Exception) {
            Result.failure(e)
        }
}