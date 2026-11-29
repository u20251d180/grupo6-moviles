package com.romero.cedicard.domain.usecase

import com.romero.cedicard.domain.model.Dueno
import com.romero.cedicard.domain.repository.DuenoRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: DuenoRepository
) {
    suspend operator fun invoke(usuario: String, clave: String): Result<Dueno> =
        repository.login(usuario, clave)
}