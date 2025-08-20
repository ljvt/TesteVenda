package com.example.testevenda.dialogfragment

import android.app.Activity
import android.app.Dialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.example.testevenda.R
import com.example.testevenda.dao.ItemsPedidoDao
import com.example.testevenda.dao.PagamentoDao
import com.example.testevenda.dao.PedidoDao
import com.example.testevenda.dao.PrazoDao
import com.example.testevenda.dao.ProdutoDao
import com.example.testevenda.database.AppDatabase
import com.example.testevenda.models.Cliente
import com.example.testevenda.models.ItemsPedido
import com.example.testevenda.models.Pagamento
import com.example.testevenda.models.Pedido
import com.example.testevenda.models.Prazo
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDateTime
import java.util.Locale
import java.util.stream.Collectors

private const val TAG = "PedidoFecharDialog"

class PedidoFecharDialog(
    val cliente: Cliente,
    val valorTotal: Double,
    val itemsPedido: MutableList<ItemsPedido>,
    val alterar: Boolean = false,
    val idPedido: Int? = null
) : DialogFragment() {
    private lateinit var pagamento: Pagamento
    private lateinit var prazo: Prazo

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val pagamentoDao = PagamentoDao(AppDatabase.getInstance(requireContext()))
        val prazoDao = PrazoDao(AppDatabase.getInstance(requireContext()))
        val pedidoDao = PedidoDao(AppDatabase.getInstance(requireContext()))
        val itemsPedidoDao = ItemsPedidoDao(AppDatabase.getInstance(requireContext()))
        //val produtoDao = ProdutoDao(AppDatabase.getInstance(requireContext()))

        val pagamentoNome = ArrayList<String>()
        pagamentoDao.listaPagamento().forEach {
            pagamentoNome.add(it.nome)
        }

        val prazoNome = ArrayList<String>()
        prazoDao.listaPrazo().forEach {
            prazoNome.add(it.nome)
        }

        val pagamentoAdapter: ArrayAdapter<String> = ArrayAdapter(
            requireActivity(),
            android.R.layout.simple_spinner_dropdown_item,
            pagamentoNome
        )
        val prazoAdapter: ArrayAdapter<String> = ArrayAdapter(
            requireActivity(),
            android.R.layout.simple_spinner_dropdown_item,
            prazoNome
        )


        val builder: AlertDialog.Builder = AlertDialog.Builder(requireContext())
        val view: View =
            requireActivity().layoutInflater.inflate(R.layout.layout_pedido_fechar_dialog, null)

        val valorPedido = view.findViewById<EditText>(R.id.editTextValorPedido)
        val descontoPedido = view.findViewById<EditText>(R.id.editTextDescontoPedido)
        val valorRecebido = view.findViewById<EditText>(R.id.editTextValorRecebido)
        val spinnerPagamento = view.findViewById<Spinner>(R.id.spinner)
        val spinnerPrazo = view.findViewById<Spinner>(R.id.spinner2)

        descontoPedido.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                charSequence: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(
                charSequence: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                val descontoDigitado = charSequence.toString().toDoubleOrNull() ?: 0.0
                val valorDescontado = valorTotal * (descontoDigitado / 100)
                val valorFinal = valorTotal - valorDescontado

                valorRecebido.setText(String.format(Locale.getDefault(), "%.2f", valorFinal))
            }

            override fun afterTextChanged(editable: Editable?) {}
        })

        valorPedido.setText(String.format(Locale.getDefault(), "%.2f", valorTotal))
        valorRecebido.setText(String.format(Locale.getDefault(), "%.2f", valorTotal))

        spinnerPagamento.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                //if ( != null) {
                val nome = parent?.selectedItem.toString()
                pagamento = pagamentoDao.listaPagamento().first { it.nome == nome }

                if(nome.equals("Dinheiro", ignoreCase = true)){
                    spinnerPrazo.visibility = View.GONE
                } else {
                    spinnerPrazo.visibility = View.VISIBLE
                }


                /*val nome = p0.selectedItem
                val pagamento1 =
                    pagamentoDao.listaPagamento().stream().filter { pg -> pg.nome == nome }
                        .collect(Collectors.toList())
                pagamento =
                    pagamentoDao.listaPagamento().stream().filter { pg -> pg.nome == nome }
                        .collect(Collectors.toList())[0]
*/
                //pagamento = pagamento1[0]
                //Log.i(TAG, "onItemSelected: 2 $pagamento1")
                //Log.i(TAG, "onItemSelected: 2 $pagamento")
                //}
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
                TODO("Not yet implemented")
            }
        }



        spinnerPrazo.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                if (p0 != null) {
                    val nome = p0.selectedItem
                    prazo = prazoDao.listaPrazo().stream().filter { pz -> pz.nome == nome }
                        .collect(Collectors.toList())[0]
                }
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
                TODO("Not yet implemented")
            }
        }

        spinnerPagamento.adapter = pagamentoAdapter
        spinnerPrazo.adapter = prazoAdapter

        val btnFechar = view.findViewById<Button>(R.id.button4)

        btnFechar.setOnClickListener {
            val valorDescontoDigitado = descontoPedido.text.toString().toDoubleOrNull() ?: 0.0
            val desconto = valorTotal * (valorDescontoDigitado / 100)
            val descontoFormatado = BigDecimal(desconto).setScale(2, RoundingMode.HALF_UP).toDouble()
            val valorComDesconto = BigDecimal(valorTotal - descontoFormatado).setScale(2,
                RoundingMode.HALF_UP).toDouble()

            if(alterar && idPedido != null) {
                Log.i(TAG, "onCreateDialog: alterar")
            } else {
                Log.i(TAG, "onCreateDialog: salvar")
            }


            /*val pedido = Pedido(
                id = null,
                cliente = cliente,
                data = LocalDateTime.now().toString(),
                pagamento = pagamento,
                prazo = if (pagamento.id == 1) Prazo(1, "Sem prazo") else prazo,
                valorPedido = valorTotal,
                desconto = descontoFormatado,
                valorComDesconto = valorComDesconto
            )
            Log.i(TAG, "onCreateDialog: PEDIDO $pedido")
            val id = pedidoDao.salvarPedido(pedido)
            itemsPedido.forEach { ip ->
                val itemsPedido = ItemsPedido(
                    id = 0,
                    pedidoId = id.toInt(), // pedido.id!!,
                    clienteId = ip.clienteId,
                    produtoId = ip.produtoId,
                    quantidade = ip.quantidade,
                    precoUnitario = ip.precoUnitario,
                    total = (ip.quantidade * ip.precoUnitario)
                )
                Log.i(TAG, "onCreateDialog: ITEMS $itemsPedido")
                itemsPedidoDao.salvarItemsPedido3(
                    pedido = itemsPedido.pedidoId,
                    cliente = itemsPedido.clienteId,
                    produto = itemsPedido.produtoId,
                    quantidade = itemsPedido.quantidade,
                    preco = itemsPedido.precoUnitario,
                    total = (itemsPedido.quantidade * itemsPedido.precoUnitario)
                )
                Log.i(TAG, "onCreateDialog: ${itemsPedido.quantidade}")
                //produtoDao.baixarEstoque(itemsPedido.produtoId.id, itemsPedido.quantidade)
            }*/

            //PedidoDao(AppDatabase.getInstance(requireActivity())).salvarPedido(pedido)
            //val id = pedidoDao.salvarPedido(pedido)
            //itemsPedidoDao.salvarItemsPedido(vendaId = id, clienteId = cliente.id!!, )
            dialog!!.dismiss()
            //activity?.finish()
            requireActivity().finish()
        }

        builder.setView(view)
        return builder.create()
    }

    private fun parceDouble(valor: String): Double {
        return valor.replace(',', '.').toDouble()
    }
}