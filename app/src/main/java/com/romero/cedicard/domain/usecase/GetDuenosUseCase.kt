package com.romero.cedicard.domain.usecase

import com.romero.cedicard.domain.repository.DuenoRepository
import javax.inject.Inject

/** Devuelve un mapa idDueno -> nombre, para mostrar el nombre en vez del id. */
class GetDuenosUseCase @Inject constructor(
    private val repository: DuenoRepository
) {
    suspend operator fun invoke(): Result<Map<String, String>> =
        repository.getDuenos().map { lista -> lista.associate { it.id to it.nombre } }
}