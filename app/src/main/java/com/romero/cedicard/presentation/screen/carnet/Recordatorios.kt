package com.romero.cedicard.presentation.screen.carnet

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.romero.cedicard.domain.model.Mascota
import com.romero.cedicard.domain.model.RegistroSanitario
import java.util.Calendar

/** Días de anticipación con que se avisa (HU12). */
const val DIAS_AVISO = 7

private val Ambar = Color(0xFFB26A00)
private val AmbarSuave = Color(0xFFFFF4E0)

// ------------------------------------------------------------------ Lógica
/** Días que faltan para "2026-11-18" (negativo si ya pasó). */
fun diasHasta(fechaIso: String): Int? {
    val p = fechaIso.split("-").mapNotNull { it.toIntOrNull() }
    if (p.size < 3) return null
    val hoy = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }
    val fecha = (hoy.clone() as Calendar).apply { set(p[0], p[1] - 1, p[2]) }
    return ((fecha.timeInMillis - hoy.timeInMillis) / 86_400_000L).toInt()
}

/**
 * De cada vacuna/desparasitación toma su registro más reciente y devuelve
 * el más urgente que venza dentro de DIAS_AVISO días (o que ya esté vencido).
 */
fun recordatorioProximo(sanitarios: List<RegistroSanitario>): RegistroSanitario? =
    sanitarios
        .groupBy { it.tipo to it.nombre }
        .map { (_, regs) -> regs.maxBy { it.fecha } }
        .filter { (diasHasta(it.proximaFecha) ?: Int.MAX_VALUE) <= DIAS_AVISO }
        .minByOrNull { it.proximaFecha }

fun textoCuando(dias: Int?): String = when {
    dias == null -> ""
    dias < 0 -> "venció hace ${-dias} ${if (dias == -1) "día" else "días"}"
    dias == 0 -> "vence hoy"
    dias == 1 -> "mañana"
    else -> "en $dias días"
}

fun tituloRecordatorio(m: Mascota, r: RegistroSanitario): String {
    val que = if (r.tipo == "vacuna") "vacuna ${r.nombre.lowercase()}" else "desparasitación (${r.nombre})"
    return "${m.nombre}: $que ${textoCuando(diasHasta(r.proximaFecha))}"
}

// ------------------------------------------------------------------ Aviso en el carnet
@Composable
fun BannerRecordatorio(m: Mascota, r: RegistroSanitario, onVer: () -> Unit) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.5.dp, Rojo),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onVer)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(AmbarSuave),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Outlined.NotificationsActive, null, tint = Ambar, modifier = Modifier.size(20.dp)) }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("Recordatorio próximo", color = Rojo, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    tituloRecordatorio(m, r),
                    fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            Text("Ver aviso", color = Rojo, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// ------------------------------------------------------------------ Detalle del recordatorio
@Composable
fun DetalleRecordatorio(m: Mascota, r: RegistroSanitario, onVolver: () -> Unit) {
    val context = LocalContext.current
    val dias = diasHasta(r.proximaFecha)
    val vencido = (dias ?: 0) < 0

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onVolver, contentPadding = PaddingValues(0.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Rojo, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Volver al carnet", color = Rojo)
        }

        Tarjeta {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(AmbarSuave),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Outlined.NotificationsActive, null, tint = Ambar) }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Recordatorio preventivo", color = Rojo, fontSize = 12.sp)
                    Text(tituloRecordatorio(m, r), fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
            }
            Spacer(Modifier.height(12.dp))

            // Mascota
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Fondo),
                border = BorderStroke(1.dp, Borde),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(RojoSuave),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Filled.Pets, null, tint = Rojo) }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(m.nombre, fontWeight = FontWeight.Bold)
                        Text("${m.especie} · ${m.raza} · ${m.sexo}", color = TextoGris, fontSize = 12.sp)
                        Text(
                            (if (vencido) "Vencida · " else "Próxima · ") + textoCuando(dias),
                            color = if (vencido) Rojo else Ambar, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            FilaDato(Icons.Filled.Vaccines, if (r.tipo == "vacuna") "Vacuna" else "Antiparasitario", r.nombre)
            HorizontalDivider(color = Borde)
            FilaDato(Icons.Filled.Event, "Fecha recomendada", r.proximaFecha, colorValor = Rojo)
            HorizontalDivider(color = Borde)
            FilaDato(Icons.Filled.LocalHospital, "Hospital", "CEDIVET Hospital (24 horas)")

            Spacer(Modifier.height(10.dp))
            Surface(color = Fondo, shape = RoundedCornerShape(10.dp)) {
                Text(
                    if (r.tipo == "vacuna")
                        "Mantener la ${r.nombre} al día protege a ${m.nombre} y a tu familia. Pide tu cita con anticipación."
                    else
                        "La desparasitación periódica evita parásitos internos y externos. Pide tu cita con anticipación.",
                    color = TextoGris, fontSize = 13.sp, modifier = Modifier.padding(12.dp)
                )
            }

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    val texto = Uri.encode(
                        "Hola CEDIVET, quiero pedir una cita para ${m.nombre}: ${r.nombre} (fecha recomendada ${r.proximaFecha})."
                    )
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$WHATSAPP_CLINICA?text=$texto")))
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
    }
}

@Composable
private fun FilaDato(icono: ImageVector, titulo: String, valor: String, colorValor: Color = Color.Black) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, null, tint = Rojo, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(titulo, color = TextoGris, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(valor, color = colorValor, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}