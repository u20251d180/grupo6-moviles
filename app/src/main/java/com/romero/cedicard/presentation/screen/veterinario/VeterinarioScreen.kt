package com.romero.cedicard.presentation.screen.veterinario

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.romero.cedicard.domain.model.Mascota
import com.romero.cedicard.presentation.screen.carnet.Borde
import com.romero.cedicard.presentation.screen.carnet.Fondo
import com.romero.cedicard.presentation.screen.carnet.Rojo
import com.romero.cedicard.presentation.screen.carnet.RojoSuave
import com.romero.cedicard.presentation.screen.carnet.TextoGris

/**
 * Pantalla del veterinario con barra de abajo (como el prototipo):
 *  Buscar    -> lista de pacientes
 *  Historial -> historial clínico de la mascota elegida (+ formularios)
 *  Carnet    -> carnet de la mascota (vista veterinaria, HU15)
 */
@Composable
fun VeterinarioScreen(
    viewModel: VeterinarioViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val mascota = state.mascotaSeleccionada

    // Mensajes cortos ("Registro guardado", errores)
    LaunchedEffect(state.mensaje) {
        state.mensaje?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.mensajeMostrado()
        }
    }

    // Botón atrás del celular: formulario -> pestaña -> Buscar
    BackHandler(enabled = state.formulario != null || state.pestana != PestanaVet.BUSCAR) {
        if (state.formulario != null) viewModel.cerrarFormulario() else viewModel.onPestana(PestanaVet.BUSCAR)
    }

    Scaffold(
        containerColor = Fondo,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            // Se oculta mientras llenas un formulario, para dejar espacio al teclado
            if (state.formulario == null) {
                NavigationBar(containerColor = Color.White) {
                    PestanaVet.values().forEach { p ->
                        NavigationBarItem(
                            selected = state.pestana == p,
                            onClick = { viewModel.onPestana(p) },
                            icon = {
                                Icon(
                                    when (p) {
                                        PestanaVet.BUSCAR -> Icons.Filled.Search
                                        PestanaVet.HISTORIAL -> Icons.AutoMirrored.Filled.Assignment
                                        PestanaVet.CARNET -> Icons.Filled.Badge
                                    }, null
                                )
                            },
                            label = { Text(p.titulo) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Rojo,
                                selectedTextColor = Rojo,
                                indicatorColor = RojoSuave
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                state.formulario != null && mascota != null -> FormularioRegistro(
                    mascota = mascota,
                    tipo = state.formulario!!,
                    guardando = state.guardando,
                    onGuardar = viewModel::guardar,
                    onVolver = viewModel::cerrarFormulario
                )
                state.pestana == PestanaVet.BUSCAR -> ListaPacientes(state, viewModel)
                mascota == null -> SinMascota { viewModel.onPestana(PestanaVet.BUSCAR) }
                state.pestana == PestanaVet.HISTORIAL -> HistorialMascota(
                    mascota = mascota,
                    state = state,
                    onVolver = viewModel::cerrarDetalle,
                    onFiltro = viewModel::onFiltroChange,
                    onNuevo = viewModel::abrirFormulario
                )
                else -> CarnetVeterinario(mascota, state.registros, state.nombreDueno(mascota.idDueno))
            }
        }
    }
}

/** Cuando tocas Historial o Carnet sin haber elegido una mascota. */
@Composable
private fun SinMascota(onBuscar: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.Pets, null, tint = Rojo, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(12.dp))
        Text("Primero elige una mascota", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text("Búscala en la pestaña Buscar y tócala.", color = TextoGris)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onBuscar, colors = ButtonDefaults.buttonColors(containerColor = Rojo)) {
            Text("Ir a Buscar")
        }
    }
}

@Composable
private fun ListaPacientes(state: VeterinarioUiState, viewModel: VeterinarioViewModel) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Consulta veterinaria · CEDIVET Hospital", color = Rojo, fontSize = 12.sp)
        Text("Buscar mascota", fontSize = 22.sp, fontWeight = FontWeight.Bold)

        OutlinedTextField(
            value = state.busqueda,
            onValueChange = viewModel::onBusquedaChange,
            placeholder = { Text("Buscar por nombre de mascota") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
        )

        Row(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Text("Pacientes registrados", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text("${state.mascotasFiltradas.size} resultados", color = TextoGris, fontSize = 12.sp)
        }

        when {
            state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Rojo)
            }
            state.error != null -> Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(state.error, color = MaterialTheme.colorScheme.error)
                Button(onClick = viewModel::cargarMascotas, colors = ButtonDefaults.buttonColors(containerColor = Rojo)) {
                    Text("Reintentar")
                }
            }
            state.mascotasFiltradas.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No hay mascotas con ese nombre", color = TextoGris)
            }
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.mascotasFiltradas, key = { it.id }) { m ->
                    FilaPaciente(m, state.nombreDueno(m.idDueno)) { viewModel.onMascotaClick(m) }
                }
            }
        }
    }
}

@Composable
private fun FilaPaciente(m: Mascota, nombreDueno: String, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Borde),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(RojoSuave),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.Pets, null, tint = Rojo, modifier = Modifier.size(20.dp)) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(m.nombre, fontWeight = FontWeight.SemiBold)
                Text("${m.especie} · ${m.raza} · ${m.sexo}", color = TextoGris, fontSize = 12.sp)
                Text("Dueño: $nombreDueno", color = Rojo, fontSize = 12.sp)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = TextoGris)
        }
    }
}