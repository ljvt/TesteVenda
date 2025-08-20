package com.example.testevenda.activity

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import androidx.room.util.newStringBuilder
import com.example.testevenda.R
import com.example.testevenda.adapter.ItemsPedidoAdapter
import com.example.testevenda.dialogfragment.PedidoClienteDialog
import com.example.testevenda.dialogfragment.PedidoFecharDialog
import com.example.testevenda.dialogfragment.PedidoProdutoDialog
import com.example.testevenda.models.Cliente
import com.example.testevenda.models.ItemsPedido
import com.example.testevenda.models.Pedido
import com.example.testevenda.models.Produto
import com.example.testevenda.utils.Mensagem
import java.util.Locale

private const val TAG = "PedidoActivity"

class PedidoActivity : AppCompatActivity(), ItemsPedidoAdapter.ItemPedidoAlterar {
    private lateinit var vendaNomeCliente: EditText
    private lateinit var vendaNomeProduto: EditText
    private lateinit var vendaQuantidadeProduto: EditText
    private lateinit var vendaPrecoProduto: EditText
    private lateinit var lancarItem: Button
    private lateinit var recyclerView: RecyclerView
    private lateinit var valorTotal: TextView
    private lateinit var salvarVenda: Button
    private lateinit var produtoSelecionado: Produto
    private var clienteSelecionado: Cliente? = null

    private var itemsPedidoLista: MutableList<ItemsPedido> = mutableListOf()
    private lateinit var adapter: ItemsPedidoAdapter
    private var produtos: MutableList<Produto> = mutableListOf()

    private var pedidoAlterar: Pedido? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContentView(R.layout.activity_pedido)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_pedido)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        title = "Pedido"
        vendaNomeCliente = findViewById(R.id.textInputVendaClienteNome)
        vendaNomeProduto = findViewById(R.id.textInputVendaProdutoNome)
        vendaQuantidadeProduto = findViewById(R.id.textInputVendaQuantidade)
        vendaPrecoProduto = findViewById(R.id.textInputVendaPreco)
        lancarItem = findViewById(R.id.buttonLancarItem)
        recyclerView = findViewById(R.id.recyclerViewItemsPedido)
        salvarVenda = findViewById(R.id.buttonPedidoSalvar)
        valorTotal = findViewById(R.id.textView14)

        if(intent.getBooleanExtra("alterar", false)){
            pedidoAlterar = intent.getSerializableExtra("pedidoAlterar") as Pedido

            pedidoAlterar.let {
                vendaNomeCliente.setText(pedidoAlterar!!.cliente.nome)
                vendaNomeCliente.isEnabled = false
            }


        }
    }

    override fun onStart() {
        super.onStart()

        vendaNomeCliente.onDrawableEndClick {
            val dialog = PedidoClienteDialog { cliente ->
                vendaNomeCliente.setText(cliente.nome)
                clienteSelecionado = cliente
            }
            dialog.show(supportFragmentManager, "PedidoCliente")
        }

        vendaNomeProduto.onDrawableEndClick {
            val dialog = PedidoProdutoDialog { produto ->
                vendaNomeProduto.setText(produto.nome)
                vendaPrecoProduto.setText(String.format(Locale("pr", "BR"), "%.2f", produto.preco))
                produtoSelecionado = produto
            }
            dialog.show(supportFragmentManager, "pedidoProduto")
        }

        lancarItem.setOnClickListener {
            if (vendaNomeProduto.text.toString().isEmpty()) {
                Mensagem().snackbarAlerta(it, "Selecione um produto", R.color.red)
            } else if (vendaQuantidadeProduto.text.toString().isEmpty()) {
                Mensagem().snackbarAlerta(it, "Quantidade vazia!", R.color.red)
            } else {
                val produto = Produto(
                    id = produtoSelecionado.id,
                    nome = vendaNomeProduto.text.toString(),
                    estoque = vendaQuantidadeProduto.text.toString().toDouble(),
                    preco = produtoSelecionado.preco
                )

                adapter = ItemsPedidoAdapter(produtos, this)
                adapter.setOnAlterarItemListener(this)
                adapter.adicionarProduto(produto, produtos.size)
                recyclerView.adapter = adapter

                valorTotal.text = String.format(Locale.getDefault(), "Valor Total R$ %.2f", adapter.valorTotal())

                Log.i(TAG, "onStart: ${adapter.valorTotal()}")

                val itemsPedido = ItemsPedido(
                    id = null,
                    pedidoId = 0,
                    clienteId = clienteSelecionado!!.id!!,
                    produtoId = produto,
                    quantidade = vendaQuantidadeProduto.text.toString().toDouble(),
                    precoUnitario = parceDouble(vendaPrecoProduto.text.toString()),
                    total = (vendaQuantidadeProduto.text.toString().toDouble() * parceDouble(vendaPrecoProduto.text.toString()))
                )
                itemsPedidoLista.add(itemsPedido)


                vendaNomeProduto.text.clear()
                vendaQuantidadeProduto.text.clear()
                vendaPrecoProduto.text.clear()
                vendaNomeProduto.requestFocus()
            }
        }

        salvarVenda.setOnClickListener {
            if (clienteSelecionado == null) {
                Mensagem().mensagemOk(this, "Atenção", "Selecione um cliente!")
            } else {
                val dialog = PedidoFecharDialog(cliente = clienteSelecionado!!, adapter.valorTotal(), itemsPedidoLista, intent.getBooleanExtra("alterar", false), idPedido = pedidoAlterar?.id )
                dialog.show(supportFragmentManager, "PedidoFechar")
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    fun EditText.onDrawableEndClick(action: () -> Unit) {
        setOnTouchListener { v, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                v as EditText
                val end =
                    if (v.resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL)
                        v.left else v.right
                if (event.rawX >= (end - v.compoundPaddingEnd)) {
                    action.invoke()
                    return@setOnTouchListener true
                }
            }
            return@setOnTouchListener false
        }
    }

    private fun parceDouble(valor: String): Double {
        return valor.replace(',', '.').toDouble()
    }

    override fun alterarItem(produto1: Produto) {
        Log.i(TAG, "alterarItem: $produto1")
        vendaNomeProduto.setText(produto1.nome)
        vendaQuantidadeProduto.setText(produto1.estoque.toString())
        vendaPrecoProduto.setText(produto1.preco.toString())
    }
}