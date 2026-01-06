package com.example.aplicacionlistadetareas
import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.fragment.app.Fragment
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import database.TareaDAO
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import model.Tarea
import com.example.aplicacionlistadetareas.notifications.NotificationReceiver

class EditarTareaFragment : Fragment() {

    private lateinit var etTitulo: EditText
    private lateinit var etDescripcion: EditText
    private lateinit var btnFechaVencimiento: Button
    private lateinit var cbCompletada: CheckBox
    private lateinit var btnGuardar: Button

    private var fechaVencimientoEnMillis: Long? = null
    private lateinit var tarea: Tarea
    private val dbHelper by lazy { TareaDAO(requireContext()) }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_editar_tarea, container, false)

        etTitulo = view.findViewById(R.id.etTitulo)
        etDescripcion = view.findViewById(R.id.etDescripcion)
        btnFechaVencimiento = view.findViewById(R.id.btnFechaVencimiento)
        cbCompletada = view.findViewById(R.id.cbCompletada)
        btnGuardar = view.findViewById(R.id.btnGuardar)

        //Obtener el ID del argumento
        val tareaId = arguments?.getInt("tareaId") ?: -1

        if (tareaId == -1) {
            Toast.makeText(requireContext(), "Error: Tarea no encontrada", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
            return view
        }

        // Cargar la tarea desde la base de datos
        tarea = dbHelper.obtenerTareaPorId(tareaId) ?: run {
            Toast.makeText(requireContext(), "Error: Tarea no encontrada", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
            return view
        }

        cargarDatosEnUI()

        btnFechaVencimiento.setOnClickListener {
            mostrarDatePicker()
        }

        btnGuardar.setOnClickListener {
            guardarCambios()
        }

        return view
    }

    private fun cargarDatosEnUI() {
        etTitulo.setText(tarea.titulo)
        etDescripcion.setText(tarea.descripcion)
        cbCompletada.isChecked = tarea.completada

        if (tarea.fechaVencimiento != null) {
            fechaVencimientoEnMillis = tarea.fechaVencimiento
            val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            btnFechaVencimiento.text = formato.format(Date(fechaVencimientoEnMillis!!))
        } else {
            btnFechaVencimiento.text = "Seleccionar fecha de vencimiento"
        }
    }

    private fun mostrarDatePicker() {
        val calendar = Calendar.getInstance()
        if (fechaVencimientoEnMillis != null) {
            calendar.timeInMillis = fechaVencimientoEnMillis!!
        }

        val datePicker = DatePickerDialog(requireContext(),
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                fechaVencimientoEnMillis = calendar.timeInMillis
                val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                btnFechaVencimiento.text = formato.format(calendar.time)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePicker.show()
    }

    private fun guardarCambios() {
        val nuevoTitulo = etTitulo.text.toString().trim()
        val nuevaDescripcion = etDescripcion.text.toString().trim()
        val completada = cbCompletada.isChecked

        if (nuevoTitulo.isEmpty()) {
            Toast.makeText(requireContext(), "El título no puede estar vacío", Toast.LENGTH_SHORT).show()
            return
        }

        val tareaActualizada = tarea.copy(
            titulo = nuevoTitulo,
            descripcion = nuevaDescripcion,
            completada = completada,
            fechaVencimiento = fechaVencimientoEnMillis
        )

        dbHelper.actualizarTarea(tareaActualizada)

        // Si la fecha es null, cancelar el recordatorio. Si no, programarlo.
        if (tareaActualizada.fechaVencimiento == null) {
            cancelarRecordatorio(tareaActualizada)
        } else {
            programarRecordatorio(tareaActualizada)
        }

        Toast.makeText(requireContext(), "Tarea actualizada", Toast.LENGTH_SHORT).show()

        findNavController().navigateUp()
    }

    private fun programarRecordatorio(tarea: Tarea) {
        val intent = Intent(requireContext(), NotificationReceiver::class.java).apply {
            putExtra("title", tarea.titulo)
            putExtra("content", tarea.descripcion)
            putExtra("taskId", tarea.id)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            tarea.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager

        tarea.fechaVencimiento?.let { fechaMillis ->
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, fechaMillis, pendingIntent)

            Log.d("ALARMA", "Recordatorio programado para: ${Date(fechaMillis)} - Tarea: ${tarea.titulo}")
            Toast.makeText(requireContext(), "Recordatorio programado", Toast.LENGTH_SHORT).show()
        }
    }

    fun cancelarRecordatorio(tarea: Tarea) {
        val intent = Intent(requireContext(), NotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            tarea.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent)
    }
}