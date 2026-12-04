package com.romero.cedicard.presentation.screen.carnet

import com.romero.cedicard.domain.model.ControlPeso
import com.romero.cedicard.domain.model.Cuidado
import com.romero.cedicard.domain.model.Mascota
import com.romero.cedicard.domain.model.RegistroSanitario

data class CarnetUiState(
    val isLoading: Boolean = false,
    val mascotas: List<Mascota> = emptyList(),
    val nombreDueno: String = "",
    val error: String? = null,
    // Registros del veterinario (de todas las mascotas del dueño)
    val sanitarios: List<RegistroSanitario> = emptyList(),
    val controles: List<ControlPeso> = emptyList(),
    val cuidados: List<Cuidado> = emptyList()
)