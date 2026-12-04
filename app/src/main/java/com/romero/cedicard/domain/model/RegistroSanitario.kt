package com.romero.cedicard.domain.model

/** Vacuna (HU04) o desparasitación (HU05) registrada por el veterinario. */
data class RegistroSanitario(
    val id: String,
    val idMascota: String,
    val tipo: String,            // "vacuna" o "desparasitacion"
    val nombre: String,          // "Antirrábica Felina", "Drontal Gato"
    val fecha: String,           // "2026-11-17"
    val proximaFecha: String,    // "2027-11-17"
    val lote: String = "",
    val veterinario: String = ""
)