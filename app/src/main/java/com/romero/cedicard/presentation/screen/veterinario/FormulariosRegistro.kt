package com.romero.cedicard.presentation.screen.veterinario

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.romero.cedicard.domain.model.Mascota
import com.romero.cedicard.domain.model.NuevoRegistro
import com.romero.cedicard.presentation.screen.carnet.Rojo
import com.romero.cedicard.presentation.screen.carnet.Tarjeta
import com.romero.cedicard.presentation.screen.carnet.TextoGris
import java.util.Calendar

// Listas rápidas por especie (puedes cambiarlas o agregar más)
private val VACUNAS_GATO = listOf(
    "Antirrábica Felina", "Triple Felina (FVRCP)", "Leucemia Felina (FeLV)",
    "Panleucopenia Felina", "Peritonitis Infecciosa Felina (PIF)"
)
private val VACUNAS_PERRO = listOf(
    "Antirrábica Canina", "Séxtuple Canina (DHPPi-L)", "Tos de las perreras (Bordetella)",
    "Parvovirus Canino", "Leptospirosis"
)
private val ANTIPARASITARIOS_GATO = listOf("Milbemax Gatos", "Drontal Gato", "Broadline Pipeta", "Revolution Plus")
private val ANTIPARASITARIOS_PERRO = listOf("NexGard Spectra", "Bravecto", "Drontal Plus", "Simparica Trio")

private fun esGato(m: Mascota) = m.especie.contains("gat", ignoreCase = true)

/** Formulario según el tipo elegido en el menú "Nuevo registro". */
@Composable
fun FormularioRegistro(
    mascota: Mascota,
    tipo: TipoRegistro,
    guardando: Boolean,
    onGuardar: (NuevoRegistro) -> Unit,
    onVolver: () -> Unit
) {
    val focus = LocalFocusManager.current
    Column(
        Modifier
            .fillMaxSize()
            .imePadding()                                   // deja espacio para el teclado
            .pointerInput(Unit) { detectTapGestures { focus.clearFocus() } } // tocar afuera cierra el teclado
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onVolver, contentPadding = PaddingValues(0.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Rojo, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Volver al historial", color = Rojo)
        }
        CabeceraMascota(mascota)
        Column {
            Text(tipo.titulo, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(tipo.subtitulo, color = TextoGris, fontSize = 12.sp)
        }
        when (tipo) {
            TipoRegistro.VACUNA -> FormVacuna(mascota, guardando, onGuardar)
            TipoRegistro.DESPARASITACION -> FormDesparasitacion(mascota, guardando, onGuardar)
            TipoRegistro.CONTROL -> FormControl(mascota, guardando, onGuardar)
            TipoRegistro.CUIDADO -> FormCuidado(mascota, guardando, onGuardar)
        }
    }
}

// =============================================================== VACUNA (HU04)
@Composable
private fun FormVacuna(m: Mascota, guardando: Boolean, onGuardar: (NuevoRegistro) -> Unit) {
    val opciones = if (esGato(m)) VACUNAS_GATO else VACUNAS_PERRO
    var elegida by remember { mutableStateOf<String?>(null) }
    var otra by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf(fechaHoyVet()) }
    var proxima by remember { mutableStateOf(sumarMeses(fechaHoyVet(), 12)) }
    var lote by remember { mutableStateOf("") }
    var obs by remember { mutableStateOf("") }
    var intento by remember { mutableStateOf(false) }

    val nombre = if (elegida == OTRA) otra.trim() else elegida.orEmpty()

    Tarjeta {
        Etiqueta("Vacuna *")
        (opciones + OTRA).forEach { v ->
            OutlinedButton(
                onClick = { elegida = v },
                shape = RoundedCornerShape(10.dp),
                colors = if (elegida == v) ButtonDefaults.outlinedButtonColors(containerColor = Rojo, contentColor = Color.White)
                else ButtonDefaults.outlinedButtonColors(contentColor = Color.Black),
                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
            ) { Text(v) }
        }
        if (elegida == OTRA) {
            Campo("Nombre de la vacuna *", otra, { otra = it }, error = intento && otra.isBlank())
        }
        if (intento && nombre.isBlank()) TextoError("Elige una vacuna")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CampoFecha("Fecha de aplicación *", fecha, { fecha = it }, intento, Modifier.weight(1f))
            CampoFecha("Próxima dosis *", proxima, { proxima = it }, intento, Modifier.weight(1f))
        }
        Campo("Lote (opcional)", lote, { lote = it }, placeholder = "Ej. TF-9402B")
        Campo("Observaciones clínicas (opcional)", obs, { obs = it }, placeholder = "Sitio de aplicación, tolerancia…")
        BotonGuardar(guardando) {
            intento = true
            if (nombre.isNotBlank() && fechaValida(fecha) && fechaValida(proxima)) {
                onGuardar(
                    NuevoRegistro(
                        idMascota = m.id, tipo = "vacuna", fecha = fecha, nombre = nombre,
                        proximaFecha = proxima, lote = lote, observaciones = obs
                    )
                )
            }
        }
    }
}

