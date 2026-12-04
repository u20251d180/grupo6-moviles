package com.romero.cedicard.domain.usecase

import com.romero.cedicard.domain.model.RegistrosMascota
import com.romero.cedicard.domain.repository.RegistroRepository
import javax.inject.Inject

class GetRegistrosUseCase @Inject constructor(
    private val repository: RegistroRepository
) {
    suspend operator fun invoke(idMascota: String): Result<RegistrosMascota> =
        repository.getRegistros(idMascota)
}