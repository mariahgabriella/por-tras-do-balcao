package com.example.portrasdobalcao.ui.navigation

import android.content.Context
import android.content.Intent
import com.example.portrasdobalcao.MainActivity

/*
 * O que faz: descreve como abrir o app direto em uma tela.
 * Por que existe: aviso, widget e atalhos usam o mesmo extra.
 * O que quebra se sumir: todos abririam sempre na tela inicial.
 */

// Nome do extra. O mesmo texto aparece em res/xml/shortcuts.xml.
const val EXTRA_DESTINO = "destino"

// Reaproveita a tela já aberta, que recebe o pedido em onNewIntent.
fun intentParaDestino(context: Context, destino: NavTarget): Intent =
    Intent(context, MainActivity::class.java)
        .putExtra(EXTRA_DESTINO, destino.route)
        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
