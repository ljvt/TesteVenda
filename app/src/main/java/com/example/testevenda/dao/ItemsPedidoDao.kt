package com.example.testevenda.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteException
import android.util.Log
import com.example.testevenda.database.AppDatabase
import com.example.testevenda.models.Cliente
import com.example.testevenda.models.ItemsPedido
import com.example.testevenda.models.Pedido
import com.example.testevenda.models.Produto

private const val TAG = "ItemsPedidoDao"

class ItemsPedidoDao(private val appDatabase: AppDatabase) {
    /*
    INSERT INTO TB_PEDIDO (cliente_id, data, pagamento_id, prazo_id, total)
VALUES (1, '2025-05-15T16:28:50.304', 1, 1, ROUND(total, 2));
sql para aredondamento do total do valor do pedido ficar com duas casa decimais
     */

    fun salvarItemsPedido(
        vendaId: Long,
        clienteId: Int,
        produto: List<Produto>,
        quantidade: Double
    ): Long {
        //fun salvarItemsPedido(vendaId: Long, clienteId: Int): Long {
        val db = appDatabase.writableDatabase
        return try {
            db.beginTransaction()
            val values = ContentValues().apply {
                put("PEDIDO_ID", vendaId)
                put("CLIENTE_ID", clienteId)
                produto.forEach {
                    put("PRODUTO_ID", it.id)
                    put("QUANTIDADE", quantidade)
                    put("PRECO_UNITARIO", it.preco)
                }
            }
            val id = db.insert("TB_ITEMS_PEDIDO", null, values)
            db.setTransactionSuccessful()
            id
        } catch (e: SQLiteException) {
            Log.e("ClienteDao", "Erro ao salvar itemPedidoDao: ${e.message}", e)
            -1
        } finally {
            db.endTransaction()
        }
    }

    fun salvarItemsPedido2(
        pedido: Pedido,
        cliente: Cliente,
        produtos: List<Produto>,
        quantidade: Double
    ): List<Long> {
        val db = appDatabase.writableDatabase
        val ids = mutableListOf<Long>()
        try {
            db.beginTransaction()
            for (produto in produtos) {
                val values = ContentValues().apply {
                    put("PEDIDO_ID", pedido.id)
                    put("CLIENTE_ID", cliente.id)
                    put("PRODUTO_ID", produto.id)
                    put("QUANTIDADE", quantidade)
                    put("PRECO_UNITARIO", produto.preco)
                }
                val id = db.insert("TB_ITEMS_PEDIDO", null, values)
                if (id != -1L) {
                    ids.add(id)
                } else {
                    throw SQLiteException("Erro ao inserir item com produto ID ${produto.id}")
                }
            }
            db.setTransactionSuccessful()
        } catch (e: SQLiteException) {
            Log.e("ClienteDao", "Erro ao salvar itemPedidoDao: ${e.message}", e)
            // Em caso de erro, não adicionamos IDs para refletir que a operação falhou
            ids.clear()
        } finally {
            db.endTransaction()
        }
        return ids
    }

    fun salvarItemsPedido3(
        pedido: Int,
        cliente: Int,
        produto: Produto,
        quantidade: Double,
        preco: Double,
        total: Double
    ): List<Long> {
        val db = appDatabase.writableDatabase
        val ids = mutableListOf<Long>()
        try {
            db.beginTransaction()
            val values = ContentValues().apply {
                put("PEDIDO_ID", pedido)
                put("CLIENTE_ID", cliente)
                put("PRODUTO_ID", produto.id)
                put("QUANTIDADE", quantidade)
                put("PRECO_UNITARIO", preco)
                put("TOTAL", total)
            }
            val id = db.insert("TB_ITEMS_PEDIDO", null, values)
            if (id != -1L) {
                ids.add(id)
            } else {
                throw SQLiteException("Erro ao inserir item com produto ID ${produto.id}")
            }

            db.setTransactionSuccessful()
        } catch (e: SQLiteException) {
            Log.e("ClienteDao", "Erro ao salvar itemPedidoDao: ${e.message}", e)
            // Em caso de erro, não adicionamos IDs para refletir que a operação falhou
            ids.clear()
        } finally {
            db.endTransaction()
        }
        return ids
    }

