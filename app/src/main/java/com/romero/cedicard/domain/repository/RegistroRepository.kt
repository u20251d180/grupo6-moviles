package com.romero.cedicard.domain.repository

import com.romero.cedicard.domain.model.NuevoRegistro
import com.romero.cedicard.domain.model.RegistrosMascota

interface RegistroRepository {
    suspend fun getRegistros(idMascota: String): Result<RegistrosMascota>
    suspend fun registrar(nuevo: NuevoRegistro): Result<Unit>
}