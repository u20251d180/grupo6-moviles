package com.romero.cedicard.presentation.screen.recepcion

import com.romero.cedicard.domain.model.Dueno
import com.romero.cedicard.domain.model.DuenoRegistrado
import com.romero.cedicard.domain.model.Mascota

enum class PasoRecepcion { BUSCAR, FORMULARIO, EXITO }

data class RecepcionUiState(
    val paso: PasoRecepcion = PasoRecepcion.BUSCAR,

    // Dueño
    val dni: String = "",
    val duenoExistente: Dueno? = null,
    val nombreDueno: String = "",
    val telefono: String = "",

    // Mascota
    val especie: String = "Gato",
    val nombreMascota: String = "",
    val edad: String = "",
    val sexo: String = "",
    val raza: String = "",

    // Estado de la pantalla
    val errores: Map<String, String> = emptyMap(),
    val isLoading: Boolean = false,
    val errorGeneral: String? = null,

    // Resultado del registro
    val mascotaRegistrada: Mascota? = null,
    val credenciales: DuenoRegistrado? = null
)