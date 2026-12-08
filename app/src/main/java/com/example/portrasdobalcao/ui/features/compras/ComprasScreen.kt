package com.example.portrasdobalcao.ui.features.compras

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.annotation.StringRes
import com.example.portrasdobalcao.ui.theme.Espaco
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.StatusPedido
import com.example.portrasdobalcao.ui.UiState
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.ui.components.EstadoTela
import com.example.portrasdobalcao.ui.components.BotaoPrimario
import com.example.portrasdobalcao.ui.components.BotaoSecundario
import com.example.portrasdobalcao.util.formatarCentavos
import com.example.portrasdobalcao.util.formatarDataHora

// "Novo pedido": o botão abre a lista de fornecedores, e escolher um já abre o pedido.
@Composable
private fun BotaoNovoPedido(fornecedores: List<Pair<String, String>>, onNovo: (String) -> Unit) {
    var aberto by rememberSaveable { mutableStateOf(false) }
    Box {
        BotaoPrimario(
            stringResource(R.string.compras_novo_pedido),
            { aberto = true },
            Modifier.fillMaxWidth(),
            icone = Icons.Default.Add,
        )
        DropdownMenu(expanded = aberto, onDismissRequest = { aberto = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.compras_novo), color = MaterialTheme.colorScheme.onSurfaceVariant) },
                onClick = {},
                enabled = false,
            )
            fornecedores.forEach { (id, nome) ->
                DropdownMenuItem(text = { Text(nome) }, onClick = { aberto = false; onNovo(id) })
            }
        }
    }
}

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
                contentPadding = PaddingValues(Espaco.Medio),
                verticalArrangement = Arrangement.spacedBy(Espaco.Pequeno),
            ) {
                item {
                    if (ativos.isEmpty()) {
                        Text(stringResource(R.string.compras_sem_fornecedor))
                    } else {
                        BotaoNovoPedido(ativos.map { it.id to it.nome }, onNovo)
                    }
                }
                item {
                    BotaoSecundario(stringResource(R.string.reposicao_titulo), onReposicao, Modifier.fillMaxWidth())
                }
                if (lista.pedidos.isEmpty()) {
                    item { Text(stringResource(R.string.compras_vazio)) }
                }
                items(lista.pedidos, key = { it.id }) { pedido ->
                    CartaoApp(Modifier.fillMaxWidth(), onClick = { onAbrir(pedido.id) }) {
                        Column(Modifier.padding(Espaco.Medio)) {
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
