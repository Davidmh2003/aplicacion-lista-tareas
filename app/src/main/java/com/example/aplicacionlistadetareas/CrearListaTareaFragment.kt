package com.example.aplicacionlistadetareas

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import database.TareaDAO
import model.ListaTareas

class CrearListaTareaFragment : Fragment() {

    private lateinit var tareaDAO: TareaDAO
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView = inflater.inflate(R.layout.fragment_crear_lista_tarea, container, false)

        tareaDAO = TareaDAO(requireContext())
        sharedPreferences = requireContext().getSharedPreferences("user_session", Context.MODE_PRIVATE)

        val editTextNombreLista: EditText = rootView.findViewById(R.id.editTextNombreLista)
        val editTextDescripcionLista: EditText = rootView.findViewById(R.id.editTextDescripcionLista)
        val btnGuardarLista: Button = rootView.findViewById(R.id.btnGuardarLista)

        btnGuardarLista.setOnClickListener {
            val nombreLista = editTextNombreLista.text.toString()
            val descripcionLista = editTextDescripcionLista.text.toString()

            if (nombreLista.isNotEmpty() && descripcionLista.isNotEmpty()) {
                val nuevaLista = ListaTareas(nombre = nombreLista, descripcion = descripcionLista)

                // USAR ID DEL USUARIO LOGUEADO
                val idUsuario = sharedPreferences.getInt("user_id", -1)
                if (idUsuario != -1) {
                    tareaDAO.agregarLista(nuevaLista, idUsuario)
                    Toast.makeText(requireContext(), "Lista creada exitosamente", Toast.LENGTH_SHORT).show()
                    findNavController().navigate(R.id.fragmentListaTareas)
                } else {
                    Toast.makeText(requireContext(), "Error de sesión", Toast.LENGTH_SHORT).show()
                    findNavController().navigate(R.id.loginFragment)
                }
            } else {
                Toast.makeText(requireContext(), "Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
            }
        }

        return rootView
    }
}