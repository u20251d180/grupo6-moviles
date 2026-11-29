package com.romero.cedicard.presentation.screen.login

data class LoginUiState(
    val usuario: String = "",
    val clave: String = "",
    val mostrarClave: Boolean = false,
    val isLoading: Boolean = false,
    val error: Boolean = false,
    // Si es null y hay error, significa "usuario o clave incorrectos"
    val mensajeError: String? = null
)