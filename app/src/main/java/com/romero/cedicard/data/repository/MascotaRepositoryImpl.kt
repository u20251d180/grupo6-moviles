package com.romero.cedicard.data.repository

import com.romero.cedicard.data.remote.api.MascotaApiService
import com.romero.cedicard.data.remote.dto.toRequestDto
import com.romero.cedicard.data.remote.mensajeApi
import com.romero.cedicard.domain.model.Mascota
import com.romero.cedicard.domain.model.NuevaMascota
import com.romero.cedicard.domain.repository.MascotaRepository
import retrofit2.HttpException
import javax.inject.Inject

class MascotaRepositoryImpl @Inject constructor(
    private val api: MascotaApiService
) : MascotaRepository {

    override suspend fun getMascotas(idDueno: String?): Result<List<Mascota>> =
        try {
            val response = api.getMascotas(idDueno)
            if (response.success) {
                Result.success(response.data?.items.orEmpty().map { it.toDomain() })
            } else {
                Result.failure(Exception(response.message ?: "No se pudo obtener las mascotas"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }

    override suspend fun registrarMascota(nueva: NuevaMascota): Result<Mascota> =
        try {
            val response = api.crearMascota(nueva.toRequestDto())
            val mascota = response.data?.toDomain()
            if (response.success && mascota != null) {
                Result.success(mascota)
            } else {
                Result.failure(Exception(response.message ?: "No se pudo registrar la mascota"))
            }
        } catch (e: HttpException) {
            Result.failure(Exception(e.mensajeApi() ?: "Error ${e.code()} al registrar la mascota"))
        } catch (e: Exception) {
            Result.failure(e)
        }
}