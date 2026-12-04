package com.romero.cedicard.domain.repository

import com.romero.cedicard.domain.model.Dueno
import com.romero.cedicard.domain.model.DuenoRegistrado
import com.romero.cedicard.domain.model.NuevoDueno

interface DuenoRepository {
    suspend fun buscarPorDni(dni: String): Result<Dueno?>
    suspend fun registrarDueno(nuevo: NuevoDueno): Result<DuenoRegistrado>
    suspend fun login(usuario: String, clave: String): Result<Dueno>
    suspend fun cambiarClave(idDueno: String, claveActual: String, claveNueva: String): Result<Unit>
    suspend fun getDuenos(): Result<List<Dueno>>
}