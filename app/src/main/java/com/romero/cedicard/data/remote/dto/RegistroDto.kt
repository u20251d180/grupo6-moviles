package com.romero.cedicard.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.romero.cedicard.domain.model.ControlPeso
import com.romero.cedicard.domain.model.Cuidado
import com.romero.cedicard.domain.model.RegistroSanitario
import com.romero.cedicard.domain.model.RegistrosMascota

data class RegistroDto(
    val id: String?,
    @SerializedName("id_mascota") val idMascota: String?,
    val tipo: String?,
    val fecha: String?,
    val veterinario: String?,
    val observaciones: String?,
    val nombre: String?,
    @SerializedName("proxima_fecha") val proximaFecha: String?,
    val lote: String?,
    @SerializedName("peso_kg") val pesoKg: Double?,
    @SerializedName("talla_cm") val tallaCm: Double?,
    val corte: Boolean?,
    val bano: Boolean?
)

data class RegistrosDataDto(
    val items: List<RegistroDto>?
)

/** Separa la lista que llega de la API en vacunas/desparasitaciones, controles y cuidados. */
fun List<RegistroDto>.toDomain(): RegistrosMascota = RegistrosMascota(
    sanitarios = filter { it.tipo == "vacuna" || it.tipo == "desparasitacion" }.map {
        RegistroSanitario(
            id = it.id ?: "",
            idMascota = it.idMascota ?: "",
            tipo = it.tipo ?: "",
            nombre = it.nombre ?: "",
            fecha = it.fecha ?: "",
            proximaFecha = it.proximaFecha ?: "",
            lote = it.lote ?: "",
            veterinario = it.veterinario ?: ""
        )
    },
    controles = filter { it.tipo == "control" }.map {
        ControlPeso(
            id = it.id ?: "",
            idMascota = it.idMascota ?: "",
            fecha = it.fecha ?: "",
            pesoKg = it.pesoKg ?: 0.0,
            tallaCm = it.tallaCm ?: 0.0,
            veterinario = it.veterinario ?: "",
            observacion = it.observaciones ?: ""
        )
    },
    cuidados = filter { it.tipo == "cuidado" }.map {
        Cuidado(
            id = it.id ?: "",
            idMascota = it.idMascota ?: "",
            fecha = it.fecha ?: "",
            corte = it.corte ?: false,
            bano = it.bano ?: false
        )
    }
)