package com.romero.cedicard.domain.model

/** Todo lo que el veterinario registró, separado por tipo. */
data class RegistrosMascota(
    val sanitarios: List<RegistroSanitario> = emptyList(),
    val controles: List<ControlPeso> = emptyList(),
    val cuidados: List<Cuidado> = emptyList()
)