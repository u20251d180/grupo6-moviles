package com.romero.cedicard.domain.usecase

import com.romero.cedicard.domain.model.Dueno
import com.romero.cedicard.domain.repository.DuenoRepository
import javax.inject.Inject

class BuscarDuenoUseCase @Inject constructor(
    private val repository: DuenoRepository
) {
    suspend operator fun invoke(dni: String): Result<Dueno?> =
        repository.buscarPorDni(dni)
}