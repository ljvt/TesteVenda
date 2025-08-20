package com.example.testevenda.utils

import android.content.Context
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar

class Mensagem {

    fun snackbarAlerta(view: View, texto: String, color: Int) {
        Snackbar.make(view, texto, Snackbar.LENGTH_LONG).setBackgroundTint(
            ContextCompat.getColor(view.context, color)
        ).show()
    }

    fun mensagemOk(context: Context, titulo: String, mesagem: String) {
        val buider: AlertDialog.Builder = AlertDialog.Builder(context)
        buider.setMessage(mesagem).setTitle(titulo)
            .setPositiveButton("Ok") { dialog, _ -> dialog.dismiss() }
        val dialog: AlertDialog = buider.create()
        dialog.show()
    }
}