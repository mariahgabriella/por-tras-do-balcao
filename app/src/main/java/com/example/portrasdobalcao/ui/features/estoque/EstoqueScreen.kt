package com.example.portrasdobalcao.ui.features.estoque

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.FilterChip
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.model.ProdutoItem
import com.example.portrasdobalcao.model.ResultadoOperacao
import com.example.portrasdobalcao.model.TipoMovimentacao
import com.example.portrasdobalcao.ui.UiState
import com.example.portrasdobalcao.ui.mensagemRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EstoqueScreen(
    estado: EstoqueUiState,
    avisos: SnackbarHostState,
    onFiltrosChange: (FiltrosEstoque) -> Unit,
    onItemClick: (ItemEstoque) -> Unit,
    onHistorico: () -> Unit,
    onInventario: () -> Unit,
    onCompras: () -> Unit,
    onTentarDeNovo: () -> Unit,
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(estado.resultado) {
        val res = estado.resultado ?: return@LaunchedEffect
        val msg = when (res) {
            ResultadoOperacao.Sucesso -> context.getString(R.string.movimentacao_sucesso)
            ResultadoOperacao.QuantidadeInvalida -> context.getString(R.string.quantidade_invalida)
            is ResultadoOperacao.EstoqueInsuficiente -> context.getString(R.string.erro_estoque_insuficiente)
            ResultadoOperacao.Erro -> "Erro ao realizar operação"
        }
        snackbarHostState.showSnackbar(msg)
        onResultadoConsumido()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(avisos) },
        topBar = {
            BarraTopo(
                titulo = stringResource(R.string.titulo_estoque),
                acoes = {
                    // Compras e inventário são só para quem gere o catálogo.
                    if (estado.papel.podeGerirCatalogo()) {
                        IconButton(onClick = onCompras) {
                            Icon(Icons.Outlined.ShoppingCart, stringResource(R.string.compras_titulo))
                        }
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
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = estado.filtroApenasBaixo,
                    onCheckedChange = onFiltroBaixoChange
                )
                Text("Ver apenas estoque baixo", modifier = Modifier.clickable { onFiltroBaixoChange(!estado.filtroApenasBaixo) })
            }

            // O que faz: desenha a tela de estoque de acordo com o UiState atual.
            // Por que existe: cada estado precisa de um desenho diferente, e o estoque baixo precisa de um filtro por cima.
            // O que quebra se sumir: a tela volta a decidir o que desenhar com if/else soltos, sem o compilador avisar se esquecer um caso.
            when (val atual = estado.tela) {
                is UiState.Carregando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }

                is UiState.Erro -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(atual.erro.mensagemRes()))
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = onTentarDeNovo) { Text("Tentar de novo") }
                    }
                }

                is UiState.Vazio -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Nenhum produto encontrado.")
                }

                is UiState.Sucesso -> {
                    if (estado.listaFiltrada.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Nenhum produto encontrado.")
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(estado.listaFiltrada) { item ->
                                ItemEstoque(item = item, onClick = { onItemClick(item) })
                            }
                        }
                    }
                }
            }
        }
    }

    if (estado.produtoEmMovimentacao != null) {
        DialogoMovimentacao(
            produto = estado.produtoEmMovimentacao,
            tipo = estado.tipoMovimentacao,
            quantidade = estado.quantidadeInput,
            onTipoChange = onTipoChange,
            onQuantidadeChange = onQuantidadeChange,
            onFechar = onFecharMovimentacao,
            onConfirmar = onConfirmar
        )
    }
}

@Composable
private fun ItemEstoque(item: ProdutoItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.nome,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                if (item.estoqueBaixo) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFD32F2F))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        stringResource(R.string.estoque_baixo),
                        color = Color(0xFFD32F2F),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Qtd. Atual: ${item.quantidade}", style = MaterialTheme.typography.bodyMedium)
                Text("Mínimo: ${item.quantidadeMinima}", style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { item.progressoEstoque },
                modifier = Modifier.fillMaxWidth(),
                color = if (item.estoqueBaixo) Color(0xFFD32F2F) else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}

@Composable
private fun DialogoMovimentacao(
    produto: ProdutoItem,
    tipo: TipoMovimentacao,
    quantidade: String,
    onTipoChange: (TipoMovimentacao) -> Unit,
    onQuantidadeChange: (String) -> Unit,
    onFechar: () -> Unit,
    onConfirmar: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onFechar,
        title = { Text("Movimentar Estoque") },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(produto.nome, fontWeight = FontWeight.Bold)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = tipo == TipoMovimentacao.ENTRADA,
                        onClick = { onTipoChange(TipoMovimentacao.ENTRADA) },
                        label = { Text("Entrada") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = tipo == TipoMovimentacao.SAIDA,
                        onClick = { onTipoChange(TipoMovimentacao.SAIDA) },
                        label = { Text("Saída") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = quantidade,
                    onValueChange = onQuantidadeChange,
                    label = { Text("Quantidade") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = onConfirmar, enabled = quantidade.isNotBlank()) {
                Text("Confirmar")
            }
        },
        dismissButton = {
            TextButton(onClick = onFechar) {
                Text("Cancelar")
            }
        }
    )
}
