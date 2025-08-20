package com.example.testevenda

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.testevenda.activity.ClienteActivity
import com.example.testevenda.activity.PedidoActivity
import com.example.testevenda.activity.PedidoListaActivity
import com.example.testevenda.activity.ProdutoActivity


class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<Button>(R.id.button).setOnClickListener {
            startActivity(Intent(this, PedidoActivity::class.java))
        }

        findViewById<Button>(R.id.button2).setOnClickListener {
            startActivity(Intent(this, ClienteActivity::class.java))
        }

        findViewById<Button>(R.id.button3).setOnClickListener {
            startActivity(Intent(this, ProdutoActivity::class.java))
        }

        findViewById<Button>(R.id.button5).setOnClickListener {
            startActivity(Intent(this, PedidoListaActivity::class.java))
        }

    }

    /*private fun notificacao() {
        val options = PusherOptions()
        options.setCluster("sa1");

        //val pusher = Pusher("3998c5923ba48eb701af", options) //produtção
        val pusher = Pusher("8ba26cb9457f2d8b32de", options) //teste

        pusher.connect(object : ConnectionEventListener {
            override fun onConnectionStateChange(change: ConnectionStateChange) {
                Log.i(
                    "Pusher",
                    "State changed from ${change.previousState} to ${change.currentState}"
                )
            }

            override fun onError(
                message: String,
                code: String,
                e: Exception
            ) {
                Log.i(
                    "Pusher",
                    "There was a problem connecting! code ($code), message ($message), exception($e)"
                )
            }
        }, ConnectionState.ALL)

        val channel = pusher.subscribe("MobileClient")
        channel.bind("updated.mobileClient") { event ->
            Log.i("Pusher", "Received event with data: ${event.toString()}")
            Log.i("Pusher", "Received event with data: ${event.data}")
        }
    }*/
}
