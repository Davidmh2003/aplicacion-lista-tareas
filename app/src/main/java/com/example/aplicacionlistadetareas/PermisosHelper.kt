package com.example.aplicacionlistadetareas

import android.content.Context
import android.util.Log
import database.TareaDAO

object PermisosHelper {

    fun esAdministrador(context: Context): Boolean {
        val sharedPrefs = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)

        // 1. Verificar que hay sesión activa
        val userId = sharedPrefs.getInt("user_id", -1)
        if (userId == -1) {
            Log.d("PERMISOS", "No hay usuario logueado")
            return false
        }

        // 2. Verificar rol en SharedPreferences
        val rolSharedPrefs = sharedPrefs.getString("user_role", "normal") ?: "normal"
        Log.d("PERMISOS", "Rol en SharedPrefs: $rolSharedPrefs")

        if (rolSharedPrefs != "admin") {
            return false
        }

        // 3. VERIFICACIÓN CRÍTICA: Comprobar en la BD
        try {
            val tareaDAO = TareaDAO(context)
            val usuario = tareaDAO.obtenerUsuarioPorId(userId)

            return usuario != null && usuario.rol == "admin"
        } catch (e: Exception) {
            Log.e("PERMISOS", "Error verificando usuario en BD: ${e.message}")
            return false
        }
    }
}