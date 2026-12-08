package com.example.portrasdobalcao.ui.features.relatorio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.ui.components.rotulo
import com.example.portrasdobalcao.util.formatarCentavos
import com.example.portrasdobalcao.util.formatarPercentual

// Os números principais, dois por linha.
@Composable
fun Cartoes(relatorio: Relatorio) {
    val resumo = relatorio.resumo
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Cartao(R.string.relatorio_total_investido, formatarCentavos(relatorio.investidoCentavos))
        Linha {
            Cartao(R.string.relatorio_receita, formatarCentavos(resumo.receitaCentavos), Modifier.weight(1f))
            Cartao(R.string.relatorio_custo_vendas, formatarCentavos(resumo.custoCentavos), Modifier.weight(1f))
        }
        Linha {
            Cartao(R.string.relatorio_lucro, formatarCentavos(resumo.lucroCentavos), Modifier.weight(1f))
            // Sem receita não há margem.
            val margem = resumo.margem?.let(::formatarPercentual) ?: "—"
            Cartao(R.string.relatorio_margem, margem, Modifier.weight(1f))
        }
        Linha {
            Cartao(R.string.relatorio_produtos, relatorio.quantidadeProdutos.toString(), Modifier.weight(1f))
            Cartao(R.string.relatorio_itens, relatorio.totalItens.toString(), Modifier.weight(1f))
        }
    }
}

@Composable
private fun Linha(conteudo: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), content = conteudo)
}

@Composable
private fun Cartao(rotulo: Int, valor: String, modifier: Modifier = Modifier) {
    CartaoApp(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(
                stringResource(rotulo),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(valor, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}

// Um produto e quanto há investido nele.
@Composable
fun ItemPorValor(produto: Produto) {
    CartaoApp(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(produto.nome, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "${produto.quantidadeTotal} ${stringResource(produto.unidade.rotulo)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                formatarCentavos(produto.valorInvestidoCentavos),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
