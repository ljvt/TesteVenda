package com.example.testevenda.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteException
import android.util.Log
import com.example.testevenda.database.AppDatabase
import com.example.testevenda.models.Cliente
import com.example.testevenda.models.ItemsPedido
import com.example.testevenda.models.Pagamento
import com.example.testevenda.models.Pedido
import com.example.testevenda.models.Prazo

private const val TAG = "PedidoDao"

class PedidoDao(private val appDatabase: AppDatabase) {

    fun salvarPedido(pedido: Pedido): Long {
        val db = appDatabase.writableDatabase
        return try {
            db.beginTransaction()
            val values = ContentValues().apply {
                put("CLIENTE_ID", pedido.cliente.id)
                put("DATA_PEDIDO", pedido.data)
                put("PAGAMENTO_ID", pedido.pagamento.id)
                put("PRAZO_ID", pedido.prazo.id)
                put("VALOR_PEDIDO", pedido.valorPedido)
                put("DESCONTO", pedido.desconto)
                put("VALOR_COM_DESCONTO", pedido.valorComDesconto)
            }
            val id = db.insert("TB_PEDIDOS", null, values)
            db.setTransactionSuccessful()
            id
        } catch (e: SQLiteException) {
            Log.e("ClienteDao", "Erro ao salvar venda: ${e.message}", e)
            0
        } finally {
            db.endTransaction()
            db.close()
        }
    }

    /*fun salvarVenda(venda: Venda): Long {
        appDatabase.writableDatabase.beginTransaction()
        try {
            val values = ContentValues()
            values.put("cliente_id", venda.cliente.id)
            values.put("data", venda.data)
            val id = appDatabase.writableDatabase.insert("tb_venda", null, values)
            appDatabase.writableDatabase.setTransactionSuccessful()
            return id
        } catch (e: SQLiteException) {
            Log.e("Erro ", "salvarProduto " + e.message)
        } finally {
            appDatabase.writableDatabase.endTransaction()
            appDatabase.writableDatabase.close()
        }
        return 0
    }*/

    /*fun buscarPedido(id: Long): Pedido? {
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
            val clienteId = cursor.getLong(cursor.getColumnIndexOrThrow("CLIENTE_ID"))
            val data = cursor.getString(cursor.getColumnIndexOrThrow("DATA"))
            val pagamento = cursor.getInt(cursor.getColumnIndexOrThrow("PAGAMENTO_ID"))
            val prazo = cursor.getInt(cursor.getColumnIndexOrThrow("PRAZO_ID"))
            val total = cursor.getDouble(cursor.getColumnIndexOrThrow("TOTAL"))

            // Buscar itens do pedido
            val itens = buscarItensPedido(id)

            Pedido(
                id.toInt(),
                Cliente(clienteId, *//* outros parâmetros *//*), // Crie o objeto Cliente conforme necessário
                data,
                Pagamento.valueOf(pagamento), // Ajuste conforme seu enum Pagamento
                Prazo.valueOf(prazo), // Ajuste conforme seu enum Prazo
                total,
                itens
            )
        } else {
            null
        }.also {
            cursor.close()
        }
    }*/

    private fun buscarItensPedido(pedidoId: Long): List<ItemsPedido> {
        val db = appDatabase.readableDatabase
        val cursor = db.query(
            "TB_ITEM_VENDAS",
            null,
            "PEDIDO_ID = ?",
            arrayOf(pedidoId.toString()),
            null,
            null,
            null
        )

        val itens = mutableListOf<ItemsPedido>()
        while (cursor.moveToNext()) {
            val produtoId = cursor.getLong(cursor.getColumnIndexOrThrow("PRODUTO_ID"))
            val quantidade = cursor.getDouble(cursor.getColumnIndexOrThrow("QUANTIDADE"))
            val preco = cursor.getDouble(cursor.getColumnIndexOrThrow("PRECO"))

            // Crie o objeto ItemsPedido conforme necessário
            //itens.add(ItemsPedido(/* parâmetros necessários */))
        }
        cursor.close()
        return itens
    }

    fun deletarPedido(id: Long): Boolean {
        val db = appDatabase.writableDatabase
        return try {
            db.beginTransaction()
            db.delete("TB_ITEM_VENDAS", "PEDIDO_ID = ?", arrayOf(id.toString()))
            db.delete("TB_PEDIDO", "ID = ?", arrayOf(id.toString()))
            db.setTransactionSuccessful()
            true
        } catch (e: SQLiteException) {
            Log.e("PedidoDao", "Erro ao deletar pedido: ${e.message}", e)
            false
        } finally {
            db.endTransaction()
        }
    }

