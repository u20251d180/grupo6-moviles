package com.romero.cedicard.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.romero.cedicard.domain.model.NuevoRegistro

/** Body del POST /registros. Gson no envía los campos null. */
data class RegistroRequestDto(
    @SerializedName("id_mascota") val idMascota: String,
    val tipo: String,
    val fecha: String,
    val nombre: String?,
    @SerializedName("proxima_fecha") val proximaFecha: String?,
    val lote: String?,
    @SerializedName("peso_kg") val pesoKg: Double?,
    @SerializedName("talla_cm") val tallaCm: Double?,
    val corte: Boolean?,
    val bano: Boolean?,
    val observaciones: String?
)

fun NuevoRegistro.toRequestDto() = RegistroRequestDto(
    idMascota = idMascota,
    tipo = tipo,
    fecha = fecha,
    nombre = nombre,
    proximaFecha = proximaFecha,
    lote = lote?.takeIf { it.isNotBlank() },
    pesoKg = pesoKg,
    tallaCm = tallaCm,
    corte = corte,
    bano = bano,
    observaciones = observaciones?.takeIf { it.isNotBlank() }
)