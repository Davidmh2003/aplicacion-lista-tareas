package com.example.aplicacionlistadetareas

import adapter.UsuariosAdapter
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicacionlistadetareas.databinding.FragmentGestionUsuariosBinding
import database.TareaDAO
import model.Usuario

class GestionUsuariosFragment : Fragment() {

    private var _binding: FragmentGestionUsuariosBinding? = null
    private val binding get() = _binding!!
    private lateinit var tareaDAO: TareaDAO
    private lateinit var adapter: UsuariosAdapter
    private var listaUsuarios: MutableList<Usuario> = mutableListOf()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGestionUsuariosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Verificar permisos
        if (!PermisosHelper.esAdministrador(requireContext())) {
            Toast.makeText(requireContext(), "No tienes permisos", Toast.LENGTH_SHORT).show()
            requireActivity().onBackPressed()
            return
        }

        tareaDAO = TareaDAO(requireContext())

        // Configurar RecyclerView
        binding.recyclerViewUsuarios.layoutManager = LinearLayoutManager(requireContext())
        adapter = UsuariosAdapter(listaUsuarios,
            onCambiarRolClick = { usuario ->
                cambiarRolUsuario(usuario)
            },
            onEliminarClick = { usuario ->
                eliminarUsuario(usuario)
            }
        )
        binding.recyclerViewUsuarios.adapter = adapter

        // Cargar usuarios
        cargarUsuarios()

        // Configurar botón de búsqueda
        binding.btnBuscarUsuario.setOnClickListener {
            buscarUsuario(binding.etBuscarUsuario.text.toString())
        }
    }

    private fun cargarUsuarios() {
        listaUsuarios.clear()
        listaUsuarios.addAll(tareaDAO.obtenerTodosUsuarios())
        adapter.notifyDataSetChanged()

        if (listaUsuarios.isEmpty()) {
            binding.textViewVacio.visibility = View.VISIBLE
        } else {
            binding.textViewVacio.visibility = View.GONE
        }
    }

    private fun buscarUsuario(busqueda: String) {
        if (busqueda.isEmpty()) {
            cargarUsuarios()
            return
        }

        val usuariosFiltrados = listaUsuarios.filter {
            it.nombre.contains(busqueda, ignoreCase = true) ||
                    it.email.contains(busqueda, ignoreCase = true)
        }

        adapter.actualizarLista(usuariosFiltrados.toMutableList())
    }

    private fun cambiarRolUsuario(usuario: Usuario) {
        val nuevoRol = if (usuario.rol == "admin") "normal" else "admin"

        AlertDialog.Builder(requireContext())
            .setTitle("Cambiar rol")
            .setMessage("¿Cambiar rol de '${usuario.nombre}' a '$nuevoRol'?")
            .setPositiveButton("Sí") { _, _ ->
                if (tareaDAO.actualizarRolUsuario(usuario.id, nuevoRol)) {
                    Toast.makeText(requireContext(), "Rol actualizado", Toast.LENGTH_SHORT).show()
                    cargarUsuarios()
                } else {
                    Toast.makeText(requireContext(), "Error al actualizar", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun eliminarUsuario(usuario: Usuario) {
        // No permitir eliminar al propio admin
        val sharedPrefs = requireContext().getSharedPreferences("user_session", android.content.Context.MODE_PRIVATE)
        val userIdActual = sharedPrefs.getInt("user_id", -1)

        if (usuario.id == userIdActual) {
            Toast.makeText(requireContext(), "No puedes eliminarte a ti mismo", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Eliminar usuario")
            .setMessage("¿Eliminar usuario '${usuario.nombre}'? Se eliminarán todas sus listas y tareas.")
            .setPositiveButton("Eliminar") { _, _ ->
                if (tareaDAO.eliminarUsuario(usuario.id)) {
                    Toast.makeText(requireContext(), "Usuario eliminado", Toast.LENGTH_SHORT).show()
                    cargarUsuarios()
                } else {
                    Toast.makeText(requireContext(), "Error al eliminar", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}