package com.example.carlos_dipiazza_herpm1305_15.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.carlos_dipiazza_herpm1305_15.model.Infraccion

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABLE_INFRACCIONES (
                $COL_FOLIO INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_RUT TEXT NOT NULL,
                $COL_LOCAL TEXT NOT NULL,
                $COL_DIRECCION TEXT NOT NULL,
                $COL_INFRACCION TEXT NOT NULL,
                $COL_CREATED_AT INTEGER NOT NULL
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // No usar DROP TABLE: las migraciones futuras deben ser incrementales
        // y conservar los registros existentes.
        if (oldVersion < 2) {
            // Versión 2 no modifica el esquema. Mantener este bloque como
            // punto de partida para futuras migraciones versionadas.
        }
    }

    fun insertar(item: Infraccion): Long {
        val values = ContentValues().apply {
            put(COL_RUT, item.rutInspector)
            put(COL_LOCAL, item.local)
            put(COL_DIRECCION, item.direccion)
            put(COL_INFRACCION, item.infraccion)
            put(COL_CREATED_AT, item.createdAt)
        }
        return writableDatabase.insertOrThrow(TABLE_INFRACCIONES, null, values)
    }

    fun listar(): List<Infraccion> {
        val result = mutableListOf<Infraccion>()
        readableDatabase.query(TABLE_INFRACCIONES, null, null, null, null, null,
            "$COL_FOLIO DESC").use { cursor ->
            while (cursor.moveToNext()) {
                result += Infraccion(
                    cursor.getLong(cursor.getColumnIndexOrThrow(COL_FOLIO)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_RUT)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCAL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_DIRECCION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_INFRACCION)),
                    cursor.getLong(cursor.getColumnIndexOrThrow(COL_CREATED_AT))
                )
            }
        }
        return result
    }

    fun actualizar(item: Infraccion): Int {
        val values = ContentValues().apply {
            put(COL_RUT, item.rutInspector)
            put(COL_LOCAL, item.local)
            put(COL_DIRECCION, item.direccion)
            put(COL_INFRACCION, item.infraccion)
        }
        return writableDatabase.update(TABLE_INFRACCIONES, values,
            "$COL_FOLIO = ?", arrayOf(item.folio.toString()))
    }

    fun eliminar(folio: Long): Int =
        writableDatabase.delete(TABLE_INFRACCIONES, "$COL_FOLIO = ?", arrayOf(folio.toString()))

    companion object {
        const val DATABASE_NAME = "pelotillehue.db"
        const val DATABASE_VERSION = 2
        const val TABLE_INFRACCIONES = "infracciones"
        const val COL_FOLIO = "folio"
        const val COL_RUT = "rut_inspector"
        const val COL_LOCAL = "local"
        const val COL_DIRECCION = "direccion"
        const val COL_INFRACCION = "infraccion"
        const val COL_CREATED_AT = "created_at"
    }
}
