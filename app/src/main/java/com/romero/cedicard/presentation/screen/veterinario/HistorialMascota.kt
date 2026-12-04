package com.romero.cedicard.presentation.screen.veterinario

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bathtub
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.romero.cedicard.domain.model.Mascota
import com.romero.cedicard.presentation.screen.carnet.Borde
import com.romero.cedicard.presentation.screen.carnet.Rojo
import com.romero.cedicard.presentation.screen.carnet.RojoSuave
import com.romero.cedicard.presentation.screen.carnet.Tarjeta
import com.romero.cedicard.presentation.screen.carnet.TextoGris

/** Una fila de la línea de tiempo (sirve para cualquier tipo de registro). */
private data class ItemHistorial(
    val fecha: String,
    val titulo: String,
    val detalle: String,
    val icono: ImageVector,
    val filtro: FiltroHistorial,
    val proximaFecha: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialMascota(
    mascota: Mascota,
    state: VeterinarioUiState,
    onVolver: () -> Unit,
    onFiltro: (FiltroHistorial) -> Unit,
    onNuevo: (TipoRegistro) -> Unit
) {
    var mostrarMenu by remember { mutableStateOf(false) }
    val r = state.registros

    // Junta todo en una sola lista ordenada por fecha (más reciente primero)
    val items = remember(r) {
        (r.sanitarios.map {
            val esVacuna = it.tipo == "vacuna"
            ItemHistorial(
                fecha = it.fecha,
                titulo = if (esVacuna) "Vacuna · ${it.nombre}" else "Desparasitación · ${it.nombre}",
                detalle = listOf(if (it.lote.isNotBlank()) "Lote ${it.lote}" else "", it.veterinario)
                    .filter { d -> d.isNotBlank() }.joinToString(" · "),
                icono = if (esVacuna) Icons.Filled.Vaccines else Icons.Filled.Shield,
                filtro = if (esVacuna) FiltroHistorial.VACUNAS else FiltroHistorial.DESPARASITACION,
                proximaFecha = it.proximaFecha
            )
        } + r.controles.map {
            ItemHistorial(
                fecha = it.fecha,
                titulo = "Peso y talla · ${it.pesoKg} kg · ${it.tallaCm} cm",
                detalle = listOf(it.veterinario, it.observacion).filter { d -> d.isNotBlank() }.joinToString(" · "),
                icono = Icons.Filled.MonitorWeight,
                filtro = FiltroHistorial.CONTROLES
            )
        } + r.cuidados.map {
            ItemHistorial(
                fecha = it.fecha,
                titulo = when {
                    it.corte && it.bano -> "Cuidado · Corte y baño"
                    it.corte -> "Cuidado · Corte"
                    else -> "Cuidado · Baño"
                },
                detalle = "",
                icono = if (it.corte) Icons.Filled.ContentCut else Icons.Filled.Bathtub,
                filtro = FiltroHistorial.CUIDADOS
            )
        }).sortedByDescending { it.fecha }
    }
    val visibles = if (state.filtro == FiltroHistorial.TODOS) items else items.filter { it.filtro == state.filtro }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onVolver, contentPadding = PaddingValues(0.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Rojo, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Volver a búsqueda", color = Rojo)
        }

        CabeceraMascota(mascota)

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Historial clínico", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Línea de tiempo", color = TextoGris, fontSize = 12.sp)
            }
            Button(
                onClick = { mostrarMenu = true },
                colors = ButtonDefaults.buttonColors(containerColor = Rojo),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Nuevo registro")
            }
        }

        // Filtros
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FiltroHistorial.values().forEach { f ->
                FilterChip(
                    selected = state.filtro == f,
                    onClick = { onFiltro(f) },
                    label = { Text(f.titulo, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Rojo,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        when {
            state.cargandoRegistros -> Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Rojo)
            }
            visibles.isEmpty() -> Tarjeta {
                Text("Sin registros todavía.", fontWeight = FontWeight.SemiBold)
                Text("Toca \"Nuevo registro\" para agregar el primero.", color = TextoGris, fontSize = 13.sp)
            }
            else -> visibles.forEach { FilaHistorial(it) }
        }
    }

    if (mostrarMenu) {
        ModalBottomSheet(
            onDismissRequest = { mostrarMenu = false },
            containerColor = Color.White
        ) {
            Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 32.dp)) {
                Text("Nuevo registro clínico", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Paciente: ${mascota.nombre}", color = TextoGris, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
                TipoRegistro.values().forEach { tipo ->
                    OpcionMenu(tipo) {
                        mostrarMenu = false
                        onNuevo(tipo)
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun CabeceraMascota(m: Mascota) {
    Tarjeta {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(RojoSuave),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.Pets, null, tint = Rojo) }
            Spacer(Modifier.width(12.dp))
            Column {
                Row {
                    Text(m.nombre, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(" · ${m.especie}", color = Rojo, fontSize = 13.sp, modifier = Modifier.align(Alignment.CenterVertically))
                }
                Text("${m.raza} · ${m.sexo} · ${m.pesoKg} kg", color = TextoGris, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun FilaHistorial(item: ItemHistorial) {
    Tarjeta {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                Modifier.size(36.dp).clip(CircleShape).background(RojoSuave),
                contentAlignment = Alignment.Center
            ) { Icon(item.icono, null, tint = Rojo, modifier = Modifier.size(18.dp)) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(item.titulo, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                if (item.detalle.isNotBlank()) Text(item.detalle, color = TextoGris, fontSize = 12.sp)
                item.proximaFecha?.takeIf { it.isNotBlank() }?.let { prox ->
                    val vencida = prox < hoyHistorial()
                    Text(
                        if (vencida) "Vencida · era el $prox" else "Al día · próxima $prox",
                        color = if (vencida) Rojo else Color(0xFF2E7D32),
                        fontSize = 12.sp
                    )
                }
            }
            Text(item.fecha, color = Rojo, fontSize = 12.sp)
        }
    }
}

@Composable
private fun OpcionMenu(tipo: TipoRegistro, onClick: () -> Unit) {
    val icono = when (tipo) {
        TipoRegistro.VACUNA -> Icons.Filled.Vaccines
        TipoRegistro.DESPARASITACION -> Icons.Filled.Shield
        TipoRegistro.CONTROL -> Icons.Filled.MonitorWeight
        TipoRegistro.CUIDADO -> Icons.Filled.ContentCut
    }
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Borde),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(RojoSuave),
                contentAlignment = Alignment.Center
            ) { Icon(icono, null, tint = Rojo, modifier = Modifier.size(20.dp)) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(tipo.titulo, fontWeight = FontWeight.SemiBold)
                Text(tipo.subtitulo, color = TextoGris, fontSize = 12.sp, maxLines = 1)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = TextoGris)

        }

    }
}
private fun hoyHistorial(): String {
    val c = java.util.Calendar.getInstance()
    return "%04d-%02d-%02d".format(
        c.get(java.util.Calendar.YEAR),
        c.get(java.util.Calendar.MONTH) + 1,
        c.get(java.util.Calendar.DAY_OF_MONTH)
    )
}