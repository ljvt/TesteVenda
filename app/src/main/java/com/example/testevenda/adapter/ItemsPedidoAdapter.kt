package com.example.testevenda.adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.testevenda.R
import com.example.testevenda.models.Produto
import com.example.testevenda.utils.Mensagem
import java.util.Locale

private const val TAG = "ItemsPedidoAdapter"


class ItemsPedidoAdapter(
    var produtos: MutableList<Produto> = mutableListOf(),
    var context: Context
) : RecyclerView.Adapter<ItemsPedidoAdapter.ItemPedidoViewHolder>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemPedidoViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.item_items_pedido, parent, false)
        return ItemPedidoViewHolder(view)
    }

    override fun getItemCount(): Int {
        return produtos.size
    }

    override fun onBindViewHolder(holder: ItemPedidoViewHolder, position: Int) {
        val produto = produtos[position]
        holder.bind(produto, position)
        Log.i(TAG, "onBindViewHolder: $produto")
    }
    
    /*fun adicionarProduto(produto: Produto){
        produtos.add(produto)
        Log.i(TAG, "adicionarProduto: $produtos")
        //notifyDataSetChanged()
        notifyItemInserted(produtos.size - 1)
    }*/

    fun adicionarProduto(produto: Produto, position: Int) {
        /*if (produtos.any { it.id == produto.id }) {
            Mensagem().mensagemOk(context, "Alerta", "Produto já lançado")
            return
        }*/
        produtos.add(produto) // Adiciona na posição específica
        Log.i(TAG, "adicionarProduto: $produtos")
        notifyItemInserted(position) // Notifica a inserção na posição específica
    }

    fun removerProduto(position: Int){
        produtos.removeAt(position)
        valorTotal()
        notifyItemRemoved(position)
    }

    fun valorTotal(): Double {
        return produtos.sumOf { it.estoque * it.preco }
    }



    inner class ItemPedidoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textViewNomeProduto: TextView = itemView.findViewById(R.id.textView2)
        private val textViewQuantidadeProduto: TextView = itemView.findViewById(R.id.textView3)
        private val textViewPrecoProduto: TextView = itemView.findViewById(R.id.textView4)
        private val textViewTotalProduto: TextView = itemView.findViewById(R.id.textView5)
        private val editarProdutoIV: ImageView = itemView.findViewById(R.id.imageView)
        private val deletarProdutoIV: ImageView = itemView.findViewById(R.id.imageView2)

        fun bind(
            produto: Produto,
            positon: Int
        ) {
            textViewNomeProduto.text = produto.nome
            textViewQuantidadeProduto.text =
                String.format(Locale.getDefault(), "Quant.: %.2f", produto.estoque)
            textViewPrecoProduto.text =
                String.format(Locale.getDefault(), "Preço: %.2f", produto.preco)

            val valorTotal = produto.estoque * produto.preco

            textViewTotalProduto.text =
                String.format(Locale.getDefault(), "Total: %.2f", valorTotal)

            editarProdutoIV.setOnClickListener {
                Log.i(TAG, "bind: 1 $produto")
                itemPedidoAlterar?.alterarItem(produto)
                removerProduto(positon)
            }

            deletarProdutoIV.setOnClickListener {
                removerProduto(positon)
                valorTotal()
            }
        }
    }

    interface ItemPedidoAlterar{
        fun alterarItem(produto: Produto)
    }

    private var itemPedidoAlterar: ItemPedidoAlterar? = null

    fun setOnAlterarItemListener(listener: ItemPedidoAlterar) {
        itemPedidoAlterar = listener
    }
    
}

