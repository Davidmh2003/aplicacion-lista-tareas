package com.example.aplicacionlistadetareas.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.aplicacionlistadetareas.R

object NotificationHelper {
    const val CHANNEL_ID = "recordatorio"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Recordatorios de Tareas",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones para recordatorios de tareas"
                enableLights(true)
                lightColor = android.graphics.Color.RED
                enableVibration(true)
                vibrationPattern = longArrayOf(100, 200, 300)
            }

            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    fun showTestNotification(context: Context, title: String = "Prueba", content: String = "Esto es una notificación de prueba") {
        Log.d("NOTIFICACION", "showTestNotification() llamado")

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager.getNotificationChannel(CHANNEL_ID) == null) {
            Log.w("NOTIFICACION", "Canal no existía. Creándolo ahora.")
            createNotificationChannel(context)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("🔔 $title")
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_HIGH) // Cambiado de MAX a HIGH
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setTimeoutAfter(5000) // ⏱️ Desaparece después de 5 segundos (5000 ms)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content))
            .build()

        manager.notify(12345, notification)
        Log.d("NOTIFICACION", "Notificación enviada al sistema")
    }
}