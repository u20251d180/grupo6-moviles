package com.romero.cedicard.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CambiarClaveRequestDto(
    @SerializedName("clave_actual") val claveActual: String,
    @SerializedName("clave_nueva") val claveNueva: String
)