package com.romero.cedicard.presentation.screen.cambioclave

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.romero.cedicard.data.session.SesionManager
import com.romero.cedicard.domain.usecase.CambiarClaveUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class CambioClaveViewModel @Inject constructor(
    private val cambiarClaveUseCase: CambiarClaveUseCase,
    private val sesion: SesionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CambioClaveUiState(
            nombre = sesion.dueno.value?.nombre.orEmpty(),
            usuario = sesion.dueno.value?.usuario.orEmpty()
        )
    )
    val uiState: StateFlow<CambioClaveUiState> = _uiState.asStateFlow()

    // Al editar un campo se limpia su aviso de error
    private fun editar(campo: String, cambio: (CambioClaveUiState) -> CambioClaveUiState) {
        _uiState.update { cambio(it).copy(errores = it.errores - campo, errorGeneral = null) }
    }

    fun onClaveTemporalChange(valor: String) =
        editar("temporal") { it.copy(claveTemporal = valor) }

    fun onClaveNuevaChange(valor: String) =
        editar("nueva") { it.copy(claveNueva = valor) }

    fun onConfirmarChange(valor: String) =
        editar("confirmar") { it.copy(confirmar = valor) }

    fun toggleMostrar() =
        _uiState.update { it.copy(mostrar = !it.mostrar) }

    fun onGuardar(onExito: () -> Unit) {
        val estado = _uiState.value
        if (estado.isLoading) return

        val errores = validar(estado)
        if (errores.isNotEmpty()) {
            _uiState.update { it.copy(errores = errores) }
            return
        }

        val idDueno = sesion.dueno.value?.id
        if (idDueno == null) {
            _uiState.update { it.copy(errorGeneral = "La sesión expiró. Vuelve a ingresar.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorGeneral = null) }
            cambiarClaveUseCase(idDueno, estado.claveTemporal, estado.claveNueva)
                .onSuccess {
                    sesion.claveCambiada()
                    _uiState.update { it.copy(isLoading = false) }
                    onExito()
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorGeneral = if (e is IOException) {
                                "No se pudo conectar con el servidor. Revisa tu conexión."
                            } else {
                                e.message ?: "No se pudo cambiar la clave"
                            }
                        )
                    }
                }
        }
    }

    private fun validar(s: CambioClaveUiState): Map<String, String> {
        val errores = mutableMapOf<String, String>()
        if (s.claveTemporal.isBlank()) {
            errores["temporal"] = "Ingresa la clave temporal"
        }
        if (!s.tieneMinimo || !s.tieneLetrasYNumeros) {
            errores["nueva"] = "La nueva clave debe tener mínimo 6 caracteres, con letras y números"
        } else if (s.claveNueva == s.claveTemporal) {
            errores["nueva"] = "La nueva clave debe ser distinta de la temporal"
        }
        if (s.confirmar != s.claveNueva) {
            errores["confirmar"] = "Las claves no coinciden"
        }
        return errores
    }
}