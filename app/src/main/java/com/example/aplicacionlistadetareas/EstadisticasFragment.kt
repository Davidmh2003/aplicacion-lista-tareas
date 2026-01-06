package com.example.aplicacionlistadetareas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.aplicacionlistadetareas.databinding.FragmentEstadisticasBinding
import database.TareaDAO

class EstadisticasFragment : Fragment() {

    private var _binding: FragmentEstadisticasBinding? = null
    private val binding get() = _binding!!
    private lateinit var tareaDAO: TareaDAO

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEstadisticasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (!PermisosHelper.esAdministrador(requireContext())) {
            Toast.makeText(requireContext(), "No tienes permisos", Toast.LENGTH_SHORT).show()
            requireActivity().onBackPressed()
            return
        }

        tareaDAO = TareaDAO(requireContext())

        // Cargar estadísticas
        cargarEstadisticas()

        // Configurar botón de refrescar
        binding.btnRefrescar.setOnClickListener {
            cargarEstadisticas()
            Toast.makeText(requireContext(), "Estadísticas actualizadas", Toast.LENGTH_SHORT).show()
        }
    }

    private fun cargarEstadisticas() {
        val estadisticas = tareaDAO.obtenerEstadisticasSistema()

        // Actualizar UI
        binding.textViewTotalUsuarios.text = " ${estadisticas.totalUsuarios} usuarios"
        binding.textViewTotalListas.text = " ${estadisticas.totalListas} listas"
        binding.textViewTotalTareas.text = " ${estadisticas.totalTareas} tareas"
        binding.textViewTareasCompletadas.text = " ${estadisticas.tareasCompletadas} completadas"

        // Calcular porcentaje de completadas
        val porcentajeCompletadas = if (estadisticas.totalTareas > 0) {
            (estadisticas.tareasCompletadas * 100) / estadisticas.totalTareas
        } else {
            0
        }
        binding.textViewPorcentajeCompletadas.text = " $porcentajeCompletadas% completadas"

        // Usuario más activo
        binding.textViewUsuarioMasActivo.text = estadisticas.usuarioMasActivo ?: "N/A"

        // Lista más grande
        binding.textViewListaMasGrande.text = estadisticas.listaMasGrande ?: "N/A"

        // Promedios
        val promedioListasPorUsuario = if (estadisticas.totalUsuarios > 0) {
            String.format("%.1f", estadisticas.totalListas.toDouble() / estadisticas.totalUsuarios)
        } else {
            "0.0"
        }

        val promedioTareasPorLista = if (estadisticas.totalListas > 0) {
            String.format("%.1f", estadisticas.totalTareas.toDouble() / estadisticas.totalListas)
        } else {
            "0.0"
        }

        binding.textViewPromedioListasUsuario.text = " $promedioListasPorUsuario listas por usuario"
        binding.textViewPromedioTareasLista.text = " $promedioTareasPorLista tareas por lista"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}