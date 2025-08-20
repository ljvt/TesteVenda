package com.example.testevenda.controller

import com.example.testevenda.dao.ProdutoDao
import com.example.testevenda.models.Produto

class ProdutoController(private  val produtoDao: ProdutoDao) {

    fun alterarEstoque(produto: Produto): Any {
        val produto1 = produtoDao.getProdutoPorId(produto.id!!) ?: return false
        produto1.estoque = produto.estoque
        return produtoDao.atualizarProduto(produto1)
    }
}