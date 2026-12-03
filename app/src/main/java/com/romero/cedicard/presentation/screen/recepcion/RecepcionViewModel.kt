package com.romero.cedicard.presentation.screen.recepcion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.romero.cedicard.domain.model.NuevaMascota
import com.romero.cedicard.domain.model.NuevoDueno
import com.romero.cedicard.domain.usecase.BuscarDuenoUseCase
import com.romero.cedicard.domain.usecase.RegistrarDuenoUseCase
import com.romero.cedicard.domain.usecase.RegistrarMascotaUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class RecepcionViewModel @Inject constructor(
    private val buscarDuenoUseCase: BuscarDuenoUseCase,
    private val registrarDuenoUseCase: RegistrarDuenoUseCase,
    private val registrarMascotaUseCase: RegistrarMascotaUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecepcionUiState())
    val uiState: StateFlow<RecepcionUiState> = _uiState.asStateFlow()

    // Al editar un campo se limpia su aviso de error
    private fun editar(campo: String, cambio: (RecepcionUiState) -> RecepcionUiState) {
        _uiState.update { cambio(it).copy(errores = it.errores - campo, errorGeneral = null) }
    }

    fun onDniChange(valor: String) =
        editar("dni") { it.copy(dni = valor.filter { c -> c.isDigit() }.take(8)) }

    fun onNombreDuenoChange(valor: String) =
        editar("nombreDueno") { it.copy(nombreDueno = valor) }

    fun onTelefonoChange(valor: String) =
        editar("telefono") { it.copy(telefono = valor.filter { c -> c.isDigit() }.take(9)) }

    fun onEspecieChange(valor: String) =
        editar("especie") { it.copy(especie = valor) }

    fun onNombreMascotaChange(valor: String) =
        editar("nombreMascota") { it.copy(nombreMascota = valor) }

    fun onEdadChange(valor: String) =
        editar("edad") { it.copy(edad = valor.filter { c -> c.isDigit() }.take(2)) }

    fun onSexoChange(valor: String) =
        editar("sexo") { it.copy(sexo = valor) }

    fun onRazaChange(valor: String) =
        editar("raza") { it.copy(raza = valor) }

    fun onBuscar() {
        val estado = _uiState.value
        if (estado.isLoading) return

        if (estado.dni.length != 8) {
            _uiState.update { it.copy(errores = it.errores + ("dni" to "El DNI debe tener 8 dígitos")) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorGeneral = null) }
            buscarDuenoUseCase(estado.dni)
                .onSuccess { dueno ->
                    _uiState.update {
                        it.copy(isLoading = false, paso = PasoRecepcion.FORMULARIO, duenoExistente = dueno)
                    }
                }
                .onFailure { e -> fallar(e) }
        }
    }

    fun onGuardar() {
        val estado = _uiState.value
        if (estado.isLoading) return

        val errores = validar(estado)
        if (errores.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    errores = errores,
                    errorGeneral = "Faltan campos obligatorios o contienen datos inválidos. Revisa los avisos señalados."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorGeneral = null) }

            // 1. Dueño: si ya existe se usa su id; si es nuevo se registra primero
            val idDueno: String = estado.duenoExistente?.id ?: run {
                val registrado = registrarDuenoUseCase(
                    NuevoDueno(estado.nombreDueno.trim(), estado.dni, estado.telefono)
                ).getOrElse { e ->
                    fallar(e)
                    return@launch
                }
                // Se guarda enseguida para no perder la clave temporal si falla el registro de la mascota
                _uiState.update { it.copy(duenoExistente = registrado.dueno, credenciales = registrado) }
                registrado.dueno.id
            }

            // 2. Mascota
            val nueva = NuevaMascota(
                nombre = estado.nombreMascota.trim(),
                especie = estado.especie,
                raza = estado.raza.trim(),
                sexo = estado.sexo,
                fechaNacimiento = LocalDate.now().minusYears(estado.edad.toLong()).toString(),
                idDueno = idDueno
            )
            registrarMascotaUseCase(nueva)
                .onSuccess { mascota ->
                    _uiState.update {
                        it.copy(isLoading = false, paso = PasoRecepcion.EXITO, mascotaRegistrada = mascota)
                    }
                }
                .onFailure { e -> fallar(e) }
        }
    }

    fun onNuevoRegistro() {
        _uiState.value = RecepcionUiState()
    }

    private fun validar(s: RecepcionUiState): Map<String, String> {
        val errores = mutableMapOf<String, String>()
        if (s.duenoExistente == null) {
            if (s.nombreDueno.isBlank()) errores["nombreDueno"] = "Ingresa el nombre completo del dueño"
            if (s.telefono.length != 9) errores["telefono"] = "Ingresa un teléfono de 9 dígitos"
        }
        if (s.nombreMascota.isBlank()) errores["nombreMascota"] = "Ingresa el nombre de la mascota"
        val edad = s.edad.toIntOrNull()
        if (edad == null || edad > 30) errores["edad"] = "Ingresa una edad entre 0 y 30 años"
        if (s.sexo.isBlank()) errores["sexo"] = "Selecciona el sexo"
        if (s.raza.isBlank()) errores["raza"] = "Ingresa la raza"
        return errores
    }

    private fun fallar(e: Throwable) {
        val mensaje = if (e is IOException) {
            "No se pudo conectar con el servidor. Revisa tu conexión."
        } else {
            e.message ?: "Ocurrió un error inesperado"
        }
        _uiState.update { it.copy(isLoading = false, errorGeneral = mensaje) }
    }
}