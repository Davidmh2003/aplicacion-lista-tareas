package com.example.aplicacionlistadetareas

import android.content.Context
import android.content.SharedPreferences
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

class LoginFragment : Fragment() {

    private lateinit var tareaDAO: TareaDAO
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvRegistrarse: TextView
    private lateinit var sharedPreferences: SharedPreferences



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView = inflater.inflate(R.layout.fragment_login, container, false)

        tareaDAO = TareaDAO(requireContext())
        sharedPreferences = requireContext().getSharedPreferences("user_session", Context.MODE_PRIVATE)

        etEmail = rootView.findViewById(R.id.etEmail)
        etPassword = rootView.findViewById(R.id.etPassword)
        btnLogin = rootView.findViewById(R.id.btnLogin)
        tvRegistrarse = rootView.findViewById(R.id.tvRegistrarse)

        btnLogin.setOnClickListener {
            loginUsuario()
        }

        tvRegistrarse.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registroFragment)
        }

        return rootView
    }

    private fun loginUsuario() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(requireContext(), "Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val usuario = tareaDAO.loginUsuario(email, password)

        if (usuario != null) {
            // GUARDAR SESIÓN DEL USUARIO
            with(sharedPreferences.edit()) {
                putInt("user_id", usuario.id)
                putString("user_name", usuario.nombre)
                putString("user_email", usuario.email)
                putString("user_role", usuario.rol)
                apply()
            }

            Toast.makeText(requireContext(), "Bienvenido, ${usuario.nombre}", Toast.LENGTH_SHORT).show()
            findNavController().navigate(R.id.action_loginFragment_to_fragmentListaTareas)
        } else {
            Toast.makeText(requireContext(), "Email o contraseña incorrectos", Toast.LENGTH_SHORT).show()
        }
    }
}