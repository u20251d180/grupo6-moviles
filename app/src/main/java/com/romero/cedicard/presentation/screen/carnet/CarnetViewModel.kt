package com.romero.cedicard.presentation.screen.carnet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.romero.cedicard.data.session.SesionManager
import com.romero.cedicard.domain.model.Mascota
import com.romero.cedicard.domain.usecase.GetMascotasUseCase
import com.romero.cedicard.domain.usecase.GetRegistrosUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CarnetViewModel @Inject constructor(
    private val getMascotasUseCase: GetMascotasUseCase,
    private val getRegistrosUseCase: GetRegistrosUseCase,
    private val sesion: SesionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(CarnetUiState())
    val uiState: StateFlow<CarnetUiState> = _uiState.asStateFlow()

    init {
        _uiState.update { it.copy(nombreDueno = sesion.dueno.value?.nombre ?: "Demostración") }
        cargarMascotas()
    }

    fun cargarMascotas() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            // Con sesión de dueño solo se piden sus mascotas; sin sesión (acceso de demostración) se piden todas
            getMascotasUseCase(sesion.dueno.value?.id)
                .onSuccess { lista ->
                    _uiState.update { it.copy(isLoading = false, mascotas = lista) }
                    cargarRegistros(lista)
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoading = false, error = e.message ?: "Error al cargar las mascotas")
                    }
                }
        }
    }

    /** Pide a /registros lo de cada mascota (en paralelo) y lo junta. */
    private suspend fun cargarRegistros(mascotas: List<Mascota>) {
        val resultados = coroutineScope {
            mascotas.map { m -> async { getRegistrosUseCase(m.id).getOrNull() } }.awaitAll()
        }.filterNotNull()

        // Si falla una mascota no se muestra error: el carnet igual se ve, solo sin esos registros
        _uiState.update {
            it.copy(
                sanitarios = resultados.flatMap { r -> r.sanitarios },
                controles = resultados.flatMap { r -> r.controles },
                cuidados = resultados.flatMap { r -> r.cuidados }
            )
        }
    }
}