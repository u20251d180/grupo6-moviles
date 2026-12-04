package com.romero.cedicard.presentation.screen.recepcion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.romero.cedicard.domain.model.Mascota
import com.romero.cedicard.domain.model.RegistrosMascota
import com.romero.cedicard.domain.usecase.GetDuenosUseCase
import com.romero.cedicard.domain.usecase.GetMascotasUseCase
import com.romero.cedicard.domain.usecase.GetRegistrosUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BuscarMascotaUiState(
    val isLoading: Boolean = false,
    val mascotas: List<Mascota> = emptyList(),
    val busqueda: String = "",
    val error: String? = null,
    // Mascota tocada en la lista (se ve en la pestaña Carnet)
    val seleccionada: Mascota? = null,
    val registros: RegistrosMascota = RegistrosMascota(),
    // idDueno -> nombre (de GET /duenos)
    val nombresDueno: Map<String, String> = emptyMap()
) {
    fun nombreDueno(idDueno: String): String = nombresDueno[idDueno] ?: idDueno

    val mascotasFiltradas: List<Mascota>
        get() = if (busqueda.isBlank()) mascotas
        else mascotas.filter { it.nombre.contains(busqueda.trim(), ignoreCase = true) }
}

/** Lista de pacientes para la recepcionista (HU03). */
@HiltViewModel
class BuscarMascotaViewModel @Inject constructor(
    private val getMascotasUseCase: GetMascotasUseCase,
    private val getRegistrosUseCase: GetRegistrosUseCase,
    private val getDuenosUseCase: GetDuenosUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(BuscarMascotaUiState())
    val uiState: StateFlow<BuscarMascotaUiState> = _uiState.asStateFlow()

    init {
        cargarMascotas()
        cargarDuenos()
    }

    private fun cargarDuenos() {
        viewModelScope.launch {
            // Si falla, se sigue mostrando el id: no es un error grave
            getDuenosUseCase().onSuccess { mapa -> _uiState.update { it.copy(nombresDueno = mapa) } }
        }
    }

    fun cargarMascotas() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            // null = todas las mascotas de la clínica
            getMascotasUseCase(null)
                .onSuccess { lista -> _uiState.update { it.copy(isLoading = false, mascotas = lista) } }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message ?: "No se pudieron cargar las mascotas") }
                }
        }
    }

    fun onBusquedaChange(texto: String) {
        _uiState.update { it.copy(busqueda = texto) }
    }

    fun onMascotaClick(mascota: Mascota) {
        _uiState.update { it.copy(seleccionada = mascota, registros = RegistrosMascota()) }
        viewModelScope.launch {
            getRegistrosUseCase(mascota.id).onSuccess { r ->
                _uiState.update { it.copy(registros = r) }
            }
        }
    }
}