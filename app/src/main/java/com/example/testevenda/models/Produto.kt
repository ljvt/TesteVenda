package com.example.testevenda.models

import java.io.Serializable

data class Produto(
    val id: Int?,
    val nome: String,
    var estoque: Double,
    val preco: Double
): Serializable {
    override fun toString(): String {
        return "Produto(id=$id, nome='$nome', estoque=$estoque, preco=$preco)"
    }
}
