package database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class SQLiteHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "tareas.db"
        private const val DATABASE_VERSION = 3  // Incrementamos la versión
        const val TABLE_USUARIOS = "usuarios"
        const val TABLE_LISTAS = "listas_tareas"
        const val TABLE_TAREAS = "tareas"

        const val COLUMN_ID = "id"
        const val COLUMN_NOMBRE = "nombre"
        const val COLUMN_DESCRIPCION = "descripcion"
        const val COLUMN_COMPLETADA = "completada"
        const val COLUMN_ID_LISTA = "id_lista"
        const val COLUMN_TITULO = "titulo"
        const val COLUMN_FECHA_VENCIMIENTO = "fecha_vencimiento"

        // Nuevas columnas para usuarios
        const val COLUMN_EMAIL = "email"
        const val COLUMN_PASSWORD = "password"
        const val COLUMN_ROL = "rol"
        const val COLUMN_ID_USUARIO = "id_usuario"
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Tabla de usuarios
        val createUsuariosTable = """
            CREATE TABLE $TABLE_USUARIOS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NOMBRE TEXT NOT NULL,
                $COLUMN_EMAIL TEXT UNIQUE NOT NULL,
                $COLUMN_PASSWORD TEXT NOT NULL,
                $COLUMN_ROL TEXT DEFAULT 'normal'
            )
        """.trimIndent()

        // Tabla de listas (ahora con dueño)
        val createListasTable = """
            CREATE TABLE $TABLE_LISTAS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NOMBRE TEXT NOT NULL,
                $COLUMN_DESCRIPCION TEXT,
                $COLUMN_ID_USUARIO INTEGER,
                FOREIGN KEY($COLUMN_ID_USUARIO) REFERENCES $TABLE_USUARIOS($COLUMN_ID)
            )
        """.trimIndent()

        // Tabla de tareas
        val createTareasTable = """
            CREATE TABLE $TABLE_TAREAS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_TITULO TEXT NOT NULL,
                $COLUMN_DESCRIPCION TEXT,
                $COLUMN_COMPLETADA INTEGER DEFAULT 0,
                $COLUMN_ID_LISTA INTEGER,
                $COLUMN_FECHA_VENCIMIENTO INTEGER,
                FOREIGN KEY($COLUMN_ID_LISTA) REFERENCES $TABLE_LISTAS($COLUMN_ID)
            )
        """.trimIndent()

        db.execSQL(createUsuariosTable)
        db.execSQL(createListasTable)
        db.execSQL(createTareasTable)

        // Insertar usuario admin por defecto
        val adminUser = """
            INSERT INTO $TABLE_USUARIOS ($COLUMN_NOMBRE, $COLUMN_EMAIL, $COLUMN_PASSWORD, $COLUMN_ROL) 
            VALUES ('Administrador', 'admin@admin.com', 'admin123', 'admin')
        """.trimIndent()
        db.execSQL(adminUser)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        when (oldVersion) {
            2 -> {
                // Migración de versión 2 a 3
                db.execSQL("DROP TABLE IF EXISTS $TABLE_USUARIOS")
                db.execSQL("DROP TABLE IF EXISTS $TABLE_TAREAS")
                db.execSQL("DROP TABLE IF EXISTS $TABLE_LISTAS")
                onCreate(db)
            }
            else -> {
                db.execSQL("DROP TABLE IF EXISTS $TABLE_TAREAS")
                db.execSQL("DROP TABLE IF EXISTS $TABLE_LISTAS")
                db.execSQL("DROP TABLE IF EXISTS $TABLE_USUARIOS")
                onCreate(db)
            }
        }
    }
}