package com.romero.cedicard.domain.model

data class Mascota(
    val id: String,
    val nombre: String,
    val especie: String,
    val raza: String,
    val sexo: String,
    val fechaNacimiento: String,
    val pesoKg: Double,
    val idDueno: String,
    val esterilizado: Boolean
)