    fun getItemsPedidoPorId(id: Int): List<ItemsPedido> {
        val listarItemsPedido = mutableListOf<ItemsPedido>()
        val db = appDatabase.readableDatabase
        try {
            val cursor = db.query(
                "TB_ITEMS_PEDIDO",
                null,
                "PEDIDO_ID = ?",
                arrayOf(id.toString()), null, null, null, null
            )

            cursor.use {
                while (cursor.moveToNext()){
                    val itemsPedido = ItemsPedido(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow("ID")),
                        pedidoId = cursor.getInt(cursor.getColumnIndexOrThrow("PEDIDO_ID")),
                        clienteId = cursor.getInt(cursor.getColumnIndexOrThrow("CLIENTE_ID")),
                        produtoId = ProdutoDao(appDatabase).getProdutoPorId(cursor.getInt(cursor.getColumnIndexOrThrow("PRODUTO_ID")))!!,
                        quantidade = cursor.getDouble(cursor.getColumnIndexOrThrow("QUANTIDADE")),
                        precoUnitario = cursor.getDouble(cursor.getColumnIndexOrThrow("PRECO_UNITARIO")),
                        total = cursor.getDouble(cursor.getColumnIndexOrThrow("TOTAL"))
                    )
                    listarItemsPedido.add(itemsPedido)
                }
            }
        } catch (e: SQLiteException) {
            Log.i(TAG, "getItemsPedidoPorId: ${e.message}")
        } finally {
            db.close()
        }
        return listarItemsPedido
    }


    /*// Inserir um item de pedido
    private fun inserirItemPedido(pedidoId: Long, item: ItemsPedido) {
        val db = appDatabase.writableDatabase
        val values = ContentValues().apply {
            put("PEDIDO_ID", pedidoId)
            put("PRODUTO_ID", item.produto.id)
            put("QUANTIDADE", item.quantidade)
            put("PRECO", item.preco)
        }

        db.insert("TB_ITENS_PEDIDOS", null, values)
    }

    // Buscar um pedido pelo ID
    fun buscarPedido(id: Long): Pedido? {
        val db = appDatabase.readableDatabase
        val cursor = db.query(
            "TB_PEDIDOS",
            null,
            "ID = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        )

        return if (cursor.moveToFirst()) {
            val clienteId = cursor.getInt(cursor.getColumnIndexOrThrow("CLIENTE_ID"))
            val data = cursor.getString(cursor.getColumnIndexOrThrow("DATA"))
            val pagamento = cursor.getString(cursor.getColumnIndexOrThrow("PAGAMENTO"))
            val prazo = cursor.getString(cursor.getColumnIndexOrThrow("PRAZO"))
            val total = cursor.getDouble(cursor.getColumnIndexOrThrow("TOTAL"))

            val itens = buscarItensPedido(id)

            //Pedido(id.toInt(), Cliente(clienteId), data, Pagamento.valueOf(pagamento), Prazo.valueOf(prazo), total, itens)
            Pedido(id.toInt(), Cliente(clienteId, ""), data, Pagamento(0, ""), Prazo(0,""), total)
        } else {
            null
        }.also {
            cursor.close()
        }
    }

    // Buscar itens de um pedido
    private fun buscarItensPedido(pedidoId: Long): List<ItemsPedido> {
        val itens = mutableListOf<ItemsPedido>()
        val db = appDatabase.readableDatabase
        val cursor = db.query(
            "TB_ITENS_PEDIDOS",
            null,
            "PEDIDO_ID = ?",
            arrayOf(pedidoId.toString()),
            null,
            null,
            null
        )

        while (cursor.moveToNext()) {
            val produtoId = cursor.getInt(cursor.getColumnIndexOrThrow("PRODUTO_ID"))
            val quantidade = cursor.getDouble(cursor.getColumnIndexOrThrow("QUANTIDADE"))
            val preco = cursor.getDouble(cursor.getColumnIndexOrThrow("PRECO"))

            // Assumindo que você tem uma forma de buscar o produto pelo ID
            val produto = buscarProdutoPorId(produtoId)
            itens.add(ItemsPedido(0, 1,1, produto, quantidade, preco))
        }

        cursor.close()
        return itens
    }

    private fun buscarItensPedido2(pedidoId: Long): List<ItemsPedido> {
        val itens = mutableListOf<ItemsPedido>()
        val db = appDatabase.readableDatabase
        val cursor = db.query(
            "TB_ITENS_PEDIDOS",
            null,
            "VENDA_ID = ?",
            arrayOf(pedidoId.toString()),
            null,
            null,
            null
        )

        while (cursor.moveToNext()) {
            val produtoId = cursor.getInt(cursor.getColumnIndexOrThrow("PRODUTO_ID"))
            val quantidade = cursor.getDouble(cursor.getColumnIndexOrThrow("QUANTIDADE"))
            val preco = cursor.getDouble(cursor.getColumnIndexOrThrow("PRECO"))

            // Assumindo que você tem uma forma de buscar o produto pelo ID
            val produto = buscarProdutoPorId(produtoId)
            itens.add(ItemsPedido(0, 1,1, produto, quantidade, preco))
        }

        cursor.close()
        return itens
    }

    // Atualizar um pedido
    fun atualizarPedido(pedido: Pedido): Int {
        val db = appDatabase.writableDatabase
        val values = ContentValues().apply {
            put("CLIENTE_ID", pedido.cliente.id)
            put("DATA", pedido.data)
            put("PAGAMENTO", pedido.pagamento.toString())
            put("PRAZO", pedido.prazo.toString())
            put("TOTAL", pedido.total)
        }

        return db.update(
            "TB_PEDIDOS",
            values,
            "ID = ?",
            arrayOf(pedido.id.toString())
        )
    }

    // Deletar um pedido
    fun deletarPedido(id: Long): Int {
        val db = appDatabase.writableDatabase
        // Primeiro, deletar os itens do pedido
        db.delete("TB_ITENS_PEDIDOS", "PEDIDO_ID = ?", arrayOf(id.toString()))

        // Depois, deletar o pedido
        return db.delete("TB_PEDIDOS", "ID = ?", arrayOf(id.toString()))
    }

    // Função auxiliar para buscar um produto pelo ID
    private fun buscarProdutoPorId(id: Int): Produto {
        // Implementar a lógica para buscar um produto no banco de dados
        // Exemplo simples (você precisa adaptar para seu caso específico)
        return Produto(id, "Nome do Produto", 0.0, 0.0)
    }*/
}
