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


class ClienteAdapter : ListAdapter<Cliente, ClienteAdapter.ClienteViewHolder>(CLIENTE_COMPARATOR) {
    private var clientesOriginal = listOf<Cliente>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClienteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cliente, parent, false)
        return ClienteViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClienteViewHolder, position: Int) {
        val cliente = getItem(position)
        cliente?.let {
            holder.textViewNome.text = it.nome
        }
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
        val textViewNome: TextView = itemView.findViewById(R.id.textViewClienteNome)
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

/*
class ClienteAdapter(private val clientes: List<Cliente>) : RecyclerView.Adapter<ClienteAdapter.ClienteViewHolder>() {

    inner class ClienteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textViewNome: TextView = itemView.findViewById(R.id.textViewClienteNome)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClienteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cliente, parent, false)
        return ClienteViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClienteViewHolder, position: Int) {
        val cliente = clientes[position]
        holder.textViewNome.text = cliente.nome
        // Bind other fields if needed
    }

    override fun getItemCount(): Int = clientes.size
}*/