// =============================================================== DESPARASITACIÓN (HU05)
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FormDesparasitacion(m: Mascota, guardando: Boolean, onGuardar: (NuevoRegistro) -> Unit) {
    val sugerencias = if (esGato(m)) ANTIPARASITARIOS_GATO else ANTIPARASITARIOS_PERRO
    var producto by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf(fechaHoyVet()) }
    var proxima by remember { mutableStateOf(sumarMeses(fechaHoyVet(), 3)) }
    var intento by remember { mutableStateOf(false) }

    Tarjeta {
        Campo("Producto *", producto, { producto = it }, placeholder = sugerencias.joinToString(", "),
            error = intento && producto.isBlank())
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            sugerencias.forEach { s ->
                SuggestionChip(onClick = { producto = s }, label = { Text(s, fontSize = 12.sp) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CampoFecha("Fecha *", fecha, { fecha = it }, intento, Modifier.weight(1f))
            CampoFecha("Próxima fecha *", proxima, { proxima = it }, intento, Modifier.weight(1f))
        }
        BotonGuardar(guardando) {
            intento = true
            if (producto.isNotBlank() && fechaValida(fecha) && fechaValida(proxima)) {
                onGuardar(
                    NuevoRegistro(
                        idMascota = m.id, tipo = "desparasitacion", fecha = fecha,
                        nombre = producto.trim(), proximaFecha = proxima
                    )
                )
            }
        }
    }
}

// =============================================================== PESO Y TALLA (HU06)
@Composable
private fun FormControl(m: Mascota, guardando: Boolean, onGuardar: (NuevoRegistro) -> Unit) {
    var peso by remember { mutableStateOf("") }
    var talla by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf(fechaHoyVet()) }
    var notas by remember { mutableStateOf("") }
    var intento by remember { mutableStateOf(false) }

    val pesoNum = peso.replace(',', '.').toDoubleOrNull()
    val tallaNum = talla.replace(',', '.').toDoubleOrNull()

    Tarjeta {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Campo("Peso (kg) *", peso, { peso = it }, numero = true, placeholder = "Ej. 4.2",
                error = intento && (pesoNum == null || pesoNum <= 0), modifier = Modifier.weight(1f))
            Campo("Talla (cm) *", talla, { talla = it }, numero = true, placeholder = "Ej. 24",
                error = intento && (tallaNum == null || tallaNum <= 0), modifier = Modifier.weight(1f))
        }
        CampoFecha("Fecha *", fecha, { fecha = it }, intento)
        Campo("Condición corporal / notas (opcional)", notas, { notas = it }, placeholder = "Ej. Condición corporal ideal 5/9")
        BotonGuardar(guardando) {
            intento = true
            if (pesoNum != null && pesoNum > 0 && tallaNum != null && tallaNum > 0 && fechaValida(fecha)) {
                onGuardar(
                    NuevoRegistro(
                        idMascota = m.id, tipo = "control", fecha = fecha,
                        pesoKg = pesoNum, tallaCm = tallaNum, observaciones = notas
                    )
                )
            }
        }
    }
}

