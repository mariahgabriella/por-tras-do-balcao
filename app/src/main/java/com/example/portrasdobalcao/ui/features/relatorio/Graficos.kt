package com.example.portrasdobalcao.ui.features.relatorio

import androidx.compose.foundation.layout.Arrangement
import com.example.portrasdobalcao.ui.theme.Espaco
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.usecase.ReceitaDoDia
import com.example.portrasdobalcao.ui.components.ColunaGrafico
import com.example.portrasdobalcao.ui.components.GraficoColunas
import com.example.portrasdobalcao.util.formatarCentavos
import com.example.portrasdobalcao.util.formatarDia

// Receita de cada dia: gráfico e a mesma informação em lista.
@Composable
fun GraficoReceita(dias: List<ReceitaDoDia>) {
    val colunas = dias.map { ColunaGrafico(formatarDia(it.dia), it.receitaCentavos) }
    var listaAberta by rememberSaveable { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(Espaco.Minimo)) {
        GraficoColunas(colunas, resumo(R.string.relatorio_grafico_receita, colunas))
        colunas.forEach {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(it.rotulo)
                Text(formatarCentavos(it.centavos))
            }
        }
    }
}

// Investido por categoria; a lista por categoria vem logo abaixo na tela.
@Composable
fun GraficoCategorias(categorias: List<CategoriaRelatorio>) {
    val semCategoria = stringResource(R.string.relatorio_sem_categoria)
    val colunas = categorias.map {
        ColunaGrafico(it.nome.ifEmpty { semCategoria }, it.resultado.investidoCentavos)
    }
    GraficoColunas(colunas, resumo(R.string.relatorio_grafico_categorias, colunas))
}

// Diz o maior valor e o total.
@Composable
private fun resumo(titulo: Int, colunas: List<ColunaGrafico>): String {
    val maior = colunas.maxByOrNull { it.centavos } ?: return stringResource(titulo)
    return stringResource(
        R.string.relatorio_grafico_resumo,
        stringResource(titulo),
        maior.rotulo,
        formatarCentavos(maior.centavos),
        formatarCentavos(colunas.sumOf { it.centavos }),
    )
}
