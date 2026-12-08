package com.example.portrasdobalcao.ui.features.movimentacoes

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.annotation.StringRes
import com.example.portrasdobalcao.ui.theme.Espaco
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.Local
import com.example.portrasdobalcao.domain.model.RegistroMovimento
import com.example.portrasdobalcao.domain.model.TipoMovimento
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.util.formatarData
import com.example.portrasdobalcao.util.formatarHora

@get:StringRes
val TipoMovimento.rotulo: Int
    get() = when (this) {
        TipoMovimento.ENTRADA -> R.string.movimento_entrada
        TipoMovimento.SAIDA -> R.string.movimento_saida
        TipoMovimento.AJUSTE -> R.string.movimento_ajuste
        TipoMovimento.TRANSFERENCIA -> R.string.movimento_transferencia_longo
        TipoMovimento.VENDA -> R.string.movimento_venda
    }

/*
 * O que faz: mostra um movimento: quando, o quê, quanto, onde e quem.
 * Por que existe: é a linha do histórico.
 * O que quebra se sumir: o histórico fica sem desenho.
 */
@Composable
fun LinhaMovimento(registro: RegistroMovimento, locais: List<Local>, nota: String? = null) {
    // Um local removido aparece como traço.
    fun nome(id: String?) = locais.firstOrNull { it.id == id }?.nome ?: "—"
    val onde = if (registro.tipo == TipoMovimento.TRANSFERENCIA) {
        "${nome(registro.localOrigemId)} → ${nome(registro.localDestinoId)}"
    } else {
        nome(registro.localDestinoId ?: registro.localOrigemId)
    }
    // Entrada mostra "+", saída mostra "-", transferência só a quantidade.
    val quantidade = when {
        registro.delta > 0 -> "+${registro.delta}"
        registro.delta < 0 -> registro.delta.toString()
        else -> registro.quantidade.toString()
    }
    CartaoApp(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(Espaco.Medio)) {
            Row {
                Text(registro.produtoNome, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Text(quantidade, style = MaterialTheme.typography.titleMedium)
            }
            Text("${stringResource(registro.tipo.rotulo)} · $onde")
            Text(
                "${formatarHora(registro.criadoEm)} · ${registro.usuarioNome}",
                style = MaterialTheme.typography.bodySmall,
            )
            nota?.let {
                Text(stringResource(R.string.pedido_nota, it), style = MaterialTheme.typography.bodySmall)
            }
            registro.lote?.let {
                Text(stringResource(R.string.historico_lote, it), style = MaterialTheme.typography.bodySmall)
            }
            registro.validade?.let {
                Text(
                    stringResource(R.string.historico_validade, formatarData(it)),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}
