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
import com.example.testevenda.adapter.PedidoClienteAdapter
import com.example.testevenda.dao.ClienteDao
import com.example.testevenda.database.AppDatabase
import com.example.testevenda.models.Cliente

class PedidoClienteDialog(private val onItemClick: (Cliente) -> Unit) : DialogFragment() {
    private lateinit var clienteDao: ClienteDao

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        clienteDao = ClienteDao(AppDatabase.getInstance(requireContext()))

        val builder: AlertDialog.Builder = AlertDialog.Builder(requireContext())
        val view: View =
            requireActivity().layoutInflater.inflate(R.layout.layout_pedido_cliente_dialog, null)
        val pedidoClienteAdapter = PedidoClienteAdapter { cliente ->
            onItemClick(cliente)
            dialog!!.dismiss()
        }

        val pesquisar = view.findViewById<EditText>(R.id.editTextPedidoClientePesquisar)
        pesquisar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                pedidoClienteAdapter.filter(p0.toString())
            }

            override fun afterTextChanged(p0: Editable?) {}
        })

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewPedidoCliente)
        recyclerView.setHasFixedSize(true)
        recyclerView.adapter = pedidoClienteAdapter
        //pedidoClienteAdapter.submitList(clienteDao.listarClientes())
        pedidoClienteAdapter.setClientes(clienteDao.listarClientes())

        builder.setView(view)
        return builder.create()
    }
}