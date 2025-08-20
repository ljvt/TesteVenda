package com.example.testevenda.dao

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteException
import android.util.Log
import com.example.testevenda.database.AppDatabase
import com.example.testevenda.models.Cliente
import com.example.testevenda.models.Prazo

private const val TAG = "ClienteDao"

class ClienteDao(private val appDatabase: AppDatabase) {

    fun salvarCliente(cliente: Cliente): Long {
        val db = appDatabase.writableDatabase
        return try {
            db.beginTransaction()
            val values = ContentValues().apply {
                put("NOME", cliente.nome)
            }
            val id = db.insert("TB_CLIENTES", null, values)
            db.setTransactionSuccessful()
            id
        } catch (e: SQLiteException) {
            Log.e("ClienteDao", "Erro ao salvar cliente: ${e.message}", e)
            -1
        } finally {
            db.endTransaction()
        }
    }

    fun atualizarCliente(cliente: Cliente): Boolean {
        val db = appDatabase.writableDatabase
        val values = ContentValues().apply {
            put("nome", cliente.nome)
            // Adicione outros campos que precisam ser atualizados
        }

        return try {
            // Atualiza o cliente com base no ID
            val rowsAffected = db.update(
                "TB_CLIENTES", // Nome da tabela
                values,        // Valores a serem atualizados
                "ID = ?",       // Condição para encontrar o cliente
                arrayOf(cliente.id.toString()) // Argumento da condição
            )

            rowsAffected > 0 // Retorna verdadeiro se pelo menos uma linha foi afetada
        } catch (e: SQLiteException) {
            Log.e("ClienteDao", "Erro ao atualizar cliente: ${e.message}", e)
            false
        } finally {
            db.close()
        }
    }

    fun listarClientes(): List<Cliente> {
        val listarCliente = mutableListOf<Cliente>()
        val db = appDatabase.readableDatabase
        try {
            val cursor = db.query(
                "TB_CLIENTES",
                null,
                null,
                null,
                null,
                null,
                "NOME"
            )
            cursor.use {
                while (cursor.moveToNext()) {
                    val cliente = Cliente(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow("ID")),
                        nome = cursor.getString(cursor.getColumnIndexOrThrow("NOME"))
                    )
                    listarCliente.add(cliente)
                }
            }
        } catch (e: SQLiteException) {
            Log.e("ClienteDao", "Erro ao listar clientes: ${e.message}", e)
        } finally {
            db.close()
        }
        return listarCliente
    }

    fun clientePorId(id: Int): Cliente? {
        val db = appDatabase.readableDatabase
        return try {
            db.query("TB_CLIENTES", null, "ID = ?", arrayOf(id.toString()), null, null, null, null)
                .use { cursor ->
                    if (cursor.moveToFirst()) {
                        Cliente(
                            id = cursor.getInt(cursor.getColumnIndexOrThrow("ID")),
                            nome = cursor.getString(cursor.getColumnIndexOrThrow("NOME"))
                        )
                    } else {
                        null
                    }
                }
        } catch (e: SQLiteException) {
            Log.e("ClienteDao", "Erro ao listar clientes: ${e.message}", e)
            null
        } finally {
            db.close()
        }
    }

    /*
    fun getClientesPagingSource(): PagingSource<Int, Cliente> {
        return object : PagingSource<Int, Cliente>() {
            override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Cliente> {
                val page = params.key ?: 0
                val pageSize = params.loadSize

                return try {
                    val cursor = db?.query(
                        "tb_clientes",
                        null,
                        null,
                        null,
                        null,
                        null,
                        "nome",
                        "${page * pageSize}, $pageSize"
                    )

                    val clientes = mutableListOf<Cliente>()
                    cursor.use {
                        if (cursor != null) {
                            while (cursor.moveToNext()) {
                                val cliente = Cliente(
                                    id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                                    nome = cursor.getString(cursor.getColumnIndexOrThrow("nome"))
                                )
                                clientes.add(cliente)
                            }
                        }
                    }

                    val nextPage = if (clientes.size < pageSize) null else page + 1

                    LoadResult.Page(
                        data = clientes,
                        prevKey = null,
                        nextKey = nextPage
                    )
                } catch (e: Exception) {
                    LoadResult.Error(e)
                }
            }

            override fun getRefreshKey(state: PagingState<Int, Cliente>): Int? {
                // Paginação pode ser baseada em índices ou outros critérios
                return null
            }
        }
    }*/
}
