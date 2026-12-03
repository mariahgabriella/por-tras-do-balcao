package com.example.portrasdobalcao.ui.features.compras

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.StatusPedido
import com.example.portrasdobalcao.ui.UiState
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.ui.components.EstadoTela
import com.example.portrasdobalcao.ui.components.MenuOpcoes
import com.example.portrasdobalcao.util.formatarCentavos
import com.example.portrasdobalcao.util.formatarDataHora

@get:StringRes
val StatusPedido.rotulo: Int
    get() = when (this) {
        StatusPedido.RASCUNHO -> R.string.pedido_rascunho
        StatusPedido.ENVIADO -> R.string.pedido_enviado
        StatusPedido.RECEBIDO -> R.string.pedido_recebido
        StatusPedido.CANCELADO -> R.string.pedido_cancelado
    }

/*
 * O que faz: lista os pedidos e começa um novo escolhendo o fornecedor.
 * Por que existe: é a entrada das compras.
 * O que quebra se sumir: a rota de compras fica sem tela.
 */
@Composable
fun ComprasScreen(
    estado: UiState<ListaCompras>,
    onVoltar: () -> Unit,
    onReposicao: () -> Unit,
    onNovo: (String) -> Unit,
    onAbrir: (String) -> Unit,
    onTentarDeNovo: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraTopo(titulo = stringResource(R.string.compras_titulo), onVoltar = onVoltar) },
    ) { padding ->
        EstadoTela(
            estado = estado,
            textoVazio = stringResource(R.string.compras_vazio),
            modifier = Modifier.padding(padding),
            onTentarDeNovo = onTentarDeNovo,
        ) { lista ->
            val ativos = lista.fornecedores.filter { it.ativo }
            LazyColumn(
                Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    OutlinedButton(onClick = onReposicao, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.reposicao_titulo))
                    }
                }
                item {
                    if (ativos.isEmpty()) {
                        Text(stringResource(R.string.compras_sem_fornecedor))
                    } else {
                        // Escolher o fornecedor já abre o pedido novo.
                        MenuOpcoes(
                            rotulo = stringResource(R.string.compras_novo),
                            opcoes = ativos.map { it.id to it.nome },
                            selecionado = null,
                            onSelecionar = onNovo,
                        )
                    }
                }
                if (lista.pedidos.isEmpty()) {
                    item { Text(stringResource(R.string.compras_vazio)) }
                }
                items(lista.pedidos, key = { it.id }) { pedido ->
                    CartaoApp(Modifier.fillMaxWidth(), onClick = { onAbrir(pedido.id) }) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                lista.fornecedores.firstOrNull { it.id == pedido.fornecedorId }?.nome ?: "—",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                "${stringResource(pedido.status.rotulo)} · ${formatarCentavos(pedido.totalCentavos)}"
                            )
                            Text(formatarDataHora(pedido.criadoEm), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
