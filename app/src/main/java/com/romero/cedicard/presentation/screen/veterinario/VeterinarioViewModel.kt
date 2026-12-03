package com.romero.cedicard.presentation.screen.veterinario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.romero.cedicard.domain.model.Mascota
import com.romero.cedicard.domain.usecase.GetMascotasUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VeterinarioViewModel @Inject constructor(
    private val getMascotasUseCase: GetMascotasUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(VeterinarioUiState())
    val uiState: StateFlow<VeterinarioUiState> = _uiState.asStateFlow()

    init {
        cargarMascotas()
    }

    fun cargarMascotas() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            // SUPOSICIÓN: GetMascotasUseCase es `suspend operator fun invoke(): Result<List<Mascota>>`.
            // Si devuelve un Flow o recibe el id del dueño, cambia solo este bloque.
            getMascotasUseCase()
                .onSuccess { lista ->
                    _uiState.update { it.copy(isLoading = false, mascotas = lista) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoading = false, error = e.message ?: "No se pudieron cargar las mascotas")
                    }
                }
        }
    }

    fun onBusquedaChange(texto: String) {
        _uiState.update { it.copy(busqueda = texto) }
    }

    fun onMascotaClick(mascota: Mascota) {
        _uiState.update { it.copy(mascotaSeleccionada = mascota) }
    }

    fun cerrarDetalle() {
        _uiState.update { it.copy(mascotaSeleccionada = null) }
    }

    fun limpiarError() {
        _uiState.update { it.copy(error = null) }
    }
}
