package adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicacionlistadetareas.R
import model.Tarea
import android.os.Handler
import android.os.Looper

import android.util.Log
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TareaAdapter(
    private var listaTareas: MutableList<Tarea>,
    private val onEliminarClick: (Tarea) -> Unit,
    private val onCompletarClick: (Tarea) -> Unit,
    private val onEditarClick: (Tarea) -> Unit
) : RecyclerView.Adapter<TareaAdapter.TareaViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TareaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tarea, parent, false)
        return TareaViewHolder(view)
    }

    override fun onBindViewHolder(holder: TareaViewHolder, position: Int) {
        val tarea = listaTareas[position]
        holder.bind(tarea, onEliminarClick)

        holder.itemView.setOnClickListener {
            onEditarClick(tarea)
        }

        // Configurar checkbox sin que se dispare listener al asignar valor
        holder.checkBox.setOnCheckedChangeListener(null)
        holder.checkBox.isChecked = tarea.completada
        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            if (tarea.completada != isChecked) {
                tarea.completada = isChecked
                onCompletarClick(tarea)
                listaTareas[position] = tarea.copy(completada = isChecked)
            }
        }

        // Mostrar la fecha de vencimiento si existe, sino mostrar texto por defecto
        val fecha = tarea.fechaVencimiento
        val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

        if (fecha != null) {
            holder.fechaVencimientoTextView.text = formato.format(Date(fecha))
        } else {
            holder.fechaVencimientoTextView.text = "Sin fecha"
        }
    }



    override fun getItemCount(): Int = listaTareas.size

    fun actualizarLista(nuevaLista: List<Tarea>) {
        listaTareas = nuevaLista.toMutableList() // 🔹 Convertir a MutableList
        Handler(Looper.getMainLooper()).post {
            notifyDataSetChanged()
        }
    }


    class TareaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // 1. Vincula vistas de item_tarea.xml
        private val tituloTarea: TextView = itemView.findViewById(R.id.textViewTituloTarea)
        private val descripcionTarea: TextView = itemView.findViewById(R.id.textViewDescripcionTarea)
        val checkBox: CheckBox = itemView.findViewById(R.id.checkBoxCompletada) // Cambio de visibilidad
        private val btnEliminar: ImageButton = itemView.findViewById(R.id.imageButtonEliminar)
        val fechaVencimientoTextView: TextView = itemView.findViewById(R.id.textViewFechaVencimiento)


        fun bind(tarea: Tarea, onEliminarClick: (Tarea) -> Unit) {
            tituloTarea.text = tarea.titulo
            descripcionTarea.text = tarea.descripcion

            // Acción para eliminar la tarea
            btnEliminar.setOnClickListener {
                onEliminarClick(tarea)
            }
        }
    }
}

