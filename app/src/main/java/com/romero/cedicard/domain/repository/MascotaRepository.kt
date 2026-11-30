package com.romero.cedicard.domain.repository

import com.romero.cedicard.domain.model.Mascota
import com.romero.cedicard.domain.model.NuevaMascota

interface MascotaRepository {
    suspend fun getMascotas(idDueno: String? = null): Result<List<Mascota>>
    suspend fun registrarMascota(nueva: NuevaMascota): Result<Mascota>
}