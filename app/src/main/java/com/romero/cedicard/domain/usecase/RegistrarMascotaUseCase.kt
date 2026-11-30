package com.romero.cedicard.domain.usecase

import com.romero.cedicard.domain.model.Mascota
import com.romero.cedicard.domain.model.NuevaMascota
import com.romero.cedicard.domain.repository.MascotaRepository
import javax.inject.Inject

class RegistrarMascotaUseCase @Inject constructor(
    private val repository: MascotaRepository
) {
    suspend operator fun invoke(nueva: NuevaMascota): Result<Mascota> =
        repository.registrarMascota(nueva)
}