package com.example.testevenda.activity

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.testevenda.R
import com.example.testevenda.dao.ClienteDao
import com.example.testevenda.database.AppDatabase
import com.example.testevenda.models.Cliente

class ClienteAddActivity : AppCompatActivity() {
    private lateinit var nomeCliente: EditText
    private lateinit var salvarCliente: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cliente_add)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_cliente_add)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        nomeCliente = findViewById(R.id.editTextClienteNome)
        salvarCliente = findViewById(R.id.buttonClienteSalvar)
        salvarCliente.setOnClickListener {
            if(nomeCliente.text.isEmpty()){
                nomeCliente.error = "Campo vazio!"
                nomeCliente.requestFocus()
            } else {
                val cliente = Cliente(id = null, nome = nomeCliente.text.toString().uppercase())
                ClienteDao(AppDatabase.getInstance(this)).salvarCliente(cliente)
                nomeCliente.setText("")
                //this.finish()
            }
        }
    }
}