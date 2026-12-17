package com.example.monitoreo_silos.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

object NotificacionHelper {

    private const val CHANNEL_ID = "alertas_silos_channel"
    private const val CHANNEL_NAME = "Alertas Críticas de Silos"
    private const val CHANNEL_DESC = "Notificaciones cuando un silo cae bajo el umbral crítico (< 15%)"

    fun crearCanalNotificaciones(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESC
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun mostrarAlertaCritica(context: Context, siloId: Int, tipoAlimento: String, porcentaje: Double) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val tienePermiso = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!tienePermiso) {
                android.util.Log.e("NOTIFICACION", "Permiso POST_NOTIFICATIONS denegado")
                return
            }
        }

        crearCanalNotificaciones(context)

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_warning)
            .setContentTitle("⚠️ Alerta Crítica: SILO-$siloId")
            .setContentText("$tipoAlimento bajo mínimo (${porcentaje.toInt()}% disponible).")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL) // <-- Fuerza banner flotante (Heads-up)
            .setAutoCancel(true)

        NotificationManagerCompat.from(context).notify(siloId, builder.build())
    }
}