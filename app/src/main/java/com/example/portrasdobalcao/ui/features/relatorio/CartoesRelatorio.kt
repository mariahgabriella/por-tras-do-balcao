package com.example.portrasdobalcao.ui.features.relatorio

import androidx.compose.ui.semantics.semantics
import com.example.portrasdobalcao.ui.theme.Espaco
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.ui.components.rotulo
import com.example.portrasdobalcao.util.formatarCentavos
import com.example.portrasdobalcao.util.formatarPercentual

private const val LARGURA_DE_DUAS_COLUNAS = 600

// Os números principais.
@Composable
fun Cartoes(relatorio: Relatorio) {
    val resumo = relatorio.resumo
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Cartao(R.string.relatorio_total_investido, formatarCentavos(relatorio.investidoCentavos))
        // Duas colunas só quando a tela é larga.
        val colunas = if (LocalConfiguration.current.screenWidthDp >= LARGURA_DE_DUAS_COLUNAS) 2 else 1
        // Sem receita não há margem.
        val margem = resumo.margem?.let(::formatarPercentual) ?: "—"
        listOf(
            R.string.relatorio_receita to formatarCentavos(resumo.receitaCentavos),
            R.string.relatorio_custo_vendas to formatarCentavos(resumo.custoCentavos),
            R.string.relatorio_lucro to formatarCentavos(resumo.lucroCentavos),
            R.string.relatorio_margem to margem,
            R.string.relatorio_produtos to relatorio.quantidadeProdutos.toString(),
            R.string.relatorio_itens to relatorio.totalItens.toString(),
        ).chunked(colunas).forEach { linha ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                linha.forEach { (rotulo, valor) -> Cartao(rotulo, valor, Modifier.weight(1f)) }
            }
        }
    }
}

// O que há no estoque agora: não depende do período escolhido.
@Composable
fun CartoesDeEstoque(relatorio: Relatorio) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CartaoDestaque(
            R.string.relatorio_total_investido,
            formatarCentavos(relatorio.investidoCentavos),
            ajuda = R.string.relatorio_total_investido_ajuda,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Cartao(R.string.relatorio_produtos, relatorio.quantidadeProdutos.toString(), Modifier.weight(1f))
            Cartao(R.string.relatorio_itens, relatorio.totalItens.toString(), Modifier.weight(1f))
        }
    }
}

// O número principal de um bloco: maior que os outros.
@Composable
private fun CartaoDestaque(rotulo: Int, valor: String, ajuda: Int? = null) {
    CartaoApp(Modifier.fillMaxWidth()) {
        Column(Modifier.semantics(mergeDescendants = true) {}.padding(Espaco.Medio)) {
            Text(
                stringResource(rotulo),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(valor, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            if (ajuda != null) {
                Text(
                    stringResource(ajuda),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun Cartao(rotulo: Int, valor: String, modifier: Modifier = Modifier) {
    CartaoApp(modifier.fillMaxWidth()) {
        // O rótulo e o valor são lidos juntos.
        Column(Modifier.semantics(mergeDescendants = true) {}.padding(Espaco.Medio)) {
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
        Row(Modifier.fillMaxWidth().padding(Espaco.Medio), verticalAlignment = Alignment.CenterVertically) {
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
