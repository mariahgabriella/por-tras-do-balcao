package com.kaigang.balcao.ui.features.venda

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kaigang.balcao.R
import com.kaigang.balcao.ui.UiState
import com.kaigang.balcao.ui.components.BarraTopo
import com.kaigang.balcao.ui.components.BotaoSecundario
import com.kaigang.balcao.ui.components.CabecalhoDoDia
import com.kaigang.balcao.ui.components.CartaoApp
import com.kaigang.balcao.ui.components.EstadoTela
import com.kaigang.balcao.util.formatarCentavos
import com.kaigang.balcao.util.formatarHora
import com.kaigang.balcao.util.inicioDoDia

/*
 * O que faz: lista as vendas; tocar em uma mostra os itens.
 * Por que existe: é a tela de histórico de vendas.
 * O que quebra se sumir: a rota do histórico fica sem tela.
 */
@Composable
fun HistoricoVendasScreen(
    estado: UiState<ListaVendas>,
    onVoltar: () -> Unit,
    onCarregarMais: () -> Unit,
    onTentarDeNovo: () -> Unit,
) {
    var aberta by rememberSaveable { mutableStateOf<String?>(null) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraTopo(titulo = stringResource(R.string.vendas_titulo), onVoltar = onVoltar) },
    ) { padding ->
        EstadoTela(
            estado = estado,
            textoVazio = stringResource(R.string.vendas_vazio),
            modifier = Modifier.padding(padding),
            onTentarDeNovo = onTentarDeNovo,
        ) { lista ->
            LazyColumn(
                Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(Espaco.Medio),
                verticalArrangement = Arrangement.spacedBy(Espaco.Pequeno),
            ) {
                // Um título por dia, e o cartão mostra só a hora.
                lista.vendas.groupBy { inicioDoDia(it.venda.criadoEm) }.forEach { (dia, doDia) ->
                    item(key = "dia-$dia") { CabecalhoDoDia(dia) }
                    items(doDia, key = { it.venda.id }) { linha ->
                        val id = linha.venda.id
                        CartaoVenda(linha, aberta == id, lista.verCusto) {
                            aberta = if (aberta == id) null else id
                        }
                    }
                }
                if (lista.temMais) {
                    item {
                        BotaoSecundario(
                            stringResource(R.string.historico_carregar_mais),
                            onCarregarMais,
                            Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartaoVenda(linha: LinhaVenda, aberta: Boolean, verCusto: Boolean, onClick: () -> Unit) {
    val venda = linha.venda
    CartaoApp(Modifier.fillMaxWidth(), onClick = onClick) {
        Column(Modifier.padding(Espaco.Medio)) {
            Text(formatarCentavos(venda.totalCentavos), style = MaterialTheme.typography.titleMedium)
            Text(
                "${formatarHora(venda.criadoEm)} · ${linha.vendedor}",
                style = MaterialTheme.typography.bodySmall,
            )
            if (!aberta) return@Column
            venda.itens.forEach {
                Text("${it.quantidade} × ${it.nome} (${formatarCentavos(it.precoUnitarioCentavos)})")
            }
            if (verCusto) {
                // O lucro é o total menos o custo do que foi vendido.
                Text(
                    stringResource(
                        R.string.vendas_custo_lucro,
                        formatarCentavos(venda.custoTotalCentavos),
                        formatarCentavos(venda.totalCentavos - venda.custoTotalCentavos),
                    ),
                )
            }
        }
    }
}
