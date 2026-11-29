package com.romero.cedicard.data.remote

import com.google.gson.JsonParser
import retrofit2.HttpException

fun HttpException.mensajeApi(): String? {
    val cuerpo = response()?.errorBody()?.string() ?: return null
    return runCatching {
        JsonParser.parseString(cuerpo).asJsonObject.get("message")?.asString
    }.getOrNull()
}