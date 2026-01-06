package com.example.aplicacionlistadetareas

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.example.aplicacionlistadetareas.databinding.FragmentBackupBinding
import database.TareaDAO
import java.io.File
import java.io.FileOutputStream
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BackupFragment : Fragment() {

    private var _binding: FragmentBackupBinding? = null
    private val binding get() = _binding!!
    private lateinit var tareaDAO: TareaDAO
    private var backupFile: File? = null

    // Contract para seleccionar archivo
    private val pickFileLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                importarBackup(uri)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBackupBinding.inflate(inflater, container, false)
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

        // Configurar botones
        binding.btnCrearBackup.setOnClickListener {
            crearBackup()
        }

        binding.btnCompartirBackup.setOnClickListener {
            compartirBackup()
        }

        binding.btnImportarBackup.setOnClickListener {
            seleccionarArchivoParaImportar()
        }

        binding.btnEliminarBackups.setOnClickListener {
            eliminarBackupsAntiguos()
        }
    }

    private fun crearBackup() {
        try {
            // Crear directorio de backups si no existe
            val backupDir = File(requireContext().filesDir, "backups")
            if (!backupDir.exists()) {
                backupDir.mkdirs()
            }

            // Generar nombre con fecha
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "backup_tareas_$timestamp.json"
            backupFile = File(backupDir, fileName)

            // Exportar datos a JSON
            val datos = exportarDatosJSON()

            FileWriter(backupFile).use { writer ->
                writer.write(datos)
            }

            // Actualizar UI
            binding.textViewInfoBackup.text = """
                ✅ Backup creado exitosamente
                
                📁 Archivo: $fileName
                📅 Fecha: ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())}
                💾 Tamaño: ${backupFile!!.length() / 1024} KB
            """.trimIndent()

            binding.btnCompartirBackup.isEnabled = true
            Toast.makeText(requireContext(), "Backup creado exitosamente", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            binding.textViewInfoBackup.text = "❌ Error al crear backup: ${e.message}"
            Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun exportarDatosJSON(): String {

        val usuarios = tareaDAO.obtenerTodosUsuarios()
        val listasConUsuarios = tareaDAO.obtenerTodasListasConUsuarios()
        val estadisticas = tareaDAO.obtenerEstadisticasSistema()

        return """
            {
                "metadata": {
                    "export_date": "${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())}",
                    "app_version": "1.0",
                    "total_users": ${usuarios.size},
                    "total_lists": ${listasConUsuarios.size}
                },
                "statistics": {
                    "total_tasks": ${estadisticas.totalTareas},
                    "completed_tasks": ${estadisticas.tareasCompletadas},
                    "completion_rate": ${if (estadisticas.totalTareas > 0) (estadisticas.tareasCompletadas * 100) / estadisticas.totalTareas else 0}
                }
            }
        """.trimIndent()
    }

    private fun compartirBackup() {
        backupFile?.let { file ->
            val uri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.provider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Backup Aplicación Lista de Tareas")
                putExtra(Intent.EXTRA_TEXT, "Backup de datos de la aplicación Lista de Tareas")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            startActivity(Intent.createChooser(shareIntent, "Compartir backup"))
        } ?: run {
            Toast.makeText(requireContext(), "Primero crea un backup", Toast.LENGTH_SHORT).show()
        }
    }

    private fun seleccionarArchivoParaImportar() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "application/json"
            addCategory(Intent.CATEGORY_OPENABLE)
        }

        pickFileLauncher.launch(intent)
    }

    private fun importarBackup(uri: Uri) {
        try {
            requireContext().contentResolver.openInputStream(uri)?.use { inputStream ->
                val contenido = inputStream.bufferedReader().use { it.readText() }


                // Por ahora solo mostramos el contenido
                binding.textViewInfoBackup.text = """
                    📥 Backup seleccionado para importar
                    
                    Contenido del archivo (primeras 500 caracteres):
                    ${contenido.take(500)}...
                    
                    ⚠️ Nota: La función de importación real necesita implementarse.
                """.trimIndent()

                Toast.makeText(requireContext(), "Archivo seleccionado (importación pendiente)", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            binding.textViewInfoBackup.text = "❌ Error al leer archivo: ${e.message}"
            Toast.makeText(requireContext(), "Error al leer archivo", Toast.LENGTH_SHORT).show()
        }
    }

    private fun eliminarBackupsAntiguos() {
        try {
            val backupDir = File(requireContext().filesDir, "backups")
            if (backupDir.exists() && backupDir.isDirectory) {
                val backups = backupDir.listFiles()
                var eliminados = 0

                backups?.forEach { file ->
                    if (file.delete()) {
                        eliminados++
                    }
                }

                binding.textViewInfoBackup.text = "🗑️ Se eliminaron $eliminados backups antiguos"
                backupFile = null
                binding.btnCompartirBackup.isEnabled = false

                Toast.makeText(requireContext(), "Backups eliminados: $eliminados", Toast.LENGTH_SHORT).show()
            } else {
                binding.textViewInfoBackup.text = "📭 No hay backups para eliminar"
            }
        } catch (e: Exception) {
            binding.textViewInfoBackup.text = "❌ Error al eliminar backups: ${e.message}"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}