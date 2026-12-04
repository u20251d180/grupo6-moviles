package com.romero.cedicard.notificacion

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.romero.cedicard.MainActivity

/**
 * Muestra la notificación "Luna: vacuna antirrábica en 3 días" (HU12).
 * WorkManager la ejecuta en la fecha programada, aunque la app esté cerrada.
 */
class RecordatorioWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val titulo = inputData.getString(KEY_TITULO) ?: return Result.success()
        val texto = inputData.getString(KEY_TEXTO) ?: ""
        val idNotificacion = inputData.getInt(KEY_ID, 1)

        crearCanal(applicationContext)

        // Android 13+: sin permiso no se puede notificar
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return Result.success()

        // Al tocar la notificación se abre la app
        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext, idNotificacion, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificacion = NotificationCompat.Builder(applicationContext, CANAL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)   // ícono de campana del sistema
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setSubText("CEDIVET Hospital")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(idNotificacion, notificacion)
        return Result.success()
    }

    companion object {
        const val CANAL_ID = "recordatorios_cedicard"
        const val KEY_TITULO = "titulo"
        const val KEY_TEXTO = "texto"
        const val KEY_ID = "id"

        fun crearCanal(context: Context) {
            if (Build.VERSION.SDK_INT >= 26) {
                val canal = NotificationChannel(
                    CANAL_ID, "Recordatorios de vacunas", NotificationManager.IMPORTANCE_HIGH
                ).apply { description = "Avisos de próximas vacunas y desparasitaciones" }
                context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
            }
        }
    }
}