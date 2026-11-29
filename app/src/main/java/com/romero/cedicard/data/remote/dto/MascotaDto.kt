package com.romero.cedicard.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.romero.cedicard.domain.model.Mascota

data class MascotaDto(
    val id: String?,
    val nombre: String?,
    val especie: String?,
    val raza: String?,
    val sexo: String?,
    @SerializedName("fecha_nacimiento") val fechaNacimiento: String?,
    @SerializedName("peso_kg") val pesoKg: Double?,
    @SerializedName("id_dueno") val idDueno: String?,
    val esterilizado: Boolean?
) {
    fun toDomain() = Mascota(
        id = id ?: "",
        nombre = nombre ?: "",
        especie = especie ?: "",
        raza = raza ?: "",
        sexo = sexo ?: "",
        fechaNacimiento = fechaNacimiento ?: "",
        pesoKg = pesoKg ?: 0.0,
        idDueno = idDueno ?: "",
        esterilizado = esterilizado ?: false
    )
}