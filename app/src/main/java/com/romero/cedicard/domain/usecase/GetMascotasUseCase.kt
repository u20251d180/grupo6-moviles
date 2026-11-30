package com.romero.cedicard.domain.usecase

import com.romero.cedicard.domain.model.Mascota
import com.romero.cedicard.domain.repository.MascotaRepository
import javax.inject.Inject

class GetMascotasUseCase @Inject constructor(
    private val repository: MascotaRepository
) {
    suspend operator fun invoke(idDueno: String? = null): Result<List<Mascota>> =
        repository.getMascotas(idDueno)
}