// =============================================================== CUIDADOS (HU07)
@Composable
private fun FormCuidado(m: Mascota, guardando: Boolean, onGuardar: (NuevoRegistro) -> Unit) {
    var corte by remember { mutableStateOf(false) }
    var bano by remember { mutableStateOf(false) }
    var fecha by remember { mutableStateOf(fechaHoyVet()) }
    var intento by remember { mutableStateOf(false) }

    Tarjeta {
        Etiqueta("Tipo de cuidado *")
        Text("Puedes seleccionar uno o ambos a la vez", color = TextoGris, fontSize = 12.sp)
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BotonToggle("Corte", corte, Modifier.weight(1f)) { corte = !corte }
            BotonToggle("Baño", bano, Modifier.weight(1f)) { bano = !bano }
        }
        if (intento && !corte && !bano) TextoError("Elige corte, baño o ambos")
        Spacer(Modifier.height(6.dp))
        CampoFecha("Fecha *", fecha, { fecha = it }, intento)
        BotonGuardar(guardando) {
            intento = true
            if ((corte || bano) && fechaValida(fecha)) {
                onGuardar(NuevoRegistro(idMascota = m.id, tipo = "cuidado", fecha = fecha, corte = corte, bano = bano))
            }
        }
    }
}

// =============================================================== Piezas comunes
private const val OTRA = "Otra vacuna"

@Composable
private fun Etiqueta(texto: String) {
    Text(texto, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.padding(bottom = 4.dp))
}

@Composable
private fun TextoError(texto: String) {
    Text("⚠ $texto", color = Rojo, fontSize = 12.sp)
}

@Composable
private fun Campo(
    etiqueta: String,
    valor: String,
    onChange: (String) -> Unit,
    placeholder: String = "",
    numero: Boolean = false,
    error: Boolean = false,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    val focus = LocalFocusManager.current
    Column(modifier.padding(vertical = 4.dp)) {
        Etiqueta(etiqueta)
        OutlinedTextField(
            value = valor,
            onValueChange = onChange,
            placeholder = { Text(placeholder, maxLines = 1) },
            isError = error,
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = if (numero) KeyboardType.Decimal else KeyboardType.Text,
                imeAction = ImeAction.Done                  // botón ✓ del teclado
            ),
            keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }), // ✓ cierra el teclado
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun CampoFecha(
    etiqueta: String,
    valor: String,
    onChange: (String) -> Unit,
    intento: Boolean,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    Campo(etiqueta, valor, onChange, placeholder = "AAAA-MM-DD",
        error = intento && !fechaValida(valor), modifier = modifier)
}

@Composable
private fun BotonToggle(texto: String, activo: Boolean, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        colors = if (activo) ButtonDefaults.outlinedButtonColors(containerColor = Rojo, contentColor = Color.White)
        else ButtonDefaults.outlinedButtonColors(contentColor = Color.Black),
        modifier = modifier.height(48.dp)
    ) {
        if (activo) {
            Icon(Icons.Filled.Check, null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(texto)
    }
}

@Composable
private fun BotonGuardar(guardando: Boolean, onClick: () -> Unit) {
    val focus = LocalFocusManager.current
    Spacer(Modifier.height(8.dp))
    Button(
        onClick = { focus.clearFocus(); onClick() },
        enabled = !guardando,
        colors = ButtonDefaults.buttonColors(containerColor = Rojo),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().height(50.dp)
    ) {
        if (guardando) CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
        else Text("Guardar", fontWeight = FontWeight.SemiBold)
    }
}

// =============================================================== Fechas
internal fun fechaHoyVet(): String {
    val c = Calendar.getInstance()
    return "%04d-%02d-%02d".format(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH))
}

private fun sumarMeses(fechaIso: String, meses: Int): String {
    val p = fechaIso.split("-").map { it.toInt() }
    val c = Calendar.getInstance().apply { set(p[0], p[1] - 1, p[2]); add(Calendar.MONTH, meses) }
    return "%04d-%02d-%02d".format(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH))
}

private fun fechaValida(f: String): Boolean {
    if (!Regex("""\d{4}-\d{2}-\d{2}""").matches(f)) return false
    val mes = f.substring(5, 7).toInt()
    val dia = f.substring(8, 10).toInt()
    return mes in 1..12 && dia in 1..31
}