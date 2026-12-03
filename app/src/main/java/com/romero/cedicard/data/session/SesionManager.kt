package com.romero.cedicard.data.session

import com.romero.cedicard.domain.model.Dueno
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SesionManager @Inject constructor() {

    private val _dueno = MutableStateFlow<Dueno?>(null)
    val dueno: StateFlow<Dueno?> = _dueno.asStateFlow()

    fun iniciar(dueno: Dueno) {
        _dueno.value = dueno
    }

    // Después de cambiar la clave temporal, ya no se vuelve a pedir
    fun claveCambiada() {
        _dueno.value = _dueno.value?.copy(debeCambiarClave = false)
    }

    fun cerrar() {
        _dueno.value = null
    }
}