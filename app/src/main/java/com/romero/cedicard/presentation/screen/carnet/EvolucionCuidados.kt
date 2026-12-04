package com.romero.cedicard.presentation.screen.carnet

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bathtub
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.romero.cedicard.domain.model.ControlPeso
import com.romero.cedicard.domain.model.Cuidado
import com.romero.cedicard.domain.model.Mascota

// =====================================================================
//  PESTAÑA EVOLUCIÓN (HU11): curva de peso / talla + lista de controles
// =====================================================================
@Composable
fun EvolucionTab(mascota: Mascota, controles: List<ControlPeso>) {
    var verTalla by remember { mutableStateOf(false) }
    val lista = controles.filter { it.idMascota == mascota.id }.sortedBy { it.fecha }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column {
            Text("Evolución de ${mascota.nombre}", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("${mascota.especie} · Seguimiento de peso y talla", color = TextoGris, fontSize = 13.sp)
        }

        // Selector Peso / Talla
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
        ) {
            BotonSegmento("Peso (kg)", !verTalla, Modifier.weight(1f)) { verTalla = false }
            BotonSegmento("Talla (cm)", verTalla, Modifier.weight(1f)) { verTalla = true }
        }

        // Curva
        Tarjeta {
            val actual = if (verTalla) lista.lastOrNull()?.tallaCm?.let { "$it cm" }
            else (lista.lastOrNull()?.pesoKg ?: mascota.pesoKg).let { "$it kg" }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.MonitorWeight, null, tint = Rojo, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    if (verTalla) "Curva de talla" else "Curva de peso",
                    fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)
                )
                Text("Actual: ${actual ?: "-"}", color = Rojo, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
            Spacer(Modifier.height(12.dp))
            if (lista.size < 2) {
                Text(
                    "La curva aparece cuando el veterinario registre al menos 2 controles.",
                    color = TextoGris, fontSize = 13.sp
                )
            } else {
                GraficoLinea(
                    valores = lista.map { if (verTalla) it.tallaCm else it.pesoKg },
                    etiquetas = lista.map { fechaCorta(it.fecha) }
                )
            }
        }

        // Lista de controles
        Tarjeta {
            Row {
                Text("Lista de controles", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("${lista.size} registros", color = TextoGris, fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            if (lista.isEmpty()) {
                Text("Aún no hay controles registrados.", color = TextoGris, fontSize = 13.sp)
            }
            lista.reversed().forEachIndexed { i, c ->
                if (i > 0) HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Borde)
                Row {
                    Text("${c.pesoKg} kg · ${c.tallaCm} cm", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text(c.fecha, color = Rojo, fontSize = 12.sp)
                }
                val detalle = listOf(c.veterinario, c.observacion).filter { it.isNotBlank() }.joinToString(" · ")
                if (detalle.isNotEmpty()) Text(detalle, color = TextoGris, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun BotonSegmento(texto: String, activo: Boolean, modifier: Modifier, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = modifier.padding(4.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.textButtonColors(
            containerColor = if (activo) Rojo else Color.Transparent,
            contentColor = if (activo) Color.White else Color.Black
        )
    ) { Text(texto) }
}

/** Gráfico de línea simple dibujado a mano (no necesita librerías). */
@Composable
private fun GraficoLinea(valores: List<Double>, etiquetas: List<String>) {
    val min = valores.min()
    val max = valores.max()
    val rango = if (max - min == 0.0) 1.0 else max - min

    Canvas(
        Modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        val margenX = 40f
        val margenArriba = 40f
        val margenAbajo = 50f
        val ancho = size.width - margenX * 2
        val alto = size.height - margenArriba - margenAbajo

        val puntos = valores.mapIndexed { i, v ->
            Offset(
                x = margenX + ancho * i / (valores.size - 1),
                y = margenArriba + alto * (1 - ((v - min) / rango).toFloat())
            )
        }

        // Líneas
        for (i in 0 until puntos.size - 1) {
            drawLine(Rojo, puntos[i], puntos[i + 1], strokeWidth = 5f)
        }

        val paint = android.graphics.Paint().apply {
            textSize = 30f
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
        }
        puntos.forEachIndexed { i, p ->
            drawCircle(Color.White, radius = 12f, center = p)
            drawCircle(Rojo, radius = 12f, center = p, style = Stroke(width = 5f))
            paint.color = android.graphics.Color.BLACK
            paint.isFakeBoldText = true
            drawContext.canvas.nativeCanvas.drawText(valores[i].toString(), p.x, p.y - 24f, paint)
            paint.color = android.graphics.Color.GRAY
            paint.isFakeBoldText = false
            drawContext.canvas.nativeCanvas.drawText(etiquetas[i], p.x, size.height - 10f, paint)
        }
    }
}

/** "2026-06-15" -> "15 jun" */
private fun fechaCorta(fecha: String): String {
    val meses = listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic")
    val p = fecha.split("-")
    val mes = p.getOrNull(1)?.toIntOrNull() ?: return fecha
    val dia = p.getOrNull(2)?.take(2) ?: return fecha
    return "$dia ${meses[mes - 1]}"
}

// =====================================================================
//  PESTAÑA CUIDADOS (HU13): historial de cortes y baños
// =====================================================================
@Composable
fun CuidadosTab(mascota: Mascota, cuidados: List<Cuidado>) {
    val lista = cuidados.filter { it.idMascota == mascota.id }.sortedByDescending { it.fecha }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column {
            Text("Cuidados", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(
                "Higiene y estética de la mascota · ${mascota.nombre} (${mascota.especie})",
                color = TextoGris, fontSize = 13.sp
            )
        }
        Tarjeta {
            Row {
                Text("Historial de cuidados", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("${lista.size} ${if (lista.size == 1) "registro" else "registros"}", color = TextoGris, fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            if (lista.isEmpty()) {
                Text("Aún no hay cortes ni baños registrados.", color = TextoGris, fontSize = 13.sp)
            }
            lista.forEachIndexed { i, c ->
                if (i > 0) HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Borde)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(RojoSuave),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (c.corte) Icons.Filled.ContentCut else Icons.Filled.Bathtub,
                            null, tint = Rojo, modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    val tipo = when {
                        c.corte && c.bano -> "Corte y baño"
                        c.corte -> "Corte"
                        else -> "Baño"
                    }
                    Text(tipo, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text(c.fecha, color = Rojo, fontSize = 12.sp)
                }
            }
        }
    }
}
