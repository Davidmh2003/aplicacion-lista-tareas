package database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import model.ListaTareas
import model.Tarea
import model.Usuario

class TareaDAO(context: Context) {
    private val dbHelper = SQLiteHelper(context)


    fun registrarUsuario(usuario: Usuario): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(SQLiteHelper.COLUMN_NOMBRE, usuario.nombre)
            put(SQLiteHelper.COLUMN_EMAIL, usuario.email)
            put(SQLiteHelper.COLUMN_PASSWORD, usuario.password)
            put(SQLiteHelper.COLUMN_ROL, usuario.rol)
        }
        return db.insert(SQLiteHelper.TABLE_USUARIOS, null, values)
    }


    fun loginUsuario(email: String, password: String): Usuario? {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM ${SQLiteHelper.TABLE_USUARIOS} WHERE ${SQLiteHelper.COLUMN_EMAIL} = ? AND ${SQLiteHelper.COLUMN_PASSWORD} = ?",
            arrayOf(email, password)
        )

        return if (cursor.moveToFirst()) {
            Usuario(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_ID)),
                nombre = cursor.getString(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_NOMBRE)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_EMAIL)),
                password = cursor.getString(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_PASSWORD)),
                rol = cursor.getString(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_ROL)) // ← OBTENER ROL
            )
        } else {
            null
        }.also { cursor.close() }
    }
    fun existeEmail(email: String): Boolean {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM ${SQLiteHelper.TABLE_USUARIOS} WHERE ${SQLiteHelper.COLUMN_EMAIL} = ?",
            arrayOf(email)
        )
        val existe = cursor.count > 0
        cursor.close()
        return existe
    }

    // === OPERACIONES DE LISTAS (actualizadas con usuario) ===

    fun agregarLista(lista: ListaTareas, idUsuario: Int): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(SQLiteHelper.COLUMN_NOMBRE, lista.nombre)
            put(SQLiteHelper.COLUMN_DESCRIPCION, lista.descripcion)
            put(SQLiteHelper.COLUMN_ID_USUARIO, idUsuario)
        }
        return db.insert(SQLiteHelper.TABLE_LISTAS, null, values)
    }


    fun obtenerListas(idUsuario: Int): List<ListaTareas> {
        val listas = mutableListOf<ListaTareas>()
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(
            SQLiteHelper.TABLE_LISTAS,
            null,
            "${SQLiteHelper.COLUMN_ID_USUARIO}=?", // FILTRAR POR USUARIO
            arrayOf(idUsuario.toString()),
            null,
            null,
            "${SQLiteHelper.COLUMN_ID} DESC"
        )

        if (cursor.moveToFirst()) {
            do {
                val lista = ListaTareas(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_ID)),
                    nombre = cursor.getString(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_NOMBRE)),
                    descripcion = cursor.getString(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_DESCRIPCION))
                )
                listas.add(lista)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return listas
    }

    // Crear una nueva lista
    fun agregarLista(lista: ListaTareas): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(SQLiteHelper.COLUMN_NOMBRE, lista.nombre)
            put(SQLiteHelper.COLUMN_DESCRIPCION, lista.descripcion)
        }
        return db.insert(SQLiteHelper.TABLE_LISTAS, null, values)
    }

    // Crear una nueva tarea
    fun agregarTarea(tarea: Tarea): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(SQLiteHelper.COLUMN_TITULO, tarea.titulo)
            put(SQLiteHelper.COLUMN_DESCRIPCION, tarea.descripcion)
            put(SQLiteHelper.COLUMN_COMPLETADA, if (tarea.completada) 1 else 0)
            put(SQLiteHelper.COLUMN_ID_LISTA, tarea.idLista)
            tarea.fechaVencimiento?.let {
                put(SQLiteHelper.COLUMN_FECHA_VENCIMIENTO, it)
            }
        }
        return db.insert(SQLiteHelper.TABLE_TAREAS, null, values)
    }


    // Función para eliminar una tarea
    fun eliminarTarea(id: Int) {
        val db = dbHelper.writableDatabase
        val whereClause = "id = ?"
        val whereArgs = arrayOf(id.toString())

        db.delete("tareas", whereClause, whereArgs)
        db.close()
    }

    fun actualizarTarea(tarea: Tarea) {
        val db = dbHelper.writableDatabase
        val contentValues = ContentValues().apply {
            put("titulo", tarea.titulo)
            put("descripcion", tarea.descripcion)
            put("completada", if (tarea.completada) 1 else 0)
            put("id_lista", tarea.idLista)
            if (tarea.fechaVencimiento != null) {
                put("fecha_vencimiento", tarea.fechaVencimiento)
            } else {
                putNull("fecha_vencimiento")
            }
        }
        db.update("tareas", contentValues, "id = ?", arrayOf(tarea.id.toString()))
        db.close()
    }

    fun actualizarLista(lista: ListaTareas) {

        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("nombre", lista.nombre)
            put("descripcion", lista.descripcion)
        }
        db.update("listas_tareas", values, "id = ?", arrayOf(lista.id.toString()))
        db.close()
    }

    fun eliminarLista(idLista: Int) {
        val db = dbHelper.writableDatabase
        db.delete("listas_tareas", "id = ?", arrayOf(idLista.toString()))
        db.close()
    }



    // Obtener todas las listas
    fun obtenerListas(): List<ListaTareas> {
        val listas = mutableListOf<ListaTareas>()
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(
            SQLiteHelper.TABLE_LISTAS,
            null,
            null,
            null,
            null,
            null,
            "${SQLiteHelper.COLUMN_ID} DESC"
        )

        if (cursor.moveToFirst()) {
            do {
                val lista = ListaTareas(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_ID)),
                    nombre = cursor.getString(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_NOMBRE)),
                    descripcion = cursor.getString(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_DESCRIPCION))
                )
                listas.add(lista)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return listas
    }

    fun obtenerTareasPorLista(idLista: Int): List<Tarea> {
        val tareas = mutableListOf<Tarea>()
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(
            SQLiteHelper.TABLE_TAREAS,
            null,
            "${SQLiteHelper.COLUMN_ID_LISTA}=?",
            arrayOf(idLista.toString()),
            null,
            null,
            "${SQLiteHelper.COLUMN_ID} DESC"
        )

        if (cursor.moveToFirst()) {
            do {
                val fechaVencimientoIndex = cursor.getColumnIndex(SQLiteHelper.COLUMN_FECHA_VENCIMIENTO)
                val fechaVencimiento = if (fechaVencimientoIndex != -1 && !cursor.isNull(fechaVencimientoIndex)) {
                    cursor.getLong(fechaVencimientoIndex)
                } else {
                    null
                }

                val tarea = Tarea(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_ID)),
                    idLista = cursor.getInt(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_ID_LISTA)),
                    titulo = cursor.getString(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_TITULO)),
                    descripcion = cursor.getString(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_DESCRIPCION)),
                    completada = cursor.getInt(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_COMPLETADA)) == 1,
                    fechaVencimiento = fechaVencimiento
                )
                tareas.add(tarea)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return tareas
    }


    fun obtenerListaPorId(id: Int): ListaTareas? {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM listas_tareas WHERE id = ?", arrayOf(id.toString()))

        return if (cursor.moveToFirst()) {
            val lista = ListaTareas(
                cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                cursor.getString(cursor.getColumnIndexOrThrow("descripcion"))
            )
            cursor.close()
            db.close()
            lista
        } else {
            cursor.close()
            db.close()
            null
        }
    }



    fun obtenerTodosUsuarios(): List<Usuario> {
        val usuarios = mutableListOf<Usuario>()
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(
            SQLiteHelper.TABLE_USUARIOS,
            null,  // Todas las columnas
            null,  // Sin WHERE (todos los usuarios)
            null,
            null,
            null,
            "${SQLiteHelper.COLUMN_ID} DESC"
        )

        if (cursor.moveToFirst()) {
            do {
                val usuario = Usuario(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_ID)),
                    nombre = cursor.getString(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_NOMBRE)),
                    email = cursor.getString(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_EMAIL)),
                    password = cursor.getString(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_PASSWORD)),
                    rol = cursor.getString(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_ROL))
                )
                usuarios.add(usuario)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return usuarios
    }

    // === MÉTODOS PARA ADMINISTRADOR ===

    // 1. Actualizar rol de usuario
    fun actualizarRolUsuario(idUsuario: Int, nuevoRol: String): Boolean {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(SQLiteHelper.COLUMN_ROL, nuevoRol)
        }

        val filasActualizadas = db.update(
            SQLiteHelper.TABLE_USUARIOS,
            values,
            "${SQLiteHelper.COLUMN_ID} = ?",
            arrayOf(idUsuario.toString())
        )

        db.close()
        return filasActualizadas > 0
    }

    // 2. Eliminar usuario (y sus listas/tareas)
    fun eliminarUsuario(idUsuario: Int): Boolean {
        val db = dbHelper.writableDatabase

        // Primero obtener todas las listas del usuario
        val cursor = db.rawQuery(
            "SELECT ${SQLiteHelper.COLUMN_ID} FROM ${SQLiteHelper.TABLE_LISTAS} WHERE ${SQLiteHelper.COLUMN_ID_USUARIO} = ?",
            arrayOf(idUsuario.toString())
        )

        val idsListas = mutableListOf<Int>()
        if (cursor.moveToFirst()) {
            do {
                idsListas.add(cursor.getInt(0))
            } while (cursor.moveToNext())
        }
        cursor.close()

        // Eliminar tareas de cada lista
        for (idLista in idsListas) {
            db.delete(
                SQLiteHelper.TABLE_TAREAS,
                "${SQLiteHelper.COLUMN_ID_LISTA} = ?",
                arrayOf(idLista.toString())
            )
        }

        // Eliminar listas del usuario
        db.delete(
            SQLiteHelper.TABLE_LISTAS,
            "${SQLiteHelper.COLUMN_ID_USUARIO} = ?",
            arrayOf(idUsuario.toString())
        )

        // Finalmente eliminar el usuario
        val filasEliminadas = db.delete(
            SQLiteHelper.TABLE_USUARIOS,
            "${SQLiteHelper.COLUMN_ID} = ?",
            arrayOf(idUsuario.toString())
        )

        db.close()
        return filasEliminadas > 0
    }

    // 3. Obtener todas las listas con información del usuario
    data class ListaConUsuario(
        val lista: ListaTareas,
        val usuarioNombre: String,
        val usuarioEmail: String,
        val totalTareas: Int,
        val tareasCompletadas: Int
    )

    fun obtenerTodasListasConUsuarios(): List<ListaConUsuario> {
        val listasConUsuarios = mutableListOf<ListaConUsuario>()
        val db = dbHelper.readableDatabase

        // Consulta JOIN entre listas y usuarios
        val query = """
        SELECT 
            l.*, 
            u.${SQLiteHelper.COLUMN_NOMBRE} as usuario_nombre,
            u.${SQLiteHelper.COLUMN_EMAIL} as usuario_email,
            (SELECT COUNT(*) FROM ${SQLiteHelper.TABLE_TAREAS} t WHERE t.${SQLiteHelper.COLUMN_ID_LISTA} = l.${SQLiteHelper.COLUMN_ID}) as total_tareas,
            (SELECT COUNT(*) FROM ${SQLiteHelper.TABLE_TAREAS} t WHERE t.${SQLiteHelper.COLUMN_ID_LISTA} = l.${SQLiteHelper.COLUMN_ID} AND t.${SQLiteHelper.COLUMN_COMPLETADA} = 1) as tareas_completadas
        FROM ${SQLiteHelper.TABLE_LISTAS} l
        LEFT JOIN ${SQLiteHelper.TABLE_USUARIOS} u ON l.${SQLiteHelper.COLUMN_ID_USUARIO} = u.${SQLiteHelper.COLUMN_ID}
        ORDER BY l.${SQLiteHelper.COLUMN_ID} DESC
    """

        val cursor = db.rawQuery(query, null)

        if (cursor.moveToFirst()) {
            do {
                val lista = ListaTareas(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_ID)),
                    nombre = cursor.getString(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_NOMBRE)),
                    descripcion = cursor.getString(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_DESCRIPCION))
                )

                val listaConUsuario = ListaConUsuario(
                    lista = lista,
                    usuarioNombre = cursor.getString(cursor.getColumnIndexOrThrow("usuario_nombre")),
                    usuarioEmail = cursor.getString(cursor.getColumnIndexOrThrow("usuario_email")),
                    totalTareas = cursor.getInt(cursor.getColumnIndexOrThrow("total_tareas")),
                    tareasCompletadas = cursor.getInt(cursor.getColumnIndexOrThrow("tareas_completadas"))
                )

                listasConUsuarios.add(listaConUsuario)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return listasConUsuarios
    }

    // 4. Estadísticas del sistema
    data class EstadisticasSistema(
        val totalUsuarios: Int,
        val totalListas: Int,
        val totalTareas: Int,
        val tareasCompletadas: Int,
        val usuarioMasActivo: String?,
        val listaMasGrande: String?
    )

    fun obtenerEstadisticasSistema(): EstadisticasSistema {
        val db = dbHelper.readableDatabase

        // Total usuarios
        val cursorUsuarios = db.rawQuery("SELECT COUNT(*) FROM ${SQLiteHelper.TABLE_USUARIOS}", null)
        val totalUsuarios = if (cursorUsuarios.moveToFirst()) cursorUsuarios.getInt(0) else 0
        cursorUsuarios.close()

        // Total listas
        val cursorListas = db.rawQuery("SELECT COUNT(*) FROM ${SQLiteHelper.TABLE_LISTAS}", null)
        val totalListas = if (cursorListas.moveToFirst()) cursorListas.getInt(0) else 0
        cursorListas.close()

        // Total tareas y completadas
        val cursorTareas = db.rawQuery(
            "SELECT COUNT(*), SUM(${SQLiteHelper.COLUMN_COMPLETADA}) FROM ${SQLiteHelper.TABLE_TAREAS}",
            null
        )
        val totalTareas = if (cursorTareas.moveToFirst()) cursorTareas.getInt(0) else 0
        val tareasCompletadas = if (cursorTareas.moveToFirst()) cursorTareas.getInt(1) else 0
        cursorTareas.close()

        // Usuario más activo (con más listas)
        val queryUsuarioActivo = """
        SELECT u.${SQLiteHelper.COLUMN_NOMBRE}, COUNT(l.${SQLiteHelper.COLUMN_ID}) as num_listas
        FROM ${SQLiteHelper.TABLE_USUARIOS} u
        LEFT JOIN ${SQLiteHelper.TABLE_LISTAS} l ON u.${SQLiteHelper.COLUMN_ID} = l.${SQLiteHelper.COLUMN_ID_USUARIO}
        GROUP BY u.${SQLiteHelper.COLUMN_ID}
        ORDER BY num_listas DESC
        LIMIT 1
    """
        val cursorUsuario = db.rawQuery(queryUsuarioActivo, null)
        val usuarioMasActivo = if (cursorUsuario.moveToFirst()) cursorUsuario.getString(0) else null
        cursorUsuario.close()

        // Lista más grande (con más tareas)
        val queryListaGrande = """
        SELECT l.${SQLiteHelper.COLUMN_NOMBRE}, COUNT(t.${SQLiteHelper.COLUMN_ID}) as num_tareas
        FROM ${SQLiteHelper.TABLE_LISTAS} l
        LEFT JOIN ${SQLiteHelper.TABLE_TAREAS} t ON l.${SQLiteHelper.COLUMN_ID} = t.${SQLiteHelper.COLUMN_ID_LISTA}
        GROUP BY l.${SQLiteHelper.COLUMN_ID}
        ORDER BY num_tareas DESC
        LIMIT 1
    """
        val cursorLista = db.rawQuery(queryListaGrande, null)
        val listaMasGrande = if (cursorLista.moveToFirst()) cursorLista.getString(0) else null
        cursorLista.close()

        return EstadisticasSistema(
            totalUsuarios = totalUsuarios,
            totalListas = totalListas,
            totalTareas = totalTareas,
            tareasCompletadas = tareasCompletadas,
            usuarioMasActivo = usuarioMasActivo,
            listaMasGrande = listaMasGrande
        )
    }


    fun obtenerUsuarioPorId(id: Int): Usuario? {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM ${SQLiteHelper.TABLE_USUARIOS} WHERE ${SQLiteHelper.COLUMN_ID} = ?",
            arrayOf(id.toString())
        )

        return if (cursor.moveToFirst()) {
            Usuario(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_ID)),
                nombre = cursor.getString(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_NOMBRE)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_EMAIL)),
                password = cursor.getString(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_PASSWORD)),
                rol = cursor.getString(cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_ROL))
            )
        } else {
            null
        }.also { cursor.close() }
    }


    fun obtenerTareaPorId(id: Int): Tarea? {
        val db = dbHelper.readableDatabase

        val query = """
        SELECT * FROM ${SQLiteHelper.TABLE_TAREAS} 
        WHERE ${SQLiteHelper.COLUMN_ID} = ?
    """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(id.toString()))

        return if (cursor.moveToFirst()) {
            // Obtener índices de columnas
            val idIndex = cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_ID)
            val idListaIndex = cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_ID_LISTA)
            val tituloIndex = cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_TITULO)
            val descripcionIndex = cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_DESCRIPCION)
            val completadaIndex = cursor.getColumnIndexOrThrow(SQLiteHelper.COLUMN_COMPLETADA)
            val fechaVencimientoIndex = cursor.getColumnIndex(SQLiteHelper.COLUMN_FECHA_VENCIMIENTO)

            // Obtener valores
            val tareaId = cursor.getInt(idIndex)
            val idLista = cursor.getInt(idListaIndex)
            val titulo = cursor.getString(tituloIndex)
            val descripcion = cursor.getString(descripcionIndex)
            val completada = cursor.getInt(completadaIndex) == 1

            // Manejar fecha de vencimiento (puede ser null)
            val fechaVencimiento = if (fechaVencimientoIndex != -1 && !cursor.isNull(fechaVencimientoIndex)) {
                cursor.getLong(fechaVencimientoIndex)
            } else {
                null
            }

            // Crear y retornar el objeto Tarea
            Tarea(
                id = tareaId,
                idLista = idLista,
                titulo = titulo,
                descripcion = descripcion,
                completada = completada,
                fechaVencimiento = fechaVencimiento
            )
        } else {
            null
        }.also {
            cursor.close()
        }
    }

}