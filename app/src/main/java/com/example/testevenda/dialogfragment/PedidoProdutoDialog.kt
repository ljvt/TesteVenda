package com.example.testevenda.dialogfragment

import android.app.Dialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.RecyclerView
import com.example.testevenda.R
import com.example.testevenda.adapter.PedidoProdutoAdapter
import com.example.testevenda.dao.ProdutoDao
import com.example.testevenda.database.AppDatabase
import com.example.testevenda.models.Produto

class PedidoProdutoDialog(private val onItemClick: (Produto) -> Unit) : DialogFragment() {
    private lateinit var produtoDao: ProdutoDao

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        produtoDao = ProdutoDao(AppDatabase.getInstance(requireContext()))

        val builder: AlertDialog.Builder = AlertDialog.Builder(requireContext())
        val view: View =
            requireActivity().layoutInflater.inflate(R.layout.layout_pedido_produto_dialog, null)
        val pedidoProdutoAdapter = PedidoProdutoAdapter { produto ->
            onItemClick(produto)
            dialog!!.dismiss()
        }

        val pesquisar = view.findViewById<EditText>(R.id.editTextPedidoProdutoPesquisar)
        pesquisar.addTextChangedListener(object: TextWatcher{
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                pedidoProdutoAdapter.filter(p0.toString())
            }

            override fun afterTextChanged(p0: Editable?) {}

        })

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewPedidoProdutos)
        recyclerView.setHasFixedSize(true)
        recyclerView.adapter = pedidoProdutoAdapter
        pedidoProdutoAdapter.setProdutos(produtoDao.listaDeProduto())

        builder.setView(view)
        return builder.create()
    }
}