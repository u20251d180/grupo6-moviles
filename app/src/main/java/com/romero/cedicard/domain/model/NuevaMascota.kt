package com.romero.cedicard.domain.model

data class NuevaMascota(
    val nombre: String,
    val especie: String,
    val raza: String,
    val sexo: String,
    val fechaNacimiento: String,
    val idDueno: String
)