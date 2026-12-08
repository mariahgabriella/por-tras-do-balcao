package com.example.portrasdobalcao.ui.features.relatorio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.model.ProdutoItem
import com.example.portrasdobalcao.ui.UiState
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.ui.theme.PorTrasDoBalcaoTheme
import com.example.portrasdobalcao.util.formatarMoeda

@Composable
fun RelatorioScreen(
    estado: RelatorioUiState,
    onVoltar: () -> Unit,
    onTentarDeNovo: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            // Como no print, a seta de voltar fica à direita do título.
            BarraTopo(
                titulo = stringResource(R.string.relatorio_titulo),
                acoes = {
                    IconButton(onClick = onVoltar) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.comum_voltar),
                        )
                    }
                },
            )
        },
    ) { padding ->
        EstadoTela(
            estado = estado.tela,
            textoVazio = stringResource(R.string.relatorio_vazio),
            modifier = Modifier.padding(padding),
            onTentarDeNovo = onTentarDeNovo,
        ) { relatorio ->
            Conteudo(relatorio, analises, Modifier.padding(padding).fillMaxSize()) {
                // "Tudo" não entra: o relatório sempre tem um período.
                FiltroPeriodo(estado.periodo, onPeriodoChange, OpcaoPeriodo.entries - OpcaoPeriodo.TUDO)
            }
        }
    }
}

@Composable
private fun Conteudo(
    relatorio: Relatorio,
    analises: List<Pair<Int, () -> Unit>>,
    modifier: Modifier,
    filtro: @Composable () -> Unit,
) {
    LazyColumn(
        modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "periodo") { filtro() }
        item { Cartoes(relatorio) }
        items(analises) { (rotulo, abrir) ->
            OutlinedButton(onClick = abrir, modifier = Modifier.fillMaxWidth()) { Text(stringResource(rotulo)) }
        }
    }
}

@Composable
private fun CartaoNumero(rotulo: String, valor: String, modifier: Modifier = Modifier) {
    CartaoApp(modifier) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(valor, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(rotulo, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ItemRelatorio(item: ProdutoItem) {
    CartaoApp(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(item.nome, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "${item.quantidade} unid.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(formatarMoeda(item.subtotal), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
    }
}
