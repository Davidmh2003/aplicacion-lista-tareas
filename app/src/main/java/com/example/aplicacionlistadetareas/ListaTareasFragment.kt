package com.example.aplicacionlistadetareas

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import database.TareaDAO
import model.ListaTareas
import adapter.ListAdapter
import android.widget.Toast
import androidx.navigation.fragment.findNavController

class ListaTareasFragment : Fragment() {

    private lateinit var tareaDAO: TareaDAO
    private lateinit var recyclerView: RecyclerView
    private lateinit var adaptador: ListAdapter
    private var listasDeTareas: MutableList<ListaTareas> = mutableListOf()
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView = inflater.inflate(R.layout.fragment_lista_tareas, container, false)

        // 1. Inicialización
        tareaDAO = TareaDAO(requireContext())
        sharedPreferences = requireContext().getSharedPreferences("user_session", Context.MODE_PRIVATE)

        recyclerView = rootView.findViewById(R.id.recyclerViewListas)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // 2. Obtener el ID del usuario logueado
        val idUsuario = obtenerIdUsuarioLogueado()

        if (idUsuario == -1) {
            // Si no hay usuario logueado, volver al login
            Toast.makeText(requireContext(), "Sesión expirada", Toast.LENGTH_SHORT).show()
            findNavController().navigate(R.id.loginFragment) // CORREGIDO: usar ID directo
            return rootView
        }

        // 3. Cargar solo las listas del usuario actual
        listasDeTareas = tareaDAO.obtenerListas(idUsuario).toMutableList()

        // 4. Configuración del RecyclerView
        adaptador = ListAdapter(listasDeTareas, { listaSeleccionada ->
            // Navegar al detalle de la tarea seleccionada
            val action = ListaTareasFragmentDirections
                .actionListaTareasToDetalleTarea(listaSeleccionada.id)
            findNavController().navigate(action)
        }, { listaAEliminar ->
            // Mostrar diálogo de confirmación antes de eliminar
            confirmarEliminacion(listaAEliminar)
        })

        recyclerView.adapter = adaptador

        return rootView
    }

    private fun obtenerIdUsuarioLogueado(): Int {
        return sharedPreferences.getInt("user_id", -1)
    }

    private fun confirmarEliminacion(lista: ListaTareas) {
        AlertDialog.Builder(requireContext())
            .setTitle("Eliminar lista")
            .setMessage("¿Seguro que quieres eliminar esta lista?")
            .setPositiveButton("Sí") { _, _ ->
                eliminarLista(lista)
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun eliminarLista(lista: ListaTareas) {
        tareaDAO.eliminarLista(lista.id)
        listasDeTareas.remove(lista)
        adaptador.notifyDataSetChanged()
        Toast.makeText(requireContext(), "Lista eliminada", Toast.LENGTH_SHORT).show() // ✅ AÑADIDO: feedback al usuario
    }
}