    fun listarPedido(): List<Pedido> {
        val listaPedido = mutableListOf<Pedido>()
        val db = appDatabase.readableDatabase
        try {
            val cursor = db.query("TB_PEDIDOS", null, null, null, null, null, null)
            cursor.use {
                while (cursor.moveToNext()) {
                    Log.i(TAG, "listarPedido: ${cursor.getInt(cursor.getColumnIndexOrThrow("ID"))}")
                    val pedido = Pedido(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow("ID")),
                        cliente = ClienteDao(appDatabase).clientePorId(cursor.getInt(cursor.getColumnIndexOrThrow("CLIENTE_ID")))!!,
                        data = cursor.getString(cursor.getColumnIndexOrThrow("DATA_PEDIDO")),
                        pagamento = PagamentoDao(appDatabase).pagamentoPorId(cursor.getInt(cursor.getColumnIndexOrThrow("PAGAMENTO_ID")))!!,
                        prazo = PrazoDao(appDatabase).getPrazoPorId(cursor.getInt(cursor.getColumnIndexOrThrow("PRAZO_ID")))!!,
                        valorPedido = cursor.getDouble(cursor.getColumnIndexOrThrow("VALOR_PEDIDO")),
                        desconto =  cursor.getDouble(cursor.getColumnIndexOrThrow("DESCONTO")),
                        valorComDesconto =  cursor.getDouble(cursor.getColumnIndexOrThrow("VALOR_COM_DESCONTO")),
                    )
                    Log.i(TAG, "listarPedido: $pedido")
                    listaPedido.add(pedido)
                }
            }
        } catch (e: SQLiteException) {
            Log.e("PedidoDao", "Erro ao listar pedido: ${e.message}", e)
        } finally {
            db.close()
        }
        return listaPedido
    }

    fun listarPedido2(): List<Pedido> {
        val listaPedido = mutableListOf<Pedido>()
        val db = appDatabase.readableDatabase

        try {
            db.query("TB_PEDIDOS", null, null, null, null, null, null).use { cursor ->
                val idIndex = cursor.getColumnIndex("ID")
                val dataIndex = cursor.getColumnIndex("DATA")
                val totalIndex = cursor.getColumnIndex("TOTAL")

                while(cursor.moveToNext()){
                    val id = cursor.getInt(idIndex)
                    val cliente = ClienteDao(appDatabase).clientePorId(id.toInt()) ?: continue
                    val pagamento = PagamentoDao(appDatabase).pagamentoPorId(id.toInt()) ?: continue
                    val prazo = PrazoDao(appDatabase).getPrazo2(id.toInt()) ?: continue
                    val data = cursor.getString(dataIndex)
                    val total = cursor.getDouble(totalIndex)

                    val pedido = Pedido(id, cliente, data, pagamento, prazo, total, 0.0, 0.0)
                    Log.i(TAG, "listarPedido: $pedido")
                    listaPedido.add(pedido)

                }
            }
        } catch (e: SQLiteException) {
            Log.e("PedidoDao", "Erro ao listar pedido: ${e.message}", e)
        } finally {
            db.close()
        }
        return listaPedido
    }

    fun listarPedido3(): List<Pedido> {
        val listaPedido = mutableListOf<Pedido>()
        val db = appDatabase.readableDatabase

        val sql = """
        SELECT 
            p.ID AS PedidoID,
            c.NOME AS ClienteNome,
            pr.NOME AS PrazoNome,
            pg.NOME AS PagamentoNome,
            p.DATA AS DataPedido,
            p.TOTAL AS TotalPedido
        FROM TB_PEDIDOS p
        INNER JOIN TB_CLIENTES c ON p.CLIENTE_ID = c.ID
        INNER JOIN TB_PRAZOS pr ON p.PRAZO_ID = pr.ID
        INNER JOIN TB_PAGAMENTOS pg ON p.PAGAMENTO_ID = pg.ID;
    """.trimIndent()

        try {
            db.rawQuery(sql, null).use { cursor ->
                val idIndex = cursor.getColumnIndexOrThrow("PedidoID")
                val clienteIndex = cursor.getColumnIndexOrThrow("ClienteNome")
                val prazoIndex = cursor.getColumnIndexOrThrow("PrazoNome")
                val pagamentoIndex = cursor.getColumnIndexOrThrow("PagamentoNome")
                val dataIndex = cursor.getColumnIndexOrThrow("DataPedido")
                val totalIndex = cursor.getColumnIndexOrThrow("TotalPedido")

                while (cursor.moveToNext()) {
                    val pedido = Pedido(
                        id = cursor.getInt(idIndex),
                        cliente = Cliente(id = 0, nome = cursor.getString(clienteIndex)),
                        prazo = Prazo(id = 0, nome = cursor.getString(prazoIndex)),
                        pagamento = Pagamento(id = 0, nome = cursor.getString(pagamentoIndex)),
                        data = cursor.getString(dataIndex),
                        valorPedido = cursor.getDouble(totalIndex),
                        desconto = 0.0,
                        valorComDesconto = 0.0
                    )
                    listaPedido.add(pedido)
                }
            }
        } catch (e: SQLiteException) {
            Log.e("PedidoDao", "Erro ao listar pedidos: ${e.message}", e)
        } finally {
            db.close()
        }
        return listaPedido
    }
}

