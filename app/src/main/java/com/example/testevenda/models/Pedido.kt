package com.example.testevenda.models

import java.io.Serializable

data class Pedido(
    val id: Int?,
    val cliente: Cliente,
    val data: String,
    val pagamento: Pagamento,
    val prazo: Prazo,
    val valorPedido: Double,
    var desconto: Double,
    var valorComDesconto: Double,
    //val itens: MutableList<ItemsPedido> = mutableListOf() // Lista de itens vendidos
): Serializable {
    // Calcula o valor total da venda somando o total de todos os itens
    /*fun valorTotal(): Double {
        return itens.sumOf { it.valorTotal() }
    }*/

    // Adiciona um item à lista
    /*fun adicionarItem(item: ItemsPedido) {
        itens.add(item)
        atualizarTotal() // Atualiza o total após adicionar
    }*/

    // Ler todos os itens
    /*fun listarItens(): List<ItemsPedido> {
        return itens.toList() // Retorna uma cópia da lista
    }*/

    // Atualiza um item
    /*fun atualizarItem(id: Int, novoItem: ItemsPedido): Boolean {
        val index = itens.indexOfFirst { it.id == id }
        return if (index != -1) {
            itens[index] = novoItem
            atualizarTotal() // Atualiza o total após atualizar
            true
        } else {
            false
        }
    }*/

    /*// Remove um item
    fun removerItem(id: Int): Boolean {
        val itemRemovido = itens.removeIf { it.id == id }
        if (itemRemovido) {
            atualizarTotal() // Atualiza o total após remover
        }
        return itemRemovido
    }*/

    /*// Atualiza o total do pedido
    private fun atualizarTotal() {
        total = itens.sumOf { it.valorTotal() } // Calcula o total baseado nos itens
    }*/

    override fun toString(): String {
        return "Pedido(id=$id, cliente=$cliente, data='$data', pagamento=$pagamento, prazo=$prazo, valorPedido=$valorPedido, desconto=$desconto, valorComDesconto=$valorComDesconto)"
    }
}