package com.example.portrasdobalcao.ui.features.analise

import androidx.compose.foundation.layout.Arrangement
import com.example.portrasdobalcao.ui.theme.Espaco
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.EscolhaPeriodo
import com.example.portrasdobalcao.domain.model.OpcaoPeriodo
import com.example.portrasdobalcao.ui.UiState
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.ui.components.EstadoTela
import com.example.portrasdobalcao.ui.components.FiltroPeriodo

// Uma linha pronta para mostrar.
data class LinhaAnalise(val id: String, val titulo: String, val detalhe: String, val destaque: String)

/*
 * O que faz: mostra uma análise: explicação de uma linha e a lista de produtos.
 * Por que existe: curva ABC, giro e parados têm o mesmo desenho.
 * O que quebra se sumir: as três telas de análise ficam sem desenho.
 */
@Composable
fun AnaliseScreen(
    titulo: String,
    explicacao: String,
    estado: UiState<List<LinhaAnalise>>,
    onVoltar: () -> Unit,
    onTentarDeNovo: () -> Unit,
    // Nulo quando a análise não usa período.
    periodo: EscolhaPeriodo? = null,
    onPeriodoChange: (EscolhaPeriodo) -> Unit = {},
    // Chamado ao voltar para a tela, para o período acompanhar a virada do dia.
    onVoltouParaATela: () -> Unit = {},
) {
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { onVoltouParaATela() }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraTopo(titulo = titulo, onVoltar = onVoltar) },
    ) { padding ->
        // A explicação e o período rolam com a lista, para sobrar espaço em paisagem.
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(Espaco.Medio),
            verticalArrangement = Arrangement.spacedBy(Espaco.Pequeno),
        ) {
            item(key = "cabecalho") {
                Column {
                    Text(explicacao, style = MaterialTheme.typography.bodySmall)
                    periodo?.let { FiltroPeriodo(it, onPeriodoChange, OpcaoPeriodo.entries - OpcaoPeriodo.TUDO) }
                }
            }
            EstadoTela(
                estado = estado,
                textoVazio = stringResource(R.string.analise_vazia),
                onTentarDeNovo = onTentarDeNovo,
            ) { linhas ->
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(linhas, key = { it.id }) { linha ->
                        CartaoApp(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                Text(linha.titulo, style = MaterialTheme.typography.titleSmall)
                                Text(linha.detalhe, style = MaterialTheme.typography.bodySmall)
                                Text(linha.destaque, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Linha(linha: LinhaAnalise) {
    CartaoApp(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(Espaco.Medio)) {
            Text(linha.titulo, style = MaterialTheme.typography.titleSmall)
            Text(linha.detalhe, style = MaterialTheme.typography.bodySmall)
            Text(linha.destaque, style = MaterialTheme.typography.titleMedium)
        }
    }
}
