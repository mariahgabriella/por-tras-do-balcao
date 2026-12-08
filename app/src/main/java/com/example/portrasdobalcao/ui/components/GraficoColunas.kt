package com.example.portrasdobalcao.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.common.ProvideVicoTheme
import com.patrykandpatrick.vico.compose.m3.common.rememberM3VicoTheme
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.core.cartesian.data.columnSeries

// Um valor do gráfico, em centavos, com o nome que aparece embaixo.
data class ColunaGrafico(val rotulo: String, val centavos: Long)

/*
 * O que faz: desenha um gráfico de colunas em reais.
 * Por que existe: receita por dia e investido por categoria usam o mesmo desenho.
 * O que quebra se sumir: o Relatório fica sem gráficos.
 */
@Composable
fun GraficoColunas(
    colunas: List<ColunaGrafico>,
    // Resumo lido pelo leitor de tela no lugar do desenho.
    descricao: String,
    modifier: Modifier = Modifier,
) {
    if (colunas.isEmpty()) return
    val modelo = remember { CartesianChartModelProducer() }
    LaunchedEffect(colunas) {
        modelo.runTransaction { columnSeries { series(colunas.map { it.centavos / 100.0 }) } }
    }
    // A biblioteca não aceita rótulo vazio.
    val rotulos = CartesianValueFormatter { _, x, _ ->
        colunas.getOrNull(x.toInt())?.rotulo?.ifBlank { "—" } ?: "—"
    }
    ProvideVicoTheme(rememberM3VicoTheme()) {
        CartesianChartHost(
            chart = rememberCartesianChart(
                rememberColumnCartesianLayer(),
                startAxis = VerticalAxis.rememberStart(),
                bottomAxis = HorizontalAxis.rememberBottom(valueFormatter = rotulos),
            ),
            modelProducer = modelo,
            modifier = modifier
                .fillMaxWidth()
                .height(220.dp)
                .clearAndSetSemantics { contentDescription = descricao },
        )
    }
}
