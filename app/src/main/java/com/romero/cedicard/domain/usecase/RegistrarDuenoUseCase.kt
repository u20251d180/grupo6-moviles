package com.romero.cedicard.domain.usecase

import com.romero.cedicard.domain.model.DuenoRegistrado
import com.romero.cedicard.domain.model.NuevoDueno
import com.romero.cedicard.domain.repository.DuenoRepository
import javax.inject.Inject

class RegistrarDuenoUseCase @Inject constructor(
    private val repository: DuenoRepository
) {
    suspend operator fun invoke(nuevo: NuevoDueno): Result<DuenoRegistrado> =
        repository.registrarDueno(nuevo)
}