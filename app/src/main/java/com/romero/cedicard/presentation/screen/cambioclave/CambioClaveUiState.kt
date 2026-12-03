package com.romero.cedicard.presentation.screen.cambioclave

data class CambioClaveUiState(
    val nombre: String = "",
    val usuario: String = "",
    val claveTemporal: String = "",
    val claveNueva: String = "",
    val confirmar: String = "",
    val mostrar: Boolean = false,
    val errores: Map<String, String> = emptyMap(),
    val errorGeneral: String? = null,
    val isLoading: Boolean = false
) {
    val tieneMinimo: Boolean get() = claveNueva.length >= 6
    val tieneLetrasYNumeros: Boolean
        get() = claveNueva.any { it.isLetter() } && claveNueva.any { it.isDigit() }
}