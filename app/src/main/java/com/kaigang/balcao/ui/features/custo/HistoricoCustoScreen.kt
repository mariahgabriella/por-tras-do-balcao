package com.kaigang.balcao.ui.features.custo

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.foundation.layout.Arrangement
import com.kaigang.balcao.ui.theme.Espaco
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kaigang.balcao.R
import com.kaigang.balcao.ui.UiState
import com.kaigang.balcao.ui.components.BarraTopo
import com.kaigang.balcao.ui.components.CartaoApp
import com.kaigang.balcao.ui.components.EstadoTela
import com.kaigang.balcao.util.formatarCentavos
import com.kaigang.balcao.util.formatarDataHora
import com.kaigang.balcao.util.formatarPercentual

/*
 * O que faz: lista os custos que o produto já teve.
 * Por que existe: mostra como o preço de compra mudou.
 * O que quebra se sumir: o histórico de custo fica invisível.
 */
@Composable
fun HistoricoCustoScreen(
    estado: UiState<List<LinhaCusto>>,
    onVoltar: () -> Unit,
    onTentarDeNovo: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraTopo(titulo = stringResource(R.string.custo_titulo), onVoltar = onVoltar) },
    ) { padding ->
        EstadoTela(
            estado = estado,
            textoVazio = stringResource(R.string.custo_vazio),
            modifier = Modifier.padding(padding),
            onTentarDeNovo = onTentarDeNovo,
        ) { linhas ->
            LazyColumn(
                Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(Espaco.Medio),
                verticalArrangement = Arrangement.spacedBy(Espaco.Pequeno),
            ) {
                items(linhas, key = { it.registro.id }) { linha ->
                    CartaoApp(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(Espaco.Medio)) {
                            Text(
                                formatarCentavos(linha.registro.custoCentavos),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(fraseDaMudanca(linha))
                            Text(
                                "${formatarDataHora(linha.registro.criadoEm)} · ${linha.usuario}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
        }
    }
}

// Diz o que aconteceu com o custo em relação ao anterior: "Subiu R$ 0,50 (12,5%)".
@Composable
private fun fraseDaMudanca(linha: LinhaCusto): String {
    val diferenca = linha.diferencaCentavos ?: return stringResource(R.string.custo_primeiro)
    val percentual = linha.variacao?.let { formatarPercentual(kotlin.math.abs(it)) }.orEmpty()
    return when {
        diferenca > 0 -> stringResource(R.string.custo_subiu, formatarCentavos(diferenca), percentual)
        diferenca < 0 -> stringResource(R.string.custo_baixou, formatarCentavos(-diferenca), percentual)
        else -> stringResource(R.string.custo_igual)
    }
}
