package com.example.testevenda.models

import java.io.Serializable

data class ItemsPedido(
    val id: Int?,
    val pedidoId: Int,
    val clienteId: Int,
    val produtoId: Produto,   // Produto vendido
    val quantidade: Double,    // Quantidade do produto
    val precoUnitario: Double,
    val total: Double
): Serializable {
    override fun toString(): String {
        return "ItemsPedido(id=$id, pedidoId=$pedidoId, clienteId=$clienteId, produtoId=$produtoId, quantidade=$quantidade, precoUnitario=$precoUnitario, total=$total)"
    }
}



/*
data class ItemsPedido(
    val id: Int?,
    val vendaId: Int,
    val clienteId: Int,
    val produto: Produto,   // Produto vendido
    val quantidade: Double,    // Quantidade do produto
    val preco: Double
): Serializable {
    // Calcula o valor total do item (quantidade * preço unitário)
    fun valorTotal(): Double {
        return quantidade * preco
    }
}*/
