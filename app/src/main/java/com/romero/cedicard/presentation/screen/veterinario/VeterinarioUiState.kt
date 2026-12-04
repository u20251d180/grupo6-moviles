package com.romero.cedicard.presentation.screen.veterinario

import com.romero.cedicard.domain.model.Mascota
import com.romero.cedicard.domain.model.RegistrosMascota

/** Qué formulario está abierto. */
enum class TipoRegistro(val api: String, val titulo: String, val subtitulo: String) {
    VACUNA("vacuna", "Registrar vacuna", "Lista filtrada por especie, aplicación y próxima dosis"),
    DESPARASITACION("desparasitacion", "Registrar desparasitación", "Producto administrado, fecha y próxima fecha"),
    CONTROL("control", "Registrar peso y talla", "Control biométrico en kilogramos y centímetros"),
    CUIDADO("cuidado", "Cuidados", "Higiene y estética de la mascota (corte, baño)")
}

/** Pestañas de la barra de abajo (como en el prototipo). */
enum class PestanaVet(val titulo: String) {
    BUSCAR("Buscar"),
    HISTORIAL("Historial"),
    CARNET("Carnet")
}

/** Filtros del historial clínico. */
enum class FiltroHistorial(val titulo: String) {
    TODOS("Todos"),
    VACUNAS("Vacunas"),
    DESPARASITACION("Desparasitación"),
    CONTROLES("Peso y talla"),
    CUIDADOS("Cuidados")
}

data class VeterinarioUiState(
    val pestana: PestanaVet = PestanaVet.BUSCAR,
    // Lista de pacientes
    val isLoading: Boolean = false,
    val mascotas: List<Mascota> = emptyList(),
    val busqueda: String = "",
    val error: String? = null,
    // Historial de la mascota elegida
    val mascotaSeleccionada: Mascota? = null,
    val registros: RegistrosMascota = RegistrosMascota(),
    val cargandoRegistros: Boolean = false,
    val filtro: FiltroHistorial = FiltroHistorial.TODOS,
    // Formulario abierto (null = ninguno)
    val formulario: TipoRegistro? = null,
    val guardando: Boolean = false,
    // Mensaje corto para mostrar en un Toast
    val mensaje: String? = null,
    // idDueno -> nombre (de GET /duenos)
    val nombresDueno: Map<String, String> = emptyMap()
) {
    fun nombreDueno(idDueno: String): String = nombresDueno[idDueno] ?: idDueno

    val mascotasFiltradas: List<Mascota>
        get() = if (busqueda.isBlank()) mascotas
        else mascotas.filter { it.nombre.contains(busqueda.trim(), ignoreCase = true) }
}