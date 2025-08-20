package com.example.testevenda.adapter

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.testevenda.R
import com.example.testevenda.activity.PedidoActivity
import com.example.testevenda.dao.ItemsPedidoDao
import com.example.testevenda.database.AppDatabase
import com.example.testevenda.models.ItemsPedido
import com.example.testevenda.models.Pedido
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "PedidoAdapter"

class PedidoAdapter(var appDatabase: AppDatabase, var context: Context) :
    ListAdapter<Pedido, PedidoAdapter.PedidoViewHolder>(PEDIDO_COMPARETOR) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PedidoViewHolder {
        return PedidoViewHolder(
            LayoutInflater.from(parent.context).inflate(R.layout.item_pedido, parent, false)
        )
    }

    override fun onBindViewHolder(holder: PedidoViewHolder, position: Int) {
        val pedido = getItem(position)
        holder.bind(pedido, context)
        holder.itemView.setOnClickListener { view ->
            Log.i(TAG, "onBindViewHolder: ${getItem(position)}")
            val itemPedido: List<ItemsPedido> =
                ItemsPedidoDao(appDatabase).getItemsPedidoPorId(pedido.id!!)
            Log.i(TAG, "onBindViewHolder: $itemPedido")
            context.startActivity(
                Intent(context, PedidoActivity::class.java)
                    .putExtra("alterar",true)
                    .putExtra("pedidoAlterar", pedido)
            )
        }
    }

    inner class PedidoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private var pedidoId: TextView = itemView.findViewById(R.id.textView9)
        private var pedidoData: TextView = itemView.findViewById(R.id.textView10)
        private var pedidoNome: TextView = itemView.findViewById(R.id.textView11)
        private var pagamento: TextView = itemView.findViewById(R.id.textView12)
        private var prazo: TextView = itemView.findViewById(R.id.textView15)
        private var pedidoValor: TextView = itemView.findViewById(R.id.textView16)
        private var pedidoDesconto: TextView = itemView.findViewById(R.id.textView17)
        private var pedidoValorComDesconto: TextView = itemView.findViewById(R.id.textView18)
        private var visualizar: ImageView = itemView.findViewById(R.id.imageView3)


        fun bind(pedido: Pedido, context: Context) {
            pedidoId.text = String.format("Pedido: %s", pedido.id)
            pedidoData.text = String.format("Data: %s", formaterDate(pedido.data))
            pedidoNome.text = String.format("Nome: %s", pedido.cliente.nome)
            pagamento.text = String.format("Pag: %s", pedido.pagamento.nome)
            prazo.text =
                if (pedido.pagamento.id == 1) "" else String.format("Pz: %s", pedido.prazo.nome)
            pedidoValor.text = String.format(Locale.getDefault(), "Valor: %.2f", pedido.valorPedido)
            pedidoDesconto.text =
                String.format(Locale.getDefault(), "Desconto: %.2f", pedido.desconto)
            pedidoValorComDesconto.text =
                String.format(Locale.getDefault(), "Valor c/ desc.: %.2f", pedido.valorComDesconto)
            visualizar.setOnClickListener { view ->
                val itemsPedido = ItemsPedidoDao(appDatabase).getItemsPedidoPorId(pedido.id!!)
                Log.i(TAG, "bind: $itemsPedido")

                // Construir a mensagem com os detalhes dos itens
                val mensagem = itemsPedido.joinToString("\n") { item ->
                    "- ${item.produtoId.nome}: ${item.quantidade} x R$${item.precoUnitario} = R$${
                        "%.2f".format(
                            item.total
                        )
                    }"
                }

                // Criar o AlertDialog
                AlertDialog.Builder(context)
                    .setTitle("Itens do Pedido #${pedido.id}")
                    .setMessage(mensagem)
                    .setPositiveButton("Fechar") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .show()

            }

            itemView.setOnClickListener { view ->
                Log.i(TAG, "bind: alterar")
            }
        }

        private fun formaterDate(date: String): String {
            val dataOriginal = date.toString()
            val formatoEntrada = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.getDefault())
            val formatoSaida = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault())
            val data: Date? = formatoEntrada.parse(dataOriginal)
            val dataFormatada = formatoSaida.format(data ?: Date())
            return dataFormatada
        }
    }

    companion object {
        private val PEDIDO_COMPARETOR = object : DiffUtil.ItemCallback<Pedido>() {
            override fun areItemsTheSame(oldItem: Pedido, newItem: Pedido): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Pedido, newItem: Pedido): Boolean =
                oldItem == newItem
        }
    }
}