package com.example.testevenda.models

import java.io.Serializable

data class Prazo(
    var id: Int,
    var nome: String
): Serializable {

    override fun toString(): String {
        return "Prazo(id=$id, nome='$nome')"
    }
}
