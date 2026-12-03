package com.romero.cedicard.domain.usecase

import com.romero.cedicard.domain.repository.DuenoRepository
import javax.inject.Inject

class CambiarClaveUseCase @Inject constructor(
    private val repository: DuenoRepository
) {
    suspend operator fun invoke(
        idDueno: String,
        claveActual: String,
        claveNueva: String
    ): Result<Unit> = repository.cambiarClave(idDueno, claveActual, claveNueva)
}