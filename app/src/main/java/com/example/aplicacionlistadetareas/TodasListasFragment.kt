package com.example.aplicacionlistadetareas

import adapter.ListasAdminAdapter
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aplicacionlistadetareas.databinding.FragmentTodasListasBinding
import database.TareaDAO

class TodasListasFragment : Fragment() {

    private var _binding: FragmentTodasListasBinding? = null
    private val binding get() = _binding!!
    private lateinit var tareaDAO: TareaDAO
    private lateinit var adapter: ListasAdminAdapter
    private var listaListasConUsuarios = mutableListOf<TareaDAO.ListaConUsuario>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTodasListasBinding.inflate(inflater, container, false)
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

        // Configurar RecyclerView
        binding.recyclerViewListas.layoutManager = LinearLayoutManager(requireContext())
        adapter = ListasAdminAdapter(listaListasConUsuarios)
        binding.recyclerViewListas.adapter = adapter

        // Cargar listas
        cargarListas()

        // Configurar filtros
        binding.btnFiltrarUsuario.setOnClickListener {
            filtrarPorUsuario(binding.etFiltrarUsuario.text.toString())
        }

        binding.btnLimpiarFiltro.setOnClickListener {
            binding.etFiltrarUsuario.text.clear()
            cargarListas()
        }
    }

    private fun cargarListas() {
        listaListasConUsuarios.clear()
        listaListasConUsuarios.addAll(tareaDAO.obtenerTodasListasConUsuarios())
        adapter.notifyDataSetChanged()

        if (listaListasConUsuarios.isEmpty()) {
            binding.textViewVacio.visibility = View.VISIBLE
        } else {
            binding.textViewVacio.visibility = View.GONE
        }

        // Actualizar estadísticas en la UI
        binding.textViewTotalListas.text = "Total: ${listaListasConUsuarios.size}"
    }

    private fun filtrarPorUsuario(filtro: String) {
        if (filtro.isEmpty()) {
            cargarListas()
            return
        }

        val listasFiltradas = listaListasConUsuarios.filter {
            it.usuarioNombre.contains(filtro, ignoreCase = true) ||
                    it.usuarioEmail.contains(filtro, ignoreCase = true)
        }

        adapter.actualizarLista(listasFiltradas.toMutableList())
        binding.textViewTotalListas.text = "Mostrando: ${listasFiltradas.size}"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}