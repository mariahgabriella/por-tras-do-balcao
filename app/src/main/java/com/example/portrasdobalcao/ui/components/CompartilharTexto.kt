package com.example.portrasdobalcao.ui.components

import android.content.Context
import android.content.Intent

/*
 * O que faz: abre o seletor do Android para mandar um texto.
 * Por que existe: pedido, reposição e convite vão por mensagem ou e-mail.
 * O que quebra se sumir: não há como compartilhar texto.
 */
fun compartilharTexto(contexto: Context, texto: String) {
    val envio = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, texto)
    }
    contexto.startActivity(Intent.createChooser(envio, null))
}
