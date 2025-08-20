package com.example.testevenda.models

import java.io.Serializable

data class Cliente(
    var id: Int?,
    var nome: String
): Serializable {
    override fun toString(): String {
        return "Cliente(id=$id, nome='$nome')"
    }
}
