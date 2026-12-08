package com.example.portrasdobalcao.ui.features.relatorio

import androidx.compose.foundation.layout.Arrangement
import com.example.portrasdobalcao.ui.theme.Espaco
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.EscolhaPeriodo
import com.example.portrasdobalcao.domain.model.OpcaoPeriodo
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.EstadoTela
import com.example.portrasdobalcao.ui.components.FiltroPeriodo

/*
 * O que faz: mostra o investido, as vendas do período e os produtos por valor.
 * Por que existe: é a aba Relatório.
 * O que quebra se sumir: a aba fica sem tela.
 */
@Composable
fun RelatorioScreen(
    estado: RelatorioUiState,
    onPeriodoChange: (EscolhaPeriodo) -> Unit,
    onTentarDeNovo: () -> Unit,
    // Telas de detalhe: texto do botão e o que abrir.
    analises: List<Pair<Int, () -> Unit>>,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraTopo(titulo = stringResource(R.string.relatorio_titulo)) },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                // "Tudo" não entra: o relatório sempre tem um período.
                FiltroPeriodo(
                    estado.periodo,
                    onPeriodoChange,
                    OpcaoPeriodo.entries - OpcaoPeriodo.TUDO,
                )
            }
            EstadoTela(
                estado = estado.tela,
                textoVazio = stringResource(R.string.relatorio_vazio),
                onTentarDeNovo = onTentarDeNovo,
            ) { relatorio -> Conteudo(relatorio, analises) }
        }
    }
}

@Composable
private fun Conteudo(relatorio: Relatorio, analises: List<Pair<Int, () -> Unit>>) {
    LazyColumn(
        modifier,
        contentPadding = PaddingValues(Espaco.Medio),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Cartoes(relatorio) }
        items(analises) { (rotulo, abrir) ->
            OutlinedButton(onClick = abrir, modifier = Modifier.fillMaxWidth()) { Text(stringResource(rotulo)) }
        }
        if (relatorio.resumo.receitaCentavos > 0) {
            item { Titulo(R.string.relatorio_grafico_receita) }
            item { GraficoReceita(relatorio.receitaPorDia) }
        }
        if (relatorio.categorias.isNotEmpty()) {
            item { Titulo(R.string.relatorio_por_categoria) }
            item { GraficoCategorias(relatorio.categorias) }
            items(relatorio.categorias, key = { "cat-${it.resultado.categoriaId}" }) { ItemCategoriaRelatorio(it) }
        }
        item { Titulo(R.string.relatorio_por_valor) }
        items(relatorio.porValor, key = { it.id }) { ItemPorValor(it) }
    }
}

@Composable
private fun Titulo(texto: Int) {
    Text(
        stringResource(texto),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = Espaco.Pequeno),
    )
}
