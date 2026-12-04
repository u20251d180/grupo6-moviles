package com.romero.cedicard.presentation.screen.carnet

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.romero.cedicard.domain.model.ControlPeso
import com.romero.cedicard.domain.model.Cuidado
import com.romero.cedicard.domain.model.Mascota
import com.romero.cedicard.domain.model.RegistroSanitario
import java.util.Calendar

// ---------- Colores del prototipo (si ya los tienes en ui.theme, usa los tuyos) ----------
internal val Rojo = Color(0xFFC8102E)
internal val RojoSuave = Color(0xFFFDECEE)
internal val Fondo = Color(0xFFF8F5F4)
internal val Borde = Color(0xFFEDE7E6)
internal val TextoGris = Color(0xFF6B6B6B)

// SUPOSICIÓN: número de WhatsApp de CEDIVET. Cámbialo por el real (código de país sin "+").
internal const val WHATSAPP_CLINICA = "51950439093"

private enum class TabCarnet(val titulo: String, val icono: ImageVector) {
    CARNET("Carnet", Icons.Filled.Badge),
    EVOLUCION("Evolución", Icons.AutoMirrored.Filled.ShowChart),
    CUIDADOS("Cuidados", Icons.Filled.ContentCut)
}

/**
 * Pantalla completa del carnet del dueño (diseño del prototipo).
 * Recibe la lista de mascotas que ya carga tu CarnetViewModel.
 */
@Composable
fun CarnetContenido(
    mascotas: List<Mascota>,
    nombreDueno: String,
    onSalir: () -> Unit,
    controles: List<ControlPeso> = emptyList(),          // de /registros (tipo control)
    cuidados: List<Cuidado> = emptyList(),               // de /registros (tipo cuidado)
    sanitarios: List<RegistroSanitario> = emptyList()    // de /registros (vacuna / desparasitacion)
) {
    var tab by remember { mutableStateOf(TabCarnet.CARNET) }
    var indice by remember { mutableStateOf(0) }
    var mostrarQr by remember { mutableStateOf(false) }
    var recordatorioAbierto by remember { mutableStateOf<RegistroSanitario?>(null) }
    val mascota = mascotas.getOrNull(indice)

    Scaffold(
        containerColor = Fondo,
        // La barra de arriba (CediCard · Dueño · Salir) ya la pone tu app, por eso no va aquí.
        // WindowInsets(0) evita el espacio vacío doble arriba.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                TabCarnet.values().forEach { t ->
                    NavigationBarItem(
                        selected = tab == t,
                        onClick = { tab = t },
                        icon = { Icon(t.icono, contentDescription = null) },
                        label = { Text(t.titulo) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Rojo,
                            selectedTextColor = Rojo,
                            indicatorColor = RojoSuave
                        )
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (mascota == null) {
                Text("Aún no tienes mascotas registradas.", color = TextoGris)
                return@Column
            }

            if (mascotas.size > 1) {
                SelectorMascotas(mascotas, indice) { indice = it; recordatorioAbierto = null }
            }

            when (tab) {
                TabCarnet.CARNET -> {
                    val deEsta = sanitarios.filter { it.idMascota == mascota.id }
                    val abierto = recordatorioAbierto
                    if (abierto != null) {
                        // Detalle del recordatorio (HU12)
                        DetalleRecordatorio(mascota, abierto, onVolver = { recordatorioAbierto = null })
                    } else {
                        // Aviso arriba si alguna vacuna/desparasitación vence pronto (HU12)
                        recordatorioProximo(deEsta)?.let { r ->
                            BannerRecordatorio(mascota, r, onVer = { recordatorioAbierto = r })
                        }
                        TarjetaCarnet(mascota, nombreDueno, onQr = { mostrarQr = true })
                        Indicadores(mascota)
                        ProximasFechas(mascota, deEsta)
                    }
                }
                TabCarnet.EVOLUCION -> EvolucionTab(mascota, controles)
                TabCarnet.CUIDADOS -> CuidadosTab(mascota, cuidados)
            }
        }
    }

    if (mostrarQr && mascota != null) {
        DialogoQr(mascota, onCerrar = { mostrarQr = false })
    }
}

// ---------------------------------------------------------------- Barra superior
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BarraDueno(nombreDueno: String, onSalir: () -> Unit) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Pets, null, tint = Rojo, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text("CediCard", color = Rojo, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        actions = {
            Icon(Icons.Outlined.Notifications, null, tint = TextoGris)
            Spacer(Modifier.width(8.dp))
            Text(nombreDueno, fontSize = 12.sp, color = TextoGris)
            Spacer(Modifier.width(4.dp))
            OutlinedButton(
                onClick = onSalir,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                border = BorderStroke(1.dp, Borde),
                modifier = Modifier.height(32.dp).padding(end = 8.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, null, tint = Rojo, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Salir", color = Rojo, fontSize = 12.sp)
            }
        }
    )
}

