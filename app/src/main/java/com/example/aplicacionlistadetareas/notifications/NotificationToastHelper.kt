package com.example.aplicacionlistadetareas.notifications

import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.aplicacionlistadetareas.R

object NotificationToastHelper {

    fun showTaskNotification(activity: AppCompatActivity, title: String, message: String) {
        activity.runOnUiThread {
            val inflater = activity.layoutInflater
            val layout = inflater.inflate(R.layout.custom_toast, activity.findViewById(R.id.custom_toast_container))

            val titleView = layout.findViewById<TextView>(R.id.toast_title)
            val messageView = layout.findViewById<TextView>(R.id.toast_message)

            titleView.text = "🔔 $title"
            messageView.text = message

            val toast = Toast(activity.applicationContext)
            toast.setGravity(Gravity.TOP or Gravity.CENTER_HORIZONTAL, 0, 150)
            toast.duration = Toast.LENGTH_LONG
            toast.view = layout
            toast.show()
        }
    }

    fun showUrgentNotification(activity: AppCompatActivity, title: String, message: String) {
        activity.runOnUiThread {
            val inflater = activity.layoutInflater
            val layout = inflater.inflate(R.layout.custom_toast, activity.findViewById(R.id.custom_toast_container))

            val titleView = layout.findViewById<TextView>(R.id.toast_title)
            val messageView = layout.findViewById<TextView>(R.id.toast_message)

            titleView.text = "⚠️ $title"
            messageView.text = message

            val toast = Toast(activity.applicationContext)
            toast.setGravity(Gravity.TOP or Gravity.CENTER_HORIZONTAL, 0, 150)
            toast.duration = Toast.LENGTH_LONG
            toast.view = layout
            toast.show()
        }
    }
}