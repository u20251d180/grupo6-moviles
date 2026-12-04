package com.romero.cedicard.data.repository

import com.romero.cedicard.data.remote.api.DuenoApiService
import com.romero.cedicard.data.remote.dto.CambiarClaveRequestDto
import com.romero.cedicard.data.remote.dto.LoginRequestDto
import com.romero.cedicard.data.remote.dto.toRequestDto
import com.romero.cedicard.data.remote.mensajeApi
import com.romero.cedicard.domain.model.CredencialesInvalidasException
import com.romero.cedicard.domain.model.Dueno
import com.romero.cedicard.domain.model.DuenoRegistrado
import com.romero.cedicard.domain.model.NuevoDueno
import com.romero.cedicard.domain.repository.DuenoRepository
import retrofit2.HttpException
import javax.inject.Inject

class DuenoRepositoryImpl @Inject constructor(
    private val api: DuenoApiService
) : DuenoRepository {

    override suspend fun buscarPorDni(dni: String): Result<Dueno?> =
        try {
            val response = api.getDuenos(dni.trim())
            if (response.success) {
                Result.success(response.data?.items.orEmpty().firstOrNull()?.toDomain())
            } else {
                Result.failure(Exception(response.message ?: "No se pudo buscar al dueño"))
            }
        } catch (e: HttpException) {
            Result.failure(Exception(e.mensajeApi() ?: "Error ${e.code()} al buscar al dueño"))
        } catch (e: Exception) {
            Result.failure(e)
        }

    override suspend fun registrarDueno(nuevo: NuevoDueno): Result<DuenoRegistrado> =
        try {
            val response = api.crearDueno(nuevo.toRequestDto())
            val dto = response.data
            if (response.success && dto != null) {
                Result.success(DuenoRegistrado(dto.toDomain(), dto.claveTemporal.orEmpty()))
            } else {
                Result.failure(Exception(response.message ?: "No se pudo registrar al dueño"))
            }
        } catch (e: HttpException) {
            Result.failure(Exception(e.mensajeApi() ?: "Error ${e.code()} al registrar al dueño"))
        } catch (e: Exception) {
            Result.failure(e)
        }

    override suspend fun login(usuario: String, clave: String): Result<Dueno> =
        try {
            val response = api.login(LoginRequestDto(usuario.trim(), clave))
            val dto = response.data
            if (response.success && dto != null) {
                Result.success(dto.toDomain())
            } else {
                Result.failure(CredencialesInvalidasException())
            }
        } catch (e: HttpException) {
            if (e.code() == 401) {
                Result.failure(CredencialesInvalidasException())
            } else {
                Result.failure(Exception(e.mensajeApi() ?: "Error ${e.code()} al iniciar sesión"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }

    override suspend fun cambiarClave(
        idDueno: String,
        claveActual: String,
        claveNueva: String
    ): Result<Unit> =
        try {
            val response = api.cambiarClave(idDueno, CambiarClaveRequestDto(claveActual, claveNueva))
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message ?: "No se pudo cambiar la clave"))
            }
        } catch (e: HttpException) {
            Result.failure(Exception(e.mensajeApi() ?: "Error ${e.code()} al cambiar la clave"))
        } catch (e: Exception) {
            Result.failure(e)
        }

    override suspend fun getDuenos(): Result<List<Dueno>> =
        try {
            val response = api.getDuenos()   // sin dni = todos los dueños
            if (response.success) {
                Result.success(response.data?.items.orEmpty().map { it.toDomain() })
            } else {
                Result.failure(Exception(response.message ?: "No se pudo cargar los dueños"))
            }
        } catch (e: HttpException) {
            Result.failure(Exception(e.mensajeApi() ?: "Error ${e.code()} al cargar los dueños"))
        } catch (e: Exception) {
            Result.failure(e)
        }
}