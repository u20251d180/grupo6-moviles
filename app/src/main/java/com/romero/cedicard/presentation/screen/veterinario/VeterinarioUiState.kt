package com.romero.cedicard.presentation.screen.veterinario

import com.romero.cedicard.domain.model.Mascota

data class VeterinarioUiState(
    val isLoading: Boolean = false,
    val mascotas: List<Mascota> = emptyList(),
    val busqueda: String = "",
    val mascotaSeleccionada: Mascota? = null,
    val error: String? = null
) {
    // SUPOSICIÓN: Mascota tiene un campo `nombre`.
    val mascotasFiltradas: List<Mascota>
        get() = if (busqueda.isBlank()) mascotas
        else mascotas.filter { it.nombre.contains(busqueda.trim(), ignoreCase = true) }
}
