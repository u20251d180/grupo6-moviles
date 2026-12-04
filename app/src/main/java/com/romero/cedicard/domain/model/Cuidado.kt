package com.romero.cedicard.domain.model

/** Un cuidado de higiene/estética que registra el veterinario (HU07). */
data class Cuidado(
    val id: String,
    val idMascota: String,
    val fecha: String,          // "2026-10-20"
    val corte: Boolean,
    val bano: Boolean
)
