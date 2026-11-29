package com.romero.cedicard.presentation.screen.carnet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.romero.cedicard.domain.usecase.GetMascotasUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CarnetViewModel @Inject constructor(
    private val getMascotasUseCase: GetMascotasUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CarnetUiState())
    val uiState: StateFlow<CarnetUiState> = _uiState.asStateFlow()

    init {
        cargarMascotas()
    }

    fun cargarMascotas() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            getMascotasUseCase()
                .onSuccess { lista ->
                    _uiState.update { it.copy(isLoading = false, mascotas = lista) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoading = false, error = e.message ?: "Error al cargar las mascotas")
                    }
                }
        }
    }
}