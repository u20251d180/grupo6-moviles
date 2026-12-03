package com.romero.cedicard.data.remote.dto

import com.romero.cedicard.domain.model.NuevoDueno

data class DuenoRequestDto(
    val nombre: String,
    val dni: String,
    val telefono: String
)

fun NuevoDueno.toRequestDto() = DuenoRequestDto(
    nombre = nombre,
    dni = dni,
    telefono = telefono
)