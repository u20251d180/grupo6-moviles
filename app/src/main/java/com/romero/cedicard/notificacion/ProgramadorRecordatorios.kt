package com.romero.cedicard.notificacion

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.romero.cedicard.domain.model.Mascota
import com.romero.cedicard.domain.model.RegistroSanitario
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Programa una notificación por cada próxima vacuna/desparasitación:
 * DIAS_ANTES días antes de la fecha, a las 9:00 am.
 * Si ese momento ya pasó (la fecha está muy cerca o vencida), avisa enseguida.
 */
object ProgramadorRecordatorios {

    private const val DIAS_ANTES = 3
    private const val HORA_AVISO = 9

    fun programar(context: Context, mascotas: List<Mascota>, sanitarios: List<RegistroSanitario>) {
        val wm = WorkManager.getInstance(context)
        // Guarda qué recordatorios ya se programaron, para no repetirlos cada vez que abres el carnet
        val prefs = context.getSharedPreferences("recordatorios", Context.MODE_PRIVATE)
        // Cada entrada se guarda como "idMascota|clave"
        val programados = prefs.getStringSet("programados", emptySet()).orEmpty().toMutableSet()
        val porId = mascotas.associateBy { it.id }

        // Si ahora entra otro dueño en este celular, se cancelan los avisos de mascotas que ya no son suyas
        programados.filter { it.substringBefore("|") !in porId }.forEach { entrada ->
            wm.cancelUniqueWork(entrada.substringAfter("|"))
            programados.remove(entrada)
        }

        // Solo el registro más reciente de cada vacuna/producto por mascota
        val vigentes = sanitarios
            .groupBy { Triple(it.idMascota, it.tipo, it.nombre) }
            .map { (_, regs) -> regs.maxBy { it.fecha } }

        vigentes.forEach { r ->
            val mascota = porId[r.idMascota] ?: return@forEach
            val momento = momentoAviso(r.proximaFecha) ?: return@forEach
            val retraso = (momento - System.currentTimeMillis()).coerceAtLeast(0L)

            // No avisar de cosas vencidas hace mucho (más de 30 días)
            val diasVencido = (System.currentTimeMillis() - momento) / 86_400_000L - DIAS_ANTES
            if (diasVencido > 30) return@forEach

            val que = if (r.tipo == "vacuna") "vacuna ${r.nombre.lowercase()}" else "desparasitación"
            val titulo = "${mascota.nombre}: $que el ${r.proximaFecha}"
            val texto = "Programada para el ${r.proximaFecha}. Toca para ver detalles y pedir cita por WhatsApp."

            val trabajo = OneTimeWorkRequestBuilder<RecordatorioWorker>()
                .setInitialDelay(retraso, TimeUnit.MILLISECONDS)
                .setInputData(
                    workDataOf(
                        RecordatorioWorker.KEY_TITULO to titulo,
                        RecordatorioWorker.KEY_TEXTO to texto,
                        RecordatorioWorker.KEY_ID to (r.id.hashCode() and 0x7fffffff)
                    )
                )
                .build()

            val clave = "recordatorio_${r.id}_${r.proximaFecha}"
            val entrada = "${r.idMascota}|$clave"
            if (entrada in programados) return@forEach
            wm.enqueueUniqueWork(clave, ExistingWorkPolicy.KEEP, trabajo)
            programados += entrada
        }
        prefs.edit().putStringSet("programados", programados).apply()
    }

    /** "2026-11-18" -> milisegundos del 15/11/2026 a las 9:00 (3 días antes). */
    private fun momentoAviso(fechaIso: String): Long? {
        val p = fechaIso.split("-").mapNotNull { it.toIntOrNull() }
        if (p.size < 3) return null
        return Calendar.getInstance().apply {
            set(p[0], p[1] - 1, p[2], HORA_AVISO, 0, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_MONTH, -DIAS_ANTES)
        }.timeInMillis
    }
}