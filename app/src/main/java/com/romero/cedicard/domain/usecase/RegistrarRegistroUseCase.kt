package com.romero.cedicard.domain.usecase

import com.romero.cedicard.domain.model.NuevoRegistro
import com.romero.cedicard.domain.repository.RegistroRepository
import javax.inject.Inject

class RegistrarRegistroUseCase @Inject constructor(
    private val repository: RegistroRepository
) {
    suspend operator fun invoke(nuevo: NuevoRegistro): Result<Unit> =
        repository.registrar(nuevo)
}