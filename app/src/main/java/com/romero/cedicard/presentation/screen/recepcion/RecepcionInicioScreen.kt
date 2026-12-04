package com.romero.cedicard.presentation.screen.recepcion

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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

@Composable
fun RecepcionInicioScreen(
    buscarViewModel: BuscarMascotaViewModel = hiltViewModel()
) {
    var pestana by rememberSaveable() { mutableStateOf(0) }   // 0 = Buscar, 1 = Registrar

    Scaffold(
        containerColor = Fondo,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    selected = pestana == 0,
                    onClick = {
                        pestana = 0
                        buscarViewModel.cargarMascotas()   // refresca por si se registró una nueva
                    },
                    icon = { Icon(Icons.Filled.Search, null) },
                    label = { Text("Buscar") },
                    colors = coloresItem()
                )
                NavigationBarItem(
                    selected = pestana == 1,
                    onClick = { pestana = 1 },
                    icon = { Icon(Icons.Filled.Add, null) },
                    label = { Text("Registrar") },
                    colors = coloresItem()
                )
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (pestana) {
                0 -> BuscarMascota(buscarViewModel, onRegistrar = { pestana = 1 })
                else -> RecepcionScreen()
            }
        }
    }
}

@Composable
private fun coloresItem() = NavigationBarItemDefaults.colors(
    selectedIconColor = Rojo,
    selectedTextColor = Rojo,
    indicatorColor = RojoSuave
)

@Composable
private fun BuscarMascota(viewModel: BuscarMascotaViewModel, onRegistrar: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Recepción · CEDIVET Hospital", color = Rojo, fontSize = 12.sp)
        Text("Buscar mascota", fontSize = 22.sp, fontWeight = FontWeight.Bold)

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Borde),
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
        ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = state.busqueda,
                    onValueChange = viewModel::onBusquedaChange,
                    placeholder = { Text("Buscar por nombre de mascota") },
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = onRegistrar,
                    colors = ButtonDefaults.buttonColors(containerColor = Rojo),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Registrar nueva mascota", fontWeight = FontWeight.SemiBold)
                }
            }
        }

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
                Text(state.error ?: "", color = MaterialTheme.colorScheme.error)
                Button(onClick = viewModel::cargarMascotas, colors = ButtonDefaults.buttonColors(containerColor = Rojo)) {
                    Text("Reintentar")
                }
            }
            state.mascotasFiltradas.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No hay mascotas con ese nombre", color = TextoGris)
            }
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.mascotasFiltradas, key = { it.id }) { m -> FilaPacienteRecepcion(m) }
            }
        }
    }
}

@Composable
private fun FilaPacienteRecepcion(m: Mascota) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Borde),
        modifier = Modifier.fillMaxWidth()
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
                Text("Dueño: ${m.idDueno}", color = Rojo, fontSize = 12.sp)
            }
        }
    }
}