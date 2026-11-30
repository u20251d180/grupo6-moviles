package com.romero.cedicard.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.romero.cedicard.domain.model.NuevaMascota

data class MascotaRequestDto(
    val nombre: String,
    val especie: String,
    val raza: String,
    val sexo: String,
    @SerializedName("fecha_nacimiento") val fechaNacimiento: String,
    @SerializedName("id_dueno") val idDueno: String
)

fun NuevaMascota.toRequestDto() = MascotaRequestDto(
    nombre = nombre,
    especie = especie,
    raza = raza,
    sexo = sexo,
    fechaNacimiento = fechaNacimiento,
    idDueno = idDueno
)