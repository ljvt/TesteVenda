package com.example.testevenda.models

import java.io.Serializable

data class Pagamento(
    var id: Int,
    var nome: String
): Serializable {
    override fun toString(): String {
        return "Pagamento(id=$id, nome='$nome')"
    }
}
