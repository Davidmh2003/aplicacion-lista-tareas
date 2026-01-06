package adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicacionlistadetareas.R
import model.Usuario

class UsuariosAdapter(
    private var usuarios: MutableList<Usuario>,
    private val onCambiarRolClick: (Usuario) -> Unit,
    private val onEliminarClick: (Usuario) -> Unit
) : RecyclerView.Adapter<UsuariosAdapter.UsuarioViewHolder>() {

    inner class UsuarioViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textViewNombre: TextView = itemView.findViewById(R.id.textViewNombreUsuario)
        val textViewEmail: TextView = itemView.findViewById(R.id.textViewEmailUsuario)
        val textViewRol: TextView = itemView.findViewById(R.id.textViewRolUsuario)
        val btnCambiarRol: ImageButton = itemView.findViewById(R.id.btnCambiarRol)
        val btnEliminar: ImageButton = itemView.findViewById(R.id.btnEliminarUsuario)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UsuarioViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_usuario, parent, false)
        return UsuarioViewHolder(view)
    }

    override fun onBindViewHolder(holder: UsuarioViewHolder, position: Int) {
        val usuario = usuarios[position]

        holder.textViewNombre.text = usuario.nombre
        holder.textViewEmail.text = usuario.email
        holder.textViewRol.text = "Rol: ${usuario.rol}"

        // Cambiar color según rol
        if (usuario.rol == "admin") {
            holder.textViewRol.setTextColor(holder.itemView.context.getColor(android.R.color.holo_red_dark))
        } else {
            holder.textViewRol.setTextColor(holder.itemView.context.getColor(android.R.color.holo_green_dark))
        }

        holder.btnCambiarRol.setOnClickListener {
            onCambiarRolClick(usuario)
        }

        holder.btnEliminar.setOnClickListener {
            onEliminarClick(usuario)
        }
    }

    override fun getItemCount(): Int = usuarios.size

    fun actualizarLista(nuevaLista: MutableList<Usuario>) {
        usuarios = nuevaLista
        notifyDataSetChanged()
    }
}