/*class ItemsPedidoAdapter(
    private var context: Context
) : ListAdapter<Produto, ItemsPedidoAdapter.ItemPedidoViewHolder>(ItemsPedidoDiffCallback()) {
    //private val editarProduto: (Produto) -> Unit
    private var produtos: MutableList<Produto> = mutableListOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemPedidoViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.item_items_pedido, parent, false)
        return ItemPedidoViewHolder(view)
    }

    override fun onBindViewHolder(holder: ItemPedidoViewHolder, position: Int) {
        //val itemsPedido = getItem(position)
        val itemsPedido = produtos[position]
        holder.bind(itemsPedido, position)
    }

    fun adicionarProduto(produto: Produto, position: Int) {
        if (produtos.any { it.id == produto.id }) {
            Mensagem().mensagemOk(context, "Alerta", "Produto já lançado")
            return
        }
        produtos.add(produto)
        Log.i(TAG, "adicionarProduto: $produtos")
        //notifyItemInserted(position)
        notifyDataSetChanged()
    }

    fun atualizarItem(id: Int, novoItem: Produto): Boolean {
        val index = produtos.indexOfFirst { it.id == id }
        return if (index != -1) {
            produtos[index] = novoItem
            // atualizarTotal() // Uncomment if needed
            notifyItemChanged(index) // Notify that the item has changed
            true
        } else {
            false
        }
    }

    fun removerProduto(position: Int) {
        produtos.removeAt(position)
        notifyItemRemoved(position)
    }


    inner class ItemPedidoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textViewNomeProduto: TextView = itemView.findViewById(R.id.textView2)
        private val textViewQuantidadeProduto: TextView = itemView.findViewById(R.id.textView3)
        private val textViewPrecoProduto: TextView = itemView.findViewById(R.id.textView4)
        private val textViewTotalProduto: TextView = itemView.findViewById(R.id.textView5)
        private val editarProdutoIV: ImageView = itemView.findViewById(R.id.imageView)
        private val deletarProdutoIV: ImageView = itemView.findViewById(R.id.imageView2)

        fun bind(
            produto: Produto,
            position: Int
        ) {
            textViewNomeProduto.text = produto.nome
            textViewQuantidadeProduto.text =
                String.format(Locale.getDefault(), "Quant.: %.2f", produto.estoque)
            textViewPrecoProduto.text =
                String.format(Locale.getDefault(), "Preço: %.2f", produto.preco)

            val valorTotal = produto.estoque * produto.preco

            textViewTotalProduto.text =
                String.format(Locale.getDefault(), "Total: %.2f", valorTotal)

            editarProdutoIV.setOnClickListener {

                *//*editarProduto(produto)
                produtos.remove(produto)
                notifyDataSetChanged()
                notifyItemRemoved(position)
                Log.i(TAG, "bind: 1 $produto")*//*
            }

            deletarProdutoIV.setOnClickListener {
                removerProduto(position)
                *//*produtos.remove(produto)
                notifyDataSetChanged()
                notifyItemRemoved(position)*//*
            }
        }
    }

    class ItemsPedidoDiffCallback : DiffUtil.ItemCallback<Produto>() {
        override fun areItemsTheSame(oldItem: Produto, newItem: Produto): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Produto, newItem: Produto): Boolean {
            return oldItem == newItem
        }
    }
}*/


/*class ItemsPedidoAdapter(
    private val editarProduto: (Produto) -> Unit
) : ListAdapter<ItemsPedido, ItemsPedidoAdapter.ItemPedidoViewHolder>(ItemsPedidoDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemPedidoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_items_pedido, parent, false)
        return ItemPedidoViewHolder(view)
    }

    override fun onBindViewHolder(holder: ItemPedidoViewHolder, position: Int) {
        val itemsPedido = getItem(position)
        holder.bind(itemsPedido, editarProduto, position)
    }

    inner class ItemPedidoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textViewNomeProduto: TextView = itemView.findViewById(R.id.textView2)
        private val textViewQuantidadeProduto: TextView = itemView.findViewById(R.id.textView3)
        private val textViewPrecoProduto: TextView = itemView.findViewById(R.id.textView4)
        private val textViewTotalProduto: TextView = itemView.findViewById(R.id.textView5)
        private val editarProdutoIV: ImageView = itemView.findViewById(R.id.imageView)
        private val deletarProdutoIV: ImageView = itemView.findViewById(R.id.imageView2)

        fun bind(
            itemsPedido: ItemsPedido,
            editarProduto: (Produto) -> Unit,
            position: Int
        ) {
            *//*textViewNomeProduto.text = itemsPedido.produto.nome
            textViewQuantidadeProduto.text =
                String.format(Locale.getDefault(), "Quant.: %.2f", itemsPedido.quantidade)
            textViewPrecoProduto.text =
                String.format(Locale.getDefault(), "Preço: %.2f", itemsPedido.preco)
            textViewTotalProduto.text =
                String.format(Locale.getDefault(), "Total: %.2f", itemsPedido.valorTotal())

            editarProdutoIV.setOnClickListener {
                //editarProduto(itemsPedido.produto)
                Log.i(TAG, "bind: ${itemsPedido.produto}")
            }

            deletarProdutoIV.setOnClickListener {

            }*//*
        }
    }

    class ItemsPedidoDiffCallback : DiffUtil.ItemCallback<ItemsPedido>() {
        override fun areItemsTheSame(oldItem: ItemsPedido, newItem: ItemsPedido): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: ItemsPedido, newItem: ItemsPedido): Boolean {
            return oldItem == newItem
        }
    }
}*/

