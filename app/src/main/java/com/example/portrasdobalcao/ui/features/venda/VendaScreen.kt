package com.example.portrasdobalcao.ui.features.venda

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.BotaoEscanear
import com.example.portrasdobalcao.ui.components.CampoComRotulo
import com.example.portrasdobalcao.ui.components.MenuOpcoes
import com.example.portrasdobalcao.util.formatarCentavos

/*
 * O que faz: desenha o carrinho, a busca e o total.
 * Por que existe: é a aba Vender.
 * O que quebra se sumir: a aba fica sem tela.
 */
@Composable
fun VendaScreen(
    estado: VendaUiState,
    onBuscaChange: (String) -> Unit,
    onCodigoLido: (String) -> Unit,
    onAdicionar: (Produto) -> Unit,
    onAlterar: (LinhaCarrinho) -> Unit,
    onRemover: (String) -> Unit,
    onLocalChange: (String) -> Unit,
    onMensagemConsumida: () -> Unit,
    onFinalizar: () -> Unit,
    onHistorico: () -> Unit,
) {
    val avisos = remember { SnackbarHostState() }
    val mensagem = estado.mensagem?.let { stringResource(it) }
    LaunchedEffect(mensagem) {
        if (mensagem == null) return@LaunchedEffect
        onMensagemConsumida()
        avisos.showSnackbar(mensagem)
    }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(avisos) },
        topBar = {
            BarraTopo(
                titulo = stringResource(R.string.venda_titulo),
                acoes = {
                    IconButton(onClick = onHistorico) {
                        Icon(Icons.Outlined.History, stringResource(R.string.vendas_titulo))
                    }
                    BotaoEscanear(onCodigoLido)
                },
            )
        },
    ) { padding ->
        if (estado.carregando) {
            CircularProgressIndicator(Modifier.padding(padding).padding(24.dp))
            return@Scaffold
        }
        LazyColumn(
            Modifier.padding(padding).fillMaxSize().imePadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (estado.locais.size > 1) {
                        MenuOpcoes(
                            rotulo = stringResource(R.string.venda_local),
                            opcoes = estado.locais.map { it.id to it.nome },
                            selecionado = estado.localId,
                            onSelecionar = onLocalChange,
                        )
                    }
                    CampoComRotulo(
                        rotulo = stringResource(R.string.venda_buscar),
                        valor = estado.busca,
                        onValorChange = onBuscaChange,
                    )
                    estado.erro?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
                }
            }
            items(estado.encontrados, key = { "busca-${it.id}" }) { produto ->
                TextButton(onClick = { onAdicionar(produto) }, modifier = Modifier.fillMaxWidth()) {
                    Text("+ ${produto.nome}")
                }
            }
            if (estado.linhas.isEmpty()) {
                item { Text(stringResource(R.string.venda_carrinho_vazio)) }
            }
            items(estado.linhas, key = { it.produto.id }) { linha ->
                ItemCarrinho(linha, estado.localId, estado.podeEditarPreco, onAlterar, onRemover)
            }
            item {
                Text(
                    stringResource(R.string.pedido_total, formatarCentavos(estado.totalCentavos)),
                    style = MaterialTheme.typography.headlineSmall,
                )
            }
            item {
                // O erro aparece junto do botão, para não ficar escondido no topo.
                estado.erro?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
                Button(
                    onClick = onFinalizar,
                    enabled = estado.linhas.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.venda_finalizar))
                }
            }
        }
    }
}
