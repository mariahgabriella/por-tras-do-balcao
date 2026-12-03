package com.example.portrasdobalcao.ui.features.estoque

import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.podeGerirCatalogo
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.BotaoEscanear
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.ui.components.EstadoTela
import com.example.portrasdobalcao.ui.components.MenuOpcoes
import com.example.portrasdobalcao.ui.components.SeloStatus
import com.example.portrasdobalcao.ui.components.rotulo

/*
 * O que faz: mostra o saldo de cada produto, por local ou no total.
 * Por que existe: é a aba Estoque.
 * O que quebra se sumir: não há onde consultar nem movimentar o estoque.
 */
@Composable
fun EstoqueScreen(
    estado: EstoqueUiState,
    onFiltrosChange: (FiltrosEstoque) -> Unit,
    onItemClick: (ItemEstoque) -> Unit,
    onHistorico: () -> Unit,
    onInventario: () -> Unit,
    onTentarDeNovo: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BarraTopo(
                titulo = stringResource(R.string.titulo_estoque),
                acoes = {
                    // Inventário é só para quem gere o catálogo.
                    if (estado.papel.podeGerirCatalogo()) {
                        IconButton(onClick = onInventario) {
                            Icon(Icons.Outlined.Checklist, stringResource(R.string.inventario_titulo))
                        }
                    }
                    IconButton(onClick = onHistorico) {
                        Icon(Icons.Outlined.History, stringResource(R.string.historico_titulo))
                    }
                    BotaoEscanear { onFiltrosChange(estado.filtros.copy(codigo = it)) }
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            Filtros(estado, onFiltrosChange)
            EstadoTela(
                estado = estado.tela,
                textoVazio = stringResource(R.string.estoque_vazio),
                onTentarDeNovo = onTentarDeNovo,
            ) { itens ->
                if (itens.isEmpty()) {
                    Text(stringResource(R.string.estoque_sem_resultado), Modifier.padding(24.dp))
                }
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(itens, key = { it.produto.id }) { item ->
                        LinhaEstoque(item, onClick = { onItemClick(item) })
                    }
                }
            }
        }
    }
}

// Seletor de local (só com mais de um), estoque baixo e o código lido.
@Composable
private fun Filtros(estado: EstoqueUiState, onChange: (FiltrosEstoque) -> Unit) {
    val filtros = estado.filtros
    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        if (estado.locais.size > 1) {
            val todos: String? = null
            MenuOpcoes(
                rotulo = stringResource(R.string.estoque_local),
                opcoes = listOf(todos to stringResource(R.string.estoque_todos_locais)) +
                    estado.locais.map { it.id as String? to it.nome },
                selecionado = filtros.localId,
                onSelecionar = { onChange(filtros.copy(localId = it)) },
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = filtros.soEstoqueBaixo,
                onClick = { onChange(filtros.copy(soEstoqueBaixo = !filtros.soEstoqueBaixo)) },
                label = { Text(stringResource(R.string.estoque_so_baixo)) },
            )
            filtros.codigo?.let { codigo ->
                // O "✕" não diz nada em voz alta.
                val remover = stringResource(R.string.estoque_remover_codigo, codigo)
                InputChip(
                    modifier = Modifier.semantics { contentDescription = remover },
                    selected = true,
                    onClick = { onChange(filtros.copy(codigo = null)) },
                    label = { Text(stringResource(R.string.estoque_codigo_lido, codigo)) },
                )
            }
        }
    }
}

@Composable
private fun LinhaEstoque(item: ItemEstoque, onClick: () -> Unit) {
    val produto = item.produto
    CartaoApp(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(produto.nome, style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.estoque_minimo, produto.quantidadeMinima),
                    style = MaterialTheme.typography.bodySmall,
                )
                if (produto.estoqueBaixo) SeloStatus(com.example.portrasdobalcao.domain.model.StatusEstoque.ACABANDO)
            }
            Text(
                "${item.saldo} ${stringResource(produto.unidade.rotulo)}",
                style = MaterialTheme.typography.titleLarge,
            )
        }
    }
}
