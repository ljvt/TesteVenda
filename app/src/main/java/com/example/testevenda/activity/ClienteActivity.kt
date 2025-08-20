package com.example.testevenda.activity

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.testevenda.R
import com.example.testevenda.adapter.ClienteAdapter
import com.example.testevenda.dao.ClienteDao
import com.example.testevenda.database.AppDatabase
import com.example.testevenda.models.Cliente
import com.google.android.material.floatingactionbutton.FloatingActionButton

class ClienteActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var pesquisa: EditText
    private lateinit var clienteAdapter: ClienteAdapter
    private lateinit var floatingActionButton: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cliente)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_cliente)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        title = "Lista de Clientes"
        pesquisa = findViewById(R.id.textInputClientePesquisa)
        recyclerView = findViewById(R.id.recyclerViewClientes)
        floatingActionButton = findViewById(R.id.floatingActionButton2)

        getProdutoRecycleView()

        pesquisa.addTextChangedListener(object : TextWatcher{
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                clienteAdapter.filter(p0.toString())
            }
            override fun afterTextChanged(p0: Editable?) {}
        })

        floatingActionButton.setOnClickListener {
            startActivity(Intent(this, ClienteAddActivity::class.java))
        }
    }

    private fun obterClientes(): List<Cliente> {
        return ClienteDao(AppDatabase.getInstance(this)).listarClientes() ?: emptyList()
    }

    private fun getProdutoRecycleView() {
        clienteAdapter = ClienteAdapter()
        recyclerView.adapter = clienteAdapter
        clienteAdapter.setClientes(obterClientes())
    }

    override fun onRestart() {
        super.onRestart()
        getProdutoRecycleView()
    }
}