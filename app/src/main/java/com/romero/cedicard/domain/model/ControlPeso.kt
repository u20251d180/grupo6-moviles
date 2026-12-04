package com.romero.cedicard.domain.model

/** Un control de peso y talla que registra el veterinario (HU06). */
data class ControlPeso(
    val id: String,
    val idMascota: String,
    val fecha: String,          // "2026-11-17"
    val pesoKg: Double,
    val tallaCm: Double,
    val veterinario: String = "",
    val observacion: String = ""  // ej. "Condición corporal ideal (5/9)"
)
