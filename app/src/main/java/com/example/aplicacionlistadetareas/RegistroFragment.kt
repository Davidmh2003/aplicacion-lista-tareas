package com.example.aplicacionlistadetareas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import database.TareaDAO
import model.Usuario

class RegistroFragment : Fragment() {

    private lateinit var tareaDAO: TareaDAO
    private lateinit var etNombre: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnRegistrarse: Button
    private lateinit var tvLogin: TextView




    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView = inflater.inflate(R.layout.fragment_registro, container, false)

        tareaDAO = TareaDAO(requireContext())

        etNombre = rootView.findViewById(R.id.etNombre)
        etEmail = rootView.findViewById(R.id.etEmail)
        etPassword = rootView.findViewById(R.id.etPassword)
        etConfirmPassword = rootView.findViewById(R.id.etConfirmPassword)
        btnRegistrarse = rootView.findViewById(R.id.btnRegistrarse)
        tvLogin = rootView.findViewById(R.id.tvLogin)

        btnRegistrarse.setOnClickListener {
            registrarUsuario()
        }

        tvLogin.setOnClickListener {
            findNavController().navigate(R.id.action_registroFragment_to_loginFragment)
        }

        return rootView
    }

    private fun registrarUsuario() {
        val nombre = etNombre.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()

        if (nombre.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(requireContext(), "Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        if (password != confirmPassword) {
            Toast.makeText(requireContext(), "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(requireContext(), "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show()
            return
        }

        if (tareaDAO.existeEmail(email)) {
            Toast.makeText(requireContext(), "Este email ya está registrado", Toast.LENGTH_SHORT).show()
            return
        }

        val nuevoUsuario = Usuario(
            nombre = nombre,
            email = email,
            password = password,
            rol = "normal"
        )

        val resultado = tareaDAO.registrarUsuario(nuevoUsuario)

        if (resultado != -1L) {
            Toast.makeText(requireContext(), "Registro exitoso. Ahora puedes iniciar sesión", Toast.LENGTH_SHORT).show()
            findNavController().navigate(R.id.action_registroFragment_to_loginFragment)
        } else {
            Toast.makeText(requireContext(), "Error al registrar usuario", Toast.LENGTH_SHORT).show()
        }
    }
}