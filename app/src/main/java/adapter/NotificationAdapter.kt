package adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicacionlistadetareas.R
import model.NotificationMessage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class NotificationAdapter(private val messages: MutableList<NotificationMessage>) :
    RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    fun addMessage(message: NotificationMessage) {
        messages.add(0, message) // Añadir al inicio para mostrar las más recientes primero
        notifyItemInserted(0)
    }

    fun clearMessages() {
        messages.clear()
        notifyDataSetChanged()
    }


    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.notification_title)
        val content: TextView = view.findViewById(R.id.notification_content)
        val time: TextView = view.findViewById(R.id.notification_time)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val message = messages[position]
        holder.title.text = message.title
        holder.content.text = message.content
        holder.time.text = SimpleDateFormat("HH:mm", Locale.getDefault())
            .format(Date(message.timestamp))
    }

    override fun getItemCount() = messages.size
}