package com.example.testevenda.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteException
import android.util.Log
import com.example.testevenda.database.AppDatabase
import com.example.testevenda.models.Produto

private const val TAG = "ProdutoDao"

class ProdutoDao(private val appDatabase: AppDatabase) {

    fun salvarProduto(produto: Produto): Long {
        val db = appDatabase.writableDatabase
        return try {
            db.beginTransaction()
            val values = ContentValues().apply {
                put("nome", produto.nome)
                put("estoque", produto.estoque)
                put("preco", produto.preco)

            }
            val id = db.insert("tb_produtos", null, values)
            db.setTransactionSuccessful()
            id
        } catch (e: SQLiteException) {
            Log.e("ProdutoDao", "salvarProduto  ${e.message}", e)
            -1
        } finally {
            db.endTransaction()
            //db.close()
        }
    }

    fun atualizarProduto(produto: Produto) {
        val db = appDatabase.writableDatabase
        db.beginTransaction()
        try{
            val values = ContentValues().apply {
                put("nome", produto.nome)
                put("estoque", produto.estoque)
                put("preco", produto.preco)
            }
            val rowsAffected = db.update("TB_PRODUTOS", values, "ID = ?", arrayOf(produto.id.toString()))
            if (rowsAffected > 0) {
                db.setTransactionSuccessful()
            } else {
                Log.w(TAG, "No rows updated for ID_GP = ${produto.id}")
            }
        } catch (e: SQLiteException) {
            Log.e("ProdutoDao", "atualizarProduto: ${e.message}", e)
        } finally {
            db.endTransaction()
        }
    }

    fun getProdutoPorId(id: Int): Produto? {
        val db = appDatabase.readableDatabase
        return try {
            db.query(
                "TB_PRODUTOS",
                null,
                "ID = ?",
                arrayOf(id.toString()),
                null,
                null,
                null
            ).use { cursor ->
                if (cursor.moveToFirst()) {
                    Produto(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow("ID")),
                        nome = cursor.getString(cursor.getColumnIndexOrThrow("NOME")),
                        estoque = cursor.getDouble(cursor.getColumnIndexOrThrow("ESTOQUE")),
                        preco = cursor.getDouble(cursor.getColumnIndexOrThrow("PRECO"))
                    )
                } else {
                    Log.i(TAG, "getProdutoPorId: não encotrado")
                    null
                }
            }
        } catch (e: SQLiteException) {
            Log.e("ProdutoDao", "getProdutoPorId: ${e.message}", e)
            null
        } finally {
            db.close()
        }
    }

    fun listaDeProduto() : List<Produto> {
        val listarProduto = mutableListOf<Produto>()
        val db = appDatabase.readableDatabase
        try {
            val cursor = db.query(
                "TB_PRODUTOS",
                null,
                null,
                null,
                null,
                null,
                "NOME"
            )
            cursor.use {
                while (cursor.moveToNext()) {
                    val produto = Produto(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow("ID")),
                        nome = cursor.getString(cursor.getColumnIndexOrThrow("NOME")),
                        estoque = cursor.getDouble(cursor.getColumnIndexOrThrow("ESTOQUE")),
                        preco = cursor.getDouble(cursor.getColumnIndexOrThrow("PRECO"))
                    )
                    listarProduto.add(produto)
                }
            }
        } catch (e: SQLiteException) {
            Log.e("ProdutoDao", "Erro ao listar produto: ${e.message}", e)
        } finally {
            db.close()
        }
        return listarProduto
    }

    /*fun baixarEstoque(id: Int?, quantidade: Double){
        //val produto = getProdutoPorId(id!!)
        //val baixar = produto!!.estoque - quantidade
        //produto.copy(estoque = baixar)

        val produto = getProdutoPorId(id!!)
        val novoProduto = produto!!.copy(estoque = produto.estoque - quantidade)
        atualizarProduto(novoProduto)


        Log.i(TAG, "baixarEstoque: $produto")
        Log.i(TAG, "baixarEstoque: $quantidade")
        //atualizarProduto(produto)
    }*/

    fun baixarEstoque(produtoId: Int?, quantidade: Double) {
        val produto = getProdutoPorId(produtoId!!)

        if (produto != null) {
            val novoEstoque = produto.estoque - quantidade

            if (novoEstoque < 0) {
                Log.w(TAG, "Estoque insuficiente para o produto ID $produtoId. Estoque atual: ${produto.estoque}, solicitado: $quantidade")
                // Aqui você pode decidir se quer lançar um erro, ignorar ou ajustar
                return
            }

            val produtoAtualizado = produto.copy(estoque = novoEstoque)
            atualizarProduto(produtoAtualizado)
            Log.i(TAG, "Estoque atualizado para o produto ID $produtoId. Novo estoque: $novoEstoque")
        } else {
            Log.e(TAG, "Produto com ID $produtoId não encontrado.")
        }
    }
}
