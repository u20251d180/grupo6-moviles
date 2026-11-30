package com.romero.cedicard.presentation.screen.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.romero.cedicard.data.session.SesionManager
import com.romero.cedicard.domain.model.CredencialesInvalidasException
import com.romero.cedicard.domain.model.Dueno
import com.romero.cedicard.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val sesion: SesionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onUsuarioChange(valor: String) =
        _uiState.update { it.copy(usuario = valor, error = false, mensajeError = null) }

    fun onClaveChange(valor: String) =
        _uiState.update { it.copy(clave = valor, error = false, mensajeError = null) }

    fun toggleClave() =
        _uiState.update { it.copy(mostrarClave = !it.mostrarClave) }

    fun onIngresar(onExito: (Dueno) -> Unit) {
        val estado = _uiState.value
        if (estado.isLoading) return

        if (estado.usuario.isBlank() || estado.clave.isBlank()) {
            _uiState.update { it.copy(error = true, mensajeError = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = false, mensajeError = null) }
            loginUseCase(estado.usuario, estado.clave)
                .onSuccess { dueno ->
                    sesion.iniciar(dueno)
                    _uiState.update { it.copy(isLoading = false) }
                    onExito(dueno)
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = true,
                            mensajeError = if (e is CredencialesInvalidasException) {
                                null
                            } else {
                                "No se pudo conectar con el servidor"
                            }
                        )
                    }
                }
        }
    }
}