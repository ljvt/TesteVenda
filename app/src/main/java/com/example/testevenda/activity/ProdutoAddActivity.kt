package com.example.testevenda.activity

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.testevenda.R
import com.example.testevenda.dao.ProdutoDao
import com.example.testevenda.database.AppDatabase
import com.example.testevenda.models.Produto

class ProdutoAddActivity : AppCompatActivity() {
    private lateinit var nomeProduto: EditText
    private lateinit var estoqueProduto: EditText
    private lateinit var precoProduto: EditText
    private lateinit var salvar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_produto_add)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_produto_add)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        nomeProduto = findViewById(R.id.editTextProdutoNome)
        estoqueProduto = findViewById(R.id.editTextProdutoEstoque)
        precoProduto = findViewById(R.id.editTextProdutoPreco)
        salvar = findViewById(R.id.buttonProdutoSalvar)

        salvar.setOnClickListener {
            val produto = Produto(id = null, nome = nomeProduto.text.toString().uppercase(), estoque = estoqueProduto.text.toString().toDouble(), preco = precoProduto.text.toString().toDouble())
            ProdutoDao(AppDatabase.getInstance(this)).salvarProduto(produto)

            nomeProduto.setText("")
            estoqueProduto.setText("")
            precoProduto.setText("")
            //this.finish()
        }
    }
}