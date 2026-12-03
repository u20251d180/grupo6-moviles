package com.romero.cedicard.domain.model

data class Dueno(
    val id: String,
    val nombre: String,
    val dni: String,
    val telefono: String,
    val usuario: String,
    val debeCambiarClave: Boolean
)

data class NuevoDueno(
    val nombre: String,
    val dni: String,
    val telefono: String
)

// Resultado de registrar un dueño: la clave temporal solo llega esta vez
data class DuenoRegistrado(
    val dueno: Dueno,
    val claveTemporal: String
)

class CredencialesInvalidasException : Exception("Usuario o clave incorrectos")