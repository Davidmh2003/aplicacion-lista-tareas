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
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import database.TareaDAO
import model.ListaTareas
import model.Tarea
import adapter.TareaAdapter
import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Intent
import android.util.Log
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import androidx.navigation.fragment.findNavController
import com.example.aplicacionlistadetareas.notifications.NotificationReceiver

class DetalleTareaFragment : Fragment() {

    private lateinit var tareaDAO: TareaDAO
    private lateinit var editTextNombre: EditText
    private lateinit var editTextDescripcion: EditText
    private lateinit var btnGuardar: Button
    private lateinit var recyclerViewTareas: RecyclerView
    private lateinit var tareaAdapter: TareaAdapter
    private lateinit var btnAñadirTarea: Button
    private lateinit var btnFecha: Button
    private lateinit var btnHora: Button
    private lateinit var sharedPreferences: SharedPreferences

    // SOLUCIÓN: Calendar único para mantener fecha y hora combinadas
    private val calendarVencimiento = Calendar.getInstance().apply {
        // Establecer hora por defecto (1 hora en el futuro)
        add(Calendar.HOUR_OF_DAY, 1)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    private var listaTarea: ListaTareas? = null
    private val args: DetalleTareaFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView = inflater.inflate(R.layout.fragment_detalle_tarea, container, false)

        tareaDAO = TareaDAO(requireContext())
        sharedPreferences = requireContext().getSharedPreferences("user_session", Context.MODE_PRIVATE)

        // Inicializar vistas
        editTextNombre = rootView.findViewById(R.id.editTextNombreLista)
        editTextDescripcion = rootView.findViewById(R.id.editTextDescripcionLista)
        btnGuardar = rootView.findViewById(R.id.btnGuardarCambios)
        btnAñadirTarea = rootView.findViewById(R.id.btnAñadirTarea)
        btnFecha = rootView.findViewById(R.id.btnFechaVencimiento)
        btnHora = rootView.findViewById(R.id.btnHoraVencimiento)
        recyclerViewTareas = rootView.findViewById(R.id.recyclerViewTareas)

        // Configurar RecyclerView
        recyclerViewTareas.layoutManager = LinearLayoutManager(requireContext())
        tareaAdapter = TareaAdapter(
            mutableListOf(),
            { tarea ->
                // Eliminar tarea
                tareaDAO.eliminarTarea(tarea.id)
                cancelarRecordatorio(tarea)
                mostrarTareasDeLista()
            },
            { tarea ->
                // Marcar como completada
                tareaDAO.actualizarTarea(tarea)
                mostrarTareasDeLista()
            },
            { tarea ->
                // Editar tarea - Pasar solo el ID
                val action = DetalleTareaFragmentDirections.actionDetalleTareaToEditarTarea(tarea.id)
                findNavController().navigate(action)
            }
        )
        recyclerViewTareas.adapter = tareaAdapter

        // Cargar datos de la lista
        val listaId = args.id
        listaTarea = tareaDAO.obtenerListaPorId(listaId)

        listaTarea?.let {
            editTextNombre.setText(it.nombre)
            editTextDescripcion.setText(it.descripcion)
        }

        // Actualizar botones con fecha/hora inicial
        actualizarBotonFecha()

        // Configurar listeners
        btnGuardar.setOnClickListener {
            guardarCambios()
        }

        btnAñadirTarea.setOnClickListener {
            añadirTarea()
        }

        btnFecha.setOnClickListener {
            mostrarDatePicker()
        }

        btnHora.setOnClickListener {
            mostrarTimePicker()
        }

        // Cargar tareas
        mostrarTareasDeLista()

        return rootView
    }