/*
class ItemsPedidoAdapter(
    private var itemsPedidos: MutableList<ItemsPedido> = mutableListOf(),
    private val editarProduto: (Produto) -> Unit,
) :
    RecyclerView.Adapter<ItemsPedidoAdapter.ItemPedidoViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemPedidoViewHolder {
        return ItemPedidoViewHolder(
            LayoutInflater.from(parent.context).inflate(R.layout.item_items_pedido, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return itemsPedidos.size
    }

    override fun onBindViewHolder(holder: ItemPedidoViewHolder, position: Int) {
        holder.bind(itemsPedidos[position], editarProduto, position)

    }

    fun addItemPedido(index: Int, itemsPedido: ItemsPedido) {
        if (index in itemsPedidos.indices) {
            itemsPedidos.add(index, itemsPedido)
            notifyItemInserted(index)
        } else {
            itemsPedidos.add(itemsPedido)
            notifyDataSetChanged() // Use this only if adding to the end
        }
    }

    fun removeItem(index: Int) {
        if (index in itemsPedidos.indices) {
            itemsPedidos.removeAt(index)
            notifyItemRemoved(index)
            notifyItemRangeChanged(index, itemCount) // Update the position of items
        } else {
            Log.i(TAG, "removeItem: Index out of bounds")
        }
    }

    fun alterarItem(index: Int, itemsPedido: ItemsPedido) {
        if (index in itemsPedidos.indices) {
            itemsPedidos[index] = itemsPedido
            notifyItemChanged(index) // Notify the adapter of the change
        } else {
            Log.i(TAG, "alterarItem: Index out of bounds")
        }
    }

    fun updateData(newItemsPedidos: List<ItemsPedido>) {
        val diffCallback = ItemsPedidoDiffCallback(itemsPedidos, newItemsPedidos)
        val diffResult = DiffUtil.calculateDiff(diffCallback)

        itemsPedidos.clear()
        itemsPedidos.addAll(newItemsPedidos)
        diffResult.dispatchUpdatesTo(this)
    }

    inner class ItemPedidoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textViewNomeProduto: TextView = itemView.findViewById(R.id.textView2)
        private val textViewQuantidadeProduto: TextView = itemView.findViewById(R.id.textView3)
        private val textViewPrecoProduto: TextView = itemView.findViewById(R.id.textView4)
        private val textViewTotalProduto: TextView = itemView.findViewById(R.id.textView5)
        private val editarProdutoIV: ImageView = itemView.findViewById(R.id.imageView)
        private val deletarProdutoIV: ImageView = itemView.findViewById(R.id.imageView2)


        fun bind(
            itemsPedido: ItemsPedido,
            editarProduto: (Produto) -> Unit,
            position: Int
        ) {
            textViewNomeProduto.text = itemsPedido.produto.nome
            textViewQuantidadeProduto.text =
                String.format(Locale.getDefault(), "Quant.: %.2f", itemsPedido.quantidade)
            textViewPrecoProduto.text =
                String.format(Locale.getDefault(), "Preço: %.2f", itemsPedido.preco)
            textViewTotalProduto.text =
                String.format(Locale.getDefault(), "Total: %.2f", itemsPedido.valorTotal())

            editarProdutoIV.setOnClickListener {
                Log.i(TAG, "bind: editar ${itemsPedido.produto}")
                editarProduto(itemsPedido.produto)
            }

            deletarProdutoIV.setOnClickListener {
                Log.i(TAG, "bind: deletar $itemsPedido")
                removeItem(position)
                //itemsPedidos.remove(itemsPedido)
                //notifyItemRemoved(position)
            }
        }
    }


}*/