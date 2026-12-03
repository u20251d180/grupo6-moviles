package com.romero.cedicard.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.romero.cedicard.domain.model.Dueno

data class DuenoDto(
    val id: String?,
    val nombre: String?,
    val dni: String?,
    val telefono: String?,
    val usuario: String?,
    @SerializedName("debe_cambiar_clave") val debeCambiarClave: Boolean?,
    @SerializedName("clave_temporal") val claveTemporal: String?
) {
    fun toDomain() = Dueno(
        id = id ?: "",
        nombre = nombre ?: "",
        dni = dni ?: "",
        telefono = telefono ?: "",
        usuario = usuario ?: "",
        debeCambiarClave = debeCambiarClave ?: false
    )
}