package com.romero.cedicard.domain.model

/** Lo que el veterinario llena en un formulario. Cada tipo usa solo sus campos. */
data class NuevoRegistro(
    val idMascota: String,
    val tipo: String,               // "vacuna", "desparasitacion", "control", "cuidado"
    val fecha: String,              // "2026-11-17"
    val nombre: String? = null,     // vacuna o producto
    val proximaFecha: String? = null,
    val lote: String? = null,
    val pesoKg: Double? = null,
    val tallaCm: Double? = null,
    val corte: Boolean? = null,
    val bano: Boolean? = null,
    val observaciones: String? = null
)