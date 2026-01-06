package com.example.aplicacionlistadetareas

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupActionBarWithNavController
import com.example.aplicacionlistadetareas.databinding.ActivityMainBinding
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton
import database.TareaDAO

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var tareaDAO: TareaDAO
    private lateinit var navController: NavController
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("MainActivity", "onCreate MainActivity")

        setContentView(R.layout.activity_main)

        // 1. INICIALIZACIÓN
        sharedPreferences = getSharedPreferences("user_session", Context.MODE_PRIVATE)
        tareaDAO = TareaDAO(this)

        // 2. TOOLBAR
        val toolbar: MaterialToolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        // 3. NAVEGACIÓN
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment_content_main) as? NavHostFragment

        if (navHostFragment != null) {
            navController = navHostFragment.navController

            // ACTUALIZAR MENÚ AL CAMBIAR DE FRAGMENT
            navController.addOnDestinationChangedListener { _, destination, _ ->
                val fab = findViewById<FloatingActionButton>(R.id.fab)
                when (destination.id) {
                    R.id.fragmentListaTareas -> fab.show()
                    R.id.loginFragment, R.id.registroFragment -> fab.hide()
                    else -> fab.hide()
                }

                // FORZAR ACTUALIZACIÓN DEL MENÚ
                invalidateOptionsMenu()
            }

            setupActionBarWithNavController(navController)
        } else {
            Log.e("MainActivity", "NavHostFragment no encontrado.")
        }

        // 4. FAB
        val fab: FloatingActionButton = findViewById(R.id.fab)
        fab.setOnClickListener {
            if (navController.currentDestination?.id == R.id.fragmentListaTareas) {
                if (estaUsuarioLogueado()) {
                    navController.navigate(R.id.action_listaTareas_to_crearListaTarea)
                } else {
                    Toast.makeText(this, "Debes iniciar sesión primero", Toast.LENGTH_SHORT).show()
                    navController.navigate(R.id.loginFragment)
                }
            }
        }

        // 5. VERIFICAR SESIÓN
        verificarSesionUsuario()
    }

    private fun verificarSesionUsuario() {
        val idUsuario = sharedPreferences.getInt("user_id", -1)
        if (idUsuario == -1) {
            Log.d("MainActivity", "No hay usuario logueado, navegando a login")
            if (::navController.isInitialized) {
                navController.navigate(R.id.loginFragment)
            }
        } else {
            Log.d("MainActivity", "Usuario logueado con ID: $idUsuario")
        }
    }

    private fun estaUsuarioLogueado(): Boolean {
        return sharedPreferences.getInt("user_id", -1) != -1
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)

        //CONTROL DINÁMICO DE VISIBILIDAD
        val currentDestination = navController.currentDestination?.id

        val adminItem = menu.findItem(R.id.action_admin)
        val logoutItem = menu.findItem(R.id.action_logout)

        when (currentDestination) {
            //  LOGIN/REGISTRO: OCULTAR TODO
            R.id.loginFragment, R.id.registroFragment -> {
                adminItem?.isVisible = false
                logoutItem?.isVisible = false
                Log.d("MENU", "Ocultando menú en login/registro")
            }

            // APP PRINCIPAL: MOSTRAR SEGÚN PERMISOS
            else -> {
                val esAdmin = PermisosHelper.esAdministrador(this)
                adminItem?.isVisible = esAdmin
                logoutItem?.isVisible = estaUsuarioLogueado()
                Log.d("MENU", "Admin visible: $esAdmin, Logout visible: ${estaUsuarioLogueado()}")
            }
        }

        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                Toast.makeText(this, "Configuración", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.action_admin -> {
                if (::navController.isInitialized && PermisosHelper.esAdministrador(this)) {
                    navController.navigate(R.id.adminPanelFragment)
                } else {
                    Toast.makeText(this, "Error de navegación o permisos", Toast.LENGTH_SHORT).show()
                }
                true
            }
            R.id.action_logout -> {
                cerrarSesion()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun cerrarSesion() {
        with(sharedPreferences.edit()) {
            clear()
            apply()
        }

        Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()

        if (::navController.isInitialized) {
            navController.navigate(R.id.loginFragment)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return if (::navController.isInitialized) {
            navController.navigateUp() || super.onSupportNavigateUp()
        } else {
            super.onSupportNavigateUp()
        }
    }

    companion object {
        private const val TAG = "MainActivity"
    }
}