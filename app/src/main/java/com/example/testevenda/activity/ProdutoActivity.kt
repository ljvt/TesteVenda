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
import com.example.testevenda.adapter.ProdutoAdpater
import com.example.testevenda.dao.ProdutoDao
import com.example.testevenda.database.AppDatabase
import com.example.testevenda.models.Produto
import com.google.android.material.floatingactionbutton.FloatingActionButton

class ProdutoActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var produtoAdpater: ProdutoAdpater
    private lateinit var pesquisar: EditText
    private lateinit var floatingactionbutton: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_produto)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_produto)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        pesquisar = findViewById(R.id.textInputProdutoPesquisa)
        recyclerView = findViewById(R.id.recyclerViewProdutos)
        floatingactionbutton = findViewById(R.id.floatingActionButton)

        getProdutoRecycleView()

        pesquisar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                produtoAdpater.filter(p0.toString())
            }

            override fun afterTextChanged(p0: Editable?) {}
        })

        floatingactionbutton.setOnClickListener {
            startActivity(Intent(this, ProdutoAddActivity::class.java))
        }
    }

    private fun obterProduto(): List<Produto> {
        return ProdutoDao(AppDatabase.getInstance(this)).listaDeProduto()
    }

    private fun getProdutoRecycleView() {
        produtoAdpater = ProdutoAdpater()
        recyclerView.adapter = produtoAdpater
        produtoAdpater.setProdutos(obterProduto())
    }

    override fun onRestart() {
        super.onRestart()
        getProdutoRecycleView()
    }
}