    private fun mostrarDatePicker() {
        DatePickerDialog(requireContext(), { _, year, month, day ->
            // ✅ MANTENER la hora actual al cambiar la fecha
            calendarVencimiento.set(Calendar.YEAR, year)
            calendarVencimiento.set(Calendar.MONTH, month)
            calendarVencimiento.set(Calendar.DAY_OF_MONTH, day)

            actualizarBotonFecha()

        }, calendarVencimiento.get(Calendar.YEAR),
            calendarVencimiento.get(Calendar.MONTH),
            calendarVencimiento.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun mostrarTimePicker() {
        TimePickerDialog(requireContext(), { _, hour, minute ->
            // ✅ MANTENER la fecha actual al cambiar la hora
            calendarVencimiento.set(Calendar.HOUR_OF_DAY, hour)
            calendarVencimiento.set(Calendar.MINUTE, minute)
            calendarVencimiento.set(Calendar.SECOND, 0)

            actualizarBotonFecha()

        }, calendarVencimiento.get(Calendar.HOUR_OF_DAY),
            calendarVencimiento.get(Calendar.MINUTE), true).show()
    }

    private fun actualizarBotonFecha() {
        val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        btnFecha.text = formato.format(calendarVencimiento.time)

        // Mostrar también la hora por separado
        btnHora.text = String.format("%02d:%02d",
            calendarVencimiento.get(Calendar.HOUR_OF_DAY),
            calendarVencimiento.get(Calendar.MINUTE))
    }

    private fun guardarCambios() {
        val nuevoNombre = editTextNombre.text.toString().trim()
        val nuevaDescripcion = editTextDescripcion.text.toString().trim()

        if (nuevoNombre.isEmpty()) {
            Toast.makeText(requireContext(), "El nombre no puede estar vacío", Toast.LENGTH_SHORT).show()
            return
        }

        listaTarea?.let {
            it.nombre = nuevoNombre
            it.descripcion = nuevaDescripcion
            tareaDAO.actualizarLista(it)
            Toast.makeText(requireContext(), "Lista actualizada", Toast.LENGTH_SHORT).show()
        }
    }

    private fun añadirTarea() {
        val nombreTarea = view?.findViewById<EditText>(R.id.editTextNombreTarea)?.text.toString().trim()
        val descripcionTarea = view?.findViewById<EditText>(R.id.editTextDescripcionTarea)?.text.toString().trim()

        if (nombreTarea.isEmpty() || descripcionTarea.isEmpty()) {
            Toast.makeText(requireContext(), "Por favor ingresa nombre y descripción", Toast.LENGTH_SHORT).show()
            return
        }

        // Usar el Calendar combinado que mantiene fecha y hora
        val fechaVencimiento = calendarVencimiento.timeInMillis

        // MEJOR VALIDACIÓN: Permitir tiempos muy cercanos en el futuro
        val tiempoActual = System.currentTimeMillis()
        val margenPermitido = 60000 // 1 minuto de margen

        if (fechaVencimiento <= tiempoActual - margenPermitido) {
            Toast.makeText(requireContext(),
                "La fecha de vencimiento debe ser futura (mínimo 1 minuto)",
                Toast.LENGTH_LONG).show()
            return
        }

        val nuevaTarea = Tarea(
            titulo = nombreTarea,
            descripcion = descripcionTarea,
            idLista = listaTarea!!.id,
            completada = false,
            fechaVencimiento = fechaVencimiento
        )

        val idGenerado = tareaDAO.agregarTarea(nuevaTarea).toInt()
        val tareaConId = nuevaTarea.copy(id = idGenerado)

        programarRecordatorio(tareaConId)

        // Limpiar campos
        view?.findViewById<EditText>(R.id.editTextNombreTarea)?.text?.clear()
        view?.findViewById<EditText>(R.id.editTextDescripcionTarea)?.text?.clear()

        //Resetear el Calendar para la próxima tarea (1 hora en el futuro)
        calendarVencimiento.timeInMillis = System.currentTimeMillis()
        calendarVencimiento.add(Calendar.HOUR_OF_DAY, 1)
        calendarVencimiento.set(Calendar.MINUTE, 0)
        actualizarBotonFecha()

        mostrarTareasDeLista()
        Toast.makeText(requireContext(), "Tarea añadida", Toast.LENGTH_SHORT).show()
    }

    private fun mostrarTareasDeLista() {
        val tareas = tareaDAO.obtenerTareasPorLista(listaTarea!!.id) ?: emptyList()
        tareaAdapter.actualizarLista(tareas)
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
            // ✅ Usar setAndAllowWhileIdle (no requiere permisos especiales)
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, fechaMillis, pendingIntent)

            Log.d("ALARMA", "Recordatorio programado para: ${Date(fechaMillis)} - Tarea: ${tarea.titulo}")
        }
    }

    private fun cancelarRecordatorio(tarea: Tarea) {
        val intent = Intent(requireContext(), NotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            tarea.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent)
    }
}