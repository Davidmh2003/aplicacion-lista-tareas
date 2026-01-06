package adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicacionlistadetareas.R
import database.TareaDAO

class ListasAdminAdapter(
    private var listas: MutableList<TareaDAO.ListaConUsuario>
) : RecyclerView.Adapter<ListasAdminAdapter.ListaViewHolder>() {

    inner class ListaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textViewNombreLista: TextView = itemView.findViewById(R.id.textViewNombreLista)
        val textViewDescripcion: TextView = itemView.findViewById(R.id.textViewDescripcionLista)
        val textViewUsuario: TextView = itemView.findViewById(R.id.textViewUsuarioLista)
        val textViewEstadisticas: TextView = itemView.findViewById(R.id.textViewEstadisticasLista)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_lista_admin, parent, false)
        return ListaViewHolder(view)
    }

    override fun onBindViewHolder(holder: ListaViewHolder, position: Int) {
        val listaConUsuario = listas[position]

        holder.textViewNombreLista.text = listaConUsuario.lista.nombre
        holder.textViewDescripcion.text = listaConUsuario.lista.descripcion ?: "Sin descripción"
        holder.textViewUsuario.text = "${listaConUsuario.usuarioNombre} (${listaConUsuario.usuarioEmail})"

        val porcentaje = if (listaConUsuario.totalTareas > 0) {
            (listaConUsuario.tareasCompletadas * 100) / listaConUsuario.totalTareas
        } else {
            0
        }

        holder.textViewEstadisticas.text =
            "Tareas: ${listaConUsuario.tareasCompletadas}/${listaConUsuario.totalTareas} ($porcentaje%)"
    }

    override fun getItemCount(): Int = listas.size

    fun actualizarLista(nuevaLista: MutableList<TareaDAO.ListaConUsuario>) {
        listas = nuevaLista
        notifyDataSetChanged()
    }
}