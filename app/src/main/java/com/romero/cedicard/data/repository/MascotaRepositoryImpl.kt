package com.romero.cedicard.data.repository

import com.romero.cedicard.data.remote.api.MascotaApiService
import com.romero.cedicard.domain.model.Mascota
import com.romero.cedicard.domain.repository.MascotaRepository
import javax.inject.Inject

class MascotaRepositoryImpl @Inject constructor(
    private val api: MascotaApiService
) : MascotaRepository {

    override suspend fun getMascotas(): Result<List<Mascota>> =
        try {
            val response = api.getMascotas()
            if (response.success) {
                Result.success(response.data?.items.orEmpty().map { it.toDomain() })
            } else {
                Result.failure(Exception(response.message ?: "No se pudo obtener las mascotas"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
}