// ---------------------------------------------------------------- Selector de mascotas
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorMascotas(mascotas: List<Mascota>, seleccion: Int, onSeleccion: (Int) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.horizontalScroll(rememberScrollState())
    ) {
        mascotas.forEachIndexed { i, m ->
            FilterChip(
                selected = i == seleccion,
                onClick = { onSeleccion(i) },
                label = { Text(m.nombre, maxLines = 1, softWrap = false) },
                leadingIcon = { Icon(Icons.Filled.Pets, null, modifier = Modifier.size(16.dp)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Rojo,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = Color.White
                )
            )
        }
    }
}

// ---------------------------------------------------------------- Tarjeta principal
@Composable
internal fun TarjetaCarnet(m: Mascota, nombreDueno: String, onQr: () -> Unit) {
    Tarjeta {
        Row(verticalAlignment = Alignment.Top) {
            // Foto: por ahora un ícono. Cuando tengas URL de foto, usa Coil (AsyncImage).
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(RojoSuave),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Pets, null, tint = Rojo, modifier = Modifier.size(44.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("Carnet #${codigoCarnet(m)}", color = Rojo, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Text(m.nombre, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text("${m.especie} · ${edadTexto(m.fechaNacimiento)}", color = TextoGris, fontSize = 13.sp)
                Text(m.sexo, color = TextoGris, fontSize = 13.sp)
                Text(m.raza, color = TextoGris, fontSize = 13.sp)
            }
            OutlinedButton(
                onClick = onQr,
                contentPadding = PaddingValues(horizontal = 8.dp),
                border = BorderStroke(1.dp, Borde),
                modifier = Modifier.height(32.dp)
            ) {
                Icon(Icons.Filled.QrCode2, null, tint = Rojo, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(2.dp))
                Text("QR", color = Rojo, fontSize = 12.sp)
            }
        }
        HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Borde)
        Row {
            Text("Dueño/a: ", fontSize = 12.sp, color = TextoGris)
            Text(nombreDueno, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text("CEDIVET Hospital", fontSize = 12.sp, color = TextoGris)
        }
    }
}

@Composable
internal fun Indicadores(m: Mascota) {
    Tarjeta {
        Row(Modifier.fillMaxWidth()) {
            Indicador("Peso actual", "${m.pesoKg} kg", Modifier.weight(1f))
            Indicador("Esterilización", if (m.esterilizado) "Sí" else "No", Modifier.weight(1f))
            Indicador("Nacimiento", m.fechaNacimiento, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Indicador(titulo: String, valor: String, modifier: Modifier) {
    Column(modifier) {
        Text(titulo, fontSize = 11.sp, color = TextoGris)
        Text(valor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

// ---------------------------------------------------------------- Próximas fechas + WhatsApp
@Composable
internal fun ProximasFechas(m: Mascota, sanitarios: List<RegistroSanitario>) {
    val context = LocalContext.current
    val hoy = hoyIso()
    Tarjeta {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Event, null, tint = Rojo, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Próximas fechas destacadas", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        Spacer(Modifier.height(12.dp))
        FilaProxima("Próxima vacuna", proximo(sanitarios, "vacuna"), hoy, "Sin vacunas registradas aún")
        HorizontalDivider(Modifier.padding(vertical = 10.dp), color = Borde)
        FilaProxima("Próxima desparasitación", proximo(sanitarios, "desparasitacion"), hoy, "Sin desparasitaciones registradas aún")
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                val texto = Uri.encode("Hola CEDIVET, quiero pedir una cita para ${m.nombre}.")
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$WHATSAPP_CLINICA?text=$texto"))
                context.startActivity(intent)
            },
            colors = ButtonDefaults.buttonColors(containerColor = Rojo),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Filled.Chat, null)
            Spacer(Modifier.width(8.dp))
            Text("Pedir cita por WhatsApp")
        }
    }

    // Lista de vacunas aplicadas (como en el prototipo del dueño)
    val vacunas = sanitarios.filter { it.tipo == "vacuna" }.sortedByDescending { it.fecha }
    if (vacunas.isNotEmpty()) {
        Tarjeta {
            Text("Vacunas aplicadas", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))
            vacunas.forEachIndexed { i, v ->
                if (i > 0) HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Borde)
                Row {
                    Text(v.nombre, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text(v.fecha, color = TextoGris, fontSize = 12.sp)
                }
                val detalle = listOf(
                    if (v.lote.isNotBlank()) "Lote ${v.lote}" else "",
                    v.veterinario
                ).filter { it.isNotBlank() }.joinToString(" · ")
                if (detalle.isNotEmpty()) Text(detalle, color = TextoGris, fontSize = 12.sp)
                EstadoFecha(v.proximaFecha, hoy)
            }
        }
    }
}

/** De cada producto se toma el registro más reciente, y de esos el que vence primero. */
private fun proximo(lista: List<RegistroSanitario>, tipo: String): RegistroSanitario? =
    lista.filter { it.tipo == tipo }
        .groupBy { it.nombre }
        .map { (_, regs) -> regs.maxBy { it.fecha } }
        .minByOrNull { it.proximaFecha }

@Composable
private fun FilaProxima(titulo: String, r: RegistroSanitario?, hoy: String, vacio: String) {
    Column {
        Text(titulo, fontSize = 11.sp, color = TextoGris)
        if (r == null) {
            Text(vacio, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        } else {
            Row {
                Text(r.nombre, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text(r.proximaFecha, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            EstadoFecha(r.proximaFecha, hoy)
        }
    }
}

/** "Al día" (verde) si la próxima fecha no pasó; "Vencida" (rojo) si ya pasó. */
@Composable
private fun EstadoFecha(proximaFecha: String, hoy: String) {
    val vencida = proximaFecha < hoy   // las fechas "yyyy-MM-dd" se comparan bien como texto
    Text(
        if (vencida) "Vencida · era el $proximaFecha" else "Al día · próxima $proximaFecha",
        color = if (vencida) Rojo else Color(0xFF2E7D32),
        fontSize = 12.sp
    )
}

private fun hoyIso(): String {
    val c = Calendar.getInstance()
    return "%04d-%02d-%02d".format(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH))
}

// ---------------------------------------------------------------- QR
@Composable
internal fun DialogoQr(m: Mascota, onCerrar: () -> Unit) {
    val codigo = codigoCarnet(m)
    val qr = remember(codigo) { generarQr(codigo) }
    AlertDialog(
        onDismissRequest = onCerrar,
        containerColor = Color.White,
        title = { Text("Carnet QR de ${m.nombre}", fontWeight = FontWeight.Bold) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("Presenta este código en recepción veterinaria", color = TextoGris, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
                Image(
                    bitmap = qr.asImageBitmap(),
                    contentDescription = "QR del carnet",
                    modifier = Modifier
                        .size(200.dp)
                        .border(1.dp, Borde, RoundedCornerShape(12.dp))
                        .padding(8.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(codigo, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            }
        },
        confirmButton = {
            Button(
                onClick = onCerrar,
                colors = ButtonDefaults.buttonColors(containerColor = Rojo),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Listo") }
        }
    )
}

private fun generarQr(texto: String, tam: Int = 512): Bitmap {
    val matriz = QRCodeWriter().encode(texto, BarcodeFormat.QR_CODE, tam, tam)
    val bmp = Bitmap.createBitmap(tam, tam, Bitmap.Config.RGB_565)
    for (x in 0 until tam) for (y in 0 until tam) {
        bmp.setPixel(x, y, if (matriz[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
    }
    return bmp
}

// ---------------------------------------------------------------- Pestañas pendientes
@Composable
private fun Pendiente(titulo: String, texto: String) {
    Tarjeta {
        Text(titulo, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.height(6.dp))
        Text(texto, color = TextoGris)
    }
}

// ---------------------------------------------------------------- Utilidades
@Composable
internal fun Tarjeta(content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Borde),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), content = content)
    }
}

/** Ej: CD-2026-ROCK (año actual + 4 letras del nombre). */
private fun codigoCarnet(m: Mascota): String {
    val anio = Calendar.getInstance().get(Calendar.YEAR)
    val letras = m.nombre.filter { it.isLetter() }.take(4).uppercase().padEnd(4, 'X')
    return "CD-$anio-$letras"
}

/** fechaNacimiento viene como "2022-05-10". Devuelve "3 años" o "8 meses". */
private fun edadTexto(fecha: String): String {
    val partes = fecha.split("-")
    val anio = partes.getOrNull(0)?.toIntOrNull() ?: return fecha
    val mes = partes.getOrNull(1)?.toIntOrNull() ?: 1
    val hoy = Calendar.getInstance()
    val meses = (hoy.get(Calendar.YEAR) - anio) * 12 + (hoy.get(Calendar.MONTH) + 1 - mes)
    return when {
        meses < 12 -> "$meses ${if (meses == 1) "mes" else "meses"}"
        else -> "${meses / 12} ${if (meses / 12 == 1) "año" else "años"}"
    }
}