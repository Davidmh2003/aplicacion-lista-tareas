package com.example.aplicacionlistadetareas.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.example.aplicacionlistadetareas.MainActivity
import com.example.aplicacionlistadetareas.R

class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        Log.d("NOTIFICACION", "Broadcast recibido en NotificationReceiver")

        context?.let {
            val title = intent?.getStringExtra("title") ?: "Título por defecto"
            val content = intent?.getStringExtra("content") ?: "Contenido por defecto"

            // Mostrar notificación en el sistema
            NotificationHelper.showTestNotification(it, title, content)

            // Enviar broadcast a MainActivity
            val localIntent = Intent("com.example.aplicacionlistadetareas.NOTIFICATION_RECEIVED").apply {
                putExtra("title", title)
                putExtra("content", content)
            }
            LocalBroadcastManager.getInstance(it).sendBroadcast(localIntent)
        }
    }
}