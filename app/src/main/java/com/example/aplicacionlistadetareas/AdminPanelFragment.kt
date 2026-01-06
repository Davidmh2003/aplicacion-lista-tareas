package com.example.aplicacionlistadetareas

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.aplicacionlistadetareas.databinding.FragmentAdminPanelBinding

class AdminPanelFragment : Fragment() {

    private var _binding: FragmentAdminPanelBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminPanelBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Verificar permisos
        if (!PermisosHelper.esAdministrador(requireContext())) {
            Toast.makeText(
                requireContext(),
                "No tienes permisos de administrador",
                Toast.LENGTH_SHORT
            ).show()
            findNavController().navigateUp()
            return
        }

        // Configurar botones con navegación real
        binding.btnGestionarUsuarios.setOnClickListener {
            findNavController().navigate(R.id.action_adminPanel_to_gestionUsuarios)
        }

        binding.btnVerTodasListas.setOnClickListener {
            findNavController().navigate(R.id.action_adminPanel_to_todasListas)
        }

        binding.btnEstadisticas.setOnClickListener {
            findNavController().navigate(R.id.action_adminPanel_to_estadisticas)
        }

        binding.btnBackup.setOnClickListener {
            findNavController().navigate(R.id.action_adminPanel_to_backup)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}