package com.romero.cedicard.presentation.screen.veterinario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.romero.cedicard.domain.model.Mascota
import com.romero.cedicard.domain.model.NuevoRegistro
import com.romero.cedicard.domain.model.RegistrosMascota
import com.romero.cedicard.domain.usecase.GetDuenosUseCase
import com.romero.cedicard.domain.usecase.GetMascotasUseCase
import com.romero.cedicard.domain.usecase.GetRegistrosUseCase
import com.romero.cedicard.domain.usecase.RegistrarRegistroUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VeterinarioViewModel @Inject constructor(
    private val getMascotasUseCase: GetMascotasUseCase,
    private val getRegistrosUseCase: GetRegistrosUseCase,
    private val registrarRegistroUseCase: RegistrarRegistroUseCase,
    private val getDuenosUseCase: GetDuenosUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(VeterinarioUiState())
    val uiState: StateFlow<VeterinarioUiState> = _uiState.asStateFlow()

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

    // ---------------- Lista de pacientes ----------------
    fun cargarMascotas() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            // null = todas las mascotas (el veterinario ve a todos los pacientes)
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

    // ---------------- Historial clínico ----------------
    fun onMascotaClick(mascota: Mascota) {
        _uiState.update {
            it.copy(
                mascotaSeleccionada = mascota,
                registros = RegistrosMascota(),
                filtro = FiltroHistorial.TODOS,
                pestana = PestanaVet.HISTORIAL
            )
        }
        cargarRegistros(mascota.id)
    }

    fun cerrarDetalle() {
        _uiState.update { it.copy(mascotaSeleccionada = null, formulario = null, pestana = PestanaVet.BUSCAR) }
    }

    fun onPestana(p: PestanaVet) {
        _uiState.update { it.copy(pestana = p, formulario = null) }
    }

    fun onFiltroChange(filtro: FiltroHistorial) {
        _uiState.update { it.copy(filtro = filtro) }
    }

    private fun cargarRegistros(idMascota: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargandoRegistros = true) }
            getRegistrosUseCase(idMascota)
                .onSuccess { r -> _uiState.update { it.copy(cargandoRegistros = false, registros = r) } }
                .onFailure { e ->
                    _uiState.update { it.copy(cargandoRegistros = false, mensaje = e.message ?: "No se pudo cargar el historial") }
                }
        }
    }

    // ---------------- Formularios ----------------
    fun abrirFormulario(tipo: TipoRegistro) {
        _uiState.update { it.copy(formulario = tipo) }
    }

    fun cerrarFormulario() {
        _uiState.update { it.copy(formulario = null) }
    }

    fun guardar(nuevo: NuevoRegistro) {
        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true) }
            registrarRegistroUseCase(nuevo)
                .onSuccess {
                    _uiState.update { it.copy(guardando = false, formulario = null, mensaje = "Registro guardado") }
                    cargarRegistros(nuevo.idMascota)   // refresca el historial
                }
                .onFailure { e ->
                    _uiState.update { it.copy(guardando = false, mensaje = e.message ?: "No se pudo guardar") }
                }
        }
    }

    fun mensajeMostrado() {
        _uiState.update { it.copy(mensaje = null) }
    }
}