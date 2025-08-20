package com.example.testevenda.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.testevenda.R
import com.example.testevenda.models.Cliente

class PedidoClienteAdapter(private val onItemClick: (Cliente) -> Unit) :
    ListAdapter<Cliente, PedidoClienteAdapter.ClienteViewHolder>(CLIENTE_COMPARATOR) {
    private var clientesOriginal = listOf<Cliente>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClienteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cliente, parent, false)
        return ClienteViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClienteViewHolder, position: Int) {
        holder.bind(getItem(position), onItemClick = onItemClick)
    }

    fun setClientes(clientes: List<Cliente>) {
        clientesOriginal = clientes
        submitList(clientes)
    }

    fun filter(query: String) {
        val filteredList = clientesOriginal.filter { it.nome.contains(query, ignoreCase = true) }
        submitList(filteredList)
    }

    inner class ClienteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textViewNome: TextView = itemView.findViewById(R.id.textViewClienteNome)

        fun bind(cliente: Cliente, onItemClick: (Cliente) -> Unit){
            cliente.let {
                textViewNome.text = it.nome
            }
            itemView.setOnClickListener {
                onItemClick(cliente)
            }
        }
    }

    companion object {
        private val CLIENTE_COMPARATOR = object : DiffUtil.ItemCallback<Cliente>() {
            override fun areItemsTheSame(oldItem: Cliente, newItem: Cliente): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Cliente, newItem: Cliente): Boolean =
                oldItem == newItem
        }
    }


}