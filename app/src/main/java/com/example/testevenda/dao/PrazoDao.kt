package com.example.testevenda.dao

import android.database.Cursor
import android.database.sqlite.SQLiteException
import android.util.Log
import com.example.testevenda.database.AppDatabase
import com.example.testevenda.models.Prazo

class PrazoDao(private val appDatabase: AppDatabase) {

    fun listaPrazo(): List<Prazo> {
        val listaPrazo = mutableListOf<Prazo>()
        val db = appDatabase.readableDatabase
        try {
            db.query("TB_PRAZOS", null, null, null, null, null, "nome").use { cursor ->
                while (cursor.moveToNext()) {
                    val prazo = Prazo(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow("ID")),
                        nome = cursor.getString(cursor.getColumnIndexOrThrow("NOME"))
                    )
                    listaPrazo.add(prazo)
                }
            }
        } catch (e: SQLiteException) {
            Log.e("PrazoDao", "Erro ao listar prazo: ${e.message}", e)
        } finally {
            db.close()
        }
        return listaPrazo
    }

    fun getPrazoPorId(id: Int): Prazo? {
        val db = appDatabase.readableDatabase
        val query = "SELECT * FROM TB_PRAZOS WHERE ID = ?"
        var cursor: Cursor? = null
        return try {
            cursor = db.rawQuery(query, arrayOf(id.toString()))
            if(cursor.moveToFirst()){
                var prazo = Prazo(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("ID")),
                    nome = cursor.getString(cursor.getColumnIndexOrThrow("NOME"))
                )
                prazo
            } else {
                null
            }
        } catch (e: SQLiteException) {
            Log.e("PRAZODAO", "Error prazo por id: ${e.message}", e)
            null // Return null in case of error
        } finally {
            cursor?.close()
            db.close()
        }
    }

    fun getPrazo2(id: Int): Prazo? {
        val db = appDatabase.readableDatabase
        return try {
            db.query("TB_PRAZOS", null, "ID = ?", arrayOf(id.toString()), null, null, null, null)
                .use { cursor ->
                    if (cursor.moveToFirst()) {
                        Prazo(
                            id = cursor.getInt(cursor.getColumnIndexOrThrow("ID")),
                            nome = cursor.getString(cursor.getColumnIndexOrThrow("NOME"))
                        )
                    } else {
                        Prazo(
                            id = 0,
                            nome = ""
                        ) // Nenhum prazo encontrado
                    }
                }
        } catch (e: SQLiteException) {
            Log.e("PRAZODAO", "Error prazo por id: ${e.message}", e)
            null // Return null in case of error
        } finally {
            db.close()
        }
    }
}