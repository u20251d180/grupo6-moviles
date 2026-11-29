package com.romero.cedicard.presentation.screen.recepcion

data class RecepcionUiState(
    val nombre: String = "",
    val especie: String = "",
    val raza: String = "",
    val sexo: String = "",
    val fechaNacimiento: String = "",
    val pesoKg: String = "",
    val esterilizado: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)