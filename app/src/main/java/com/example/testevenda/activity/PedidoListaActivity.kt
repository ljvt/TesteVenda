package com.example.testevenda.activity

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.testevenda.R
import com.example.testevenda.adapter.PedidoAdapter
import com.example.testevenda.dao.PedidoDao
import com.example.testevenda.database.AppDatabase
import com.example.testevenda.models.Pedido

class PedidoListaActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var pedidoAdapter: PedidoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_pedido_lista)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_pedido_lista)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        title = "Lista de pedidos"
        recyclerView = findViewById(R.id.recyclerViewPedido)
        getPedido()
    }

    private fun obterPedidos(): List<Pedido> {
        return PedidoDao(AppDatabase.getInstance(this)).listarPedido()
    }

    private fun getPedido() {
        pedidoAdapter = PedidoAdapter(AppDatabase.getInstance(this), this)
        recyclerView.adapter = pedidoAdapter
        pedidoAdapter.submitList(obterPedidos())
    }
}