package com.example.testevenda.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.testevenda.R
import com.example.testevenda.models.Produto
import java.util.Locale

class PedidoProdutoAdapter(private val onItemClick: (Produto) -> Unit) :
    ListAdapter<Produto, PedidoProdutoAdapter.ProdutoViewHolder>(PRODUTO_COMPARATOR) {
    private var produtoOriginal = listOf<Produto>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProdutoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_produto, parent, false)
        return ProdutoViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProdutoViewHolder, position: Int) {
        holder.bind(getItem(position), onItemClick = onItemClick)

        //val produto = getItem(position)
        /*produto?.let {
            holder.textViewNome.text = it.nome
            holder.textViewId.text = String.format("Código: %s", it.id)
            holder.textViewPreco.text = String.format(Locale("pt", "BR"), "Preço: %.2f", it.preco)
        }*/
    }

    fun setProdutos(produtos: List<Produto>) {
        produtoOriginal = produtos
        submitList(produtos)
    }

    fun filter(query: String) {
        val filteredList = produtoOriginal.filter { it.nome.contains(query, ignoreCase = true) }
        submitList(filteredList)
    }

    inner class ProdutoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textViewNome: TextView = itemView.findViewById(R.id.textViewProdutoNome)
        private val textViewId: TextView = itemView.findViewById(R.id.textViewProdutoId)
        private val textViewQuantidade: TextView = itemView.findViewById(R.id.textViewProdutoQuntidade)
        private val textViewPreco: TextView = itemView.findViewById(R.id.textViewProdutoPreco)

        fun bind(produto: Produto, onItemClick: (Produto) -> Unit) {
            produto.let {
                textViewNome.text = it.nome
                textViewId.text = String.format("Código: %s", it.id)
                textViewQuantidade.text = String.format(Locale("pt", "BR"), "Quantidade: %.2f", it.estoque)
                textViewPreco.text = String.format(Locale("pt", "BR"), "Preço: %.2f", it.preco)
            }
            itemView.setOnClickListener {
                onItemClick(produto)
            }

        }
    }

    companion object {
        private val PRODUTO_COMPARATOR = object : DiffUtil.ItemCallback<Produto>() {
            override fun areItemsTheSame(oldItem: Produto, newItem: Produto): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Produto, newItem: Produto): Boolean =
                oldItem == newItem
        }
    }
}