package adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import model.ListaTareas
import com.example.aplicacionlistadetareas.R

class ListAdapter(
    private val listas: MutableList<ListaTareas>,
    private val onItemClick: (ListaTareas) -> Unit,
    private val onDeleteClick: (ListaTareas) -> Unit
) : RecyclerView.Adapter<ListAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // 1. Vincula vistas del layout item_lista_tarea.xml
        val nombre: TextView = itemView.findViewById(R.id.textViewNombre)
        val descripcion: TextView = itemView.findViewById(R.id.textViewDescripcion)
        val btnEliminar: ImageButton = itemView.findViewById(R.id.btnEliminarLista)

        fun bind(lista: ListaTareas) {
            nombre.text = lista.nombre
            descripcion.text = lista.descripcion
            // 2. Click en item → navegación
            itemView.setOnClickListener {
                onItemClick(lista)
            }
            // 3. Click en botón → eliminar
            btnEliminar.setOnClickListener {
                onDeleteClick(lista)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_lista_tarea, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(listas[position])
    }

    override fun getItemCount(): Int = listas.size

    // 4. Actualización optimizada
    fun eliminarLista(lista: ListaTareas) {
        val position = listas.indexOf(lista)
        if (position != -1) {
            listas.removeAt(position)
            notifyItemRemoved(position)
            notifyItemRangeChanged(position, listas.size) //Forzar actualizacion
        }
    }
}
