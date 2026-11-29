package com.romero.cedicard.presentation.screen.carnet

import com.romero.cedicard.domain.model.Mascota

data class CarnetUiState(
    val isLoading: Boolean = false,
    val mascotas: List<Mascota> = emptyList(),
    val error: String? = null
)