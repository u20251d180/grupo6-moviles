package com.romero.cedicard.domain.repository

import com.romero.cedicard.domain.model.Mascota

interface MascotaRepository {
    suspend fun getMascotas(): Result<List<Mascota>>
}