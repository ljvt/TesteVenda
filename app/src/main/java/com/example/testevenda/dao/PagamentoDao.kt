package com.example.testevenda.dao

import android.database.Cursor
import android.database.sqlite.SQLiteException
import android.util.Log
import com.example.testevenda.database.AppDatabase
import com.example.testevenda.models.Pagamento

class PagamentoDao(private val appDatabase: AppDatabase) {

    fun listaPagamento(): List<Pagamento> {
        val listaPagamento = mutableListOf<Pagamento>()
        val db = appDatabase.readableDatabase
        try {
            db.query("TB_PAGAMENTOS", null, null, null, null, null, "id").use { cursor ->
                while (cursor.moveToNext()) {
                    val pagamento = Pagamento(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow("ID")),
                        nome = cursor.getString(cursor.getColumnIndexOrThrow("NOME"))
                    )
                    listaPagamento.add(pagamento)
                }
            }
        } catch (e: SQLiteException) {
            Log.e("PagamentoDao", "Erro ao listar pagamento: ${e.message}", e)
        } finally {
            db.close()
        }
        return listaPagamento
    }

    fun pagamentoPorId(id: Int): Pagamento? {
        val db = appDatabase.readableDatabase
        val query = "SELECT ID, NOME FROM TB_PAGAMENTOS WHERE ID = ?"
        var cursor: Cursor? = null

        return try {
            cursor = db.rawQuery(query, arrayOf(id.toString()))
            if (cursor.moveToFirst()) {
                val pagamento = Pagamento(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("ID")),
                    nome = cursor.getString(cursor.getColumnIndexOrThrow("NOME"))
                )
                pagamento
            } else {
                null // Nenhum pagamento encontrado
            }
        } catch (e: SQLiteException) {
            Log.e("PagamentoDao", "Erro ao listar pagamento: ${e.message}", e)
            null // Retorna null em caso de erro
        } finally {
            cursor?.close() // Fechar o cursor se não for null
            db.close() // Fechar o banco de dados
        }
    }
}