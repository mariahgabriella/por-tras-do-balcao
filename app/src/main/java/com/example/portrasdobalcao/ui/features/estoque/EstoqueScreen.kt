package com.example.portrasdobalcao.ui.features.estoque

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.statusDoEstoque
import com.example.portrasdobalcao.domain.podeGerirCatalogo
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.BotaoEscanear
import com.example.portrasdobalcao.ui.components.CardProduto
import com.example.portrasdobalcao.ui.components.ChipApp
import com.example.portrasdobalcao.ui.components.EstadoTela
import com.example.portrasdobalcao.ui.components.MenuOpcoes
import com.example.portrasdobalcao.ui.components.SeloStatus
import com.example.portrasdobalcao.ui.components.rotulo

/*
 * O que faz: mostra o saldo de cada produto, por local ou no total, com + e − para 1 unidade.
 * Por que existe: é a aba Estoque.
 * O que quebra se sumir: não há onde consultar nem movimentar o estoque.
 */
@Composable
fun EstoqueScreen(
    estado: EstoqueUiState,
    avisos: SnackbarHostState,
    onFiltrosChange: (FiltrosEstoque) -> Unit,
    onItemClick: (ItemEstoque) -> Unit,
    onUmaUnidade: (ItemEstoque, Boolean) -> Unit,
    onDesfazer: (AvisoEstoque.Feito) -> Unit,
    onAvisoConsumido: () -> Unit,
    onHistorico: () -> Unit,
    onInventario: () -> Unit,
    onCompras: () -> Unit,
    onTentarDeNovo: () -> Unit,
) {
    val contexto = LocalContext.current
    // O aviso do + ou − mostra o que mudou; só a entrada ou saída feita tem Desfazer.
    LaunchedEffect(estado.aviso) {
        when (val aviso = estado.aviso ?: return@LaunchedEffect) {
            is AvisoEstoque.Falhou -> avisos.showSnackbar(contexto.getString(aviso.mensagem))
            is AvisoEstoque.Feito -> {
                val texto = contexto.getString(
                    if (aviso.entrada) R.string.estoque_aviso_entrada else R.string.estoque_aviso_saida,
                    aviso.produto.nome,
                )
                val resultado = avisos.showSnackbar(
                    message = texto,
                    actionLabel = contexto.getString(R.string.principal_desfazer),
                    duration = SnackbarDuration.Long,
                )
                if (resultado == SnackbarResult.ActionPerformed) onDesfazer(aviso)
            }
        }
        onAvisoConsumido()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(avisos) },
        topBar = {
            BarraTopo(
                titulo = stringResource(R.string.titulo_estoque),
                acoes = {
                    IconButton(onClick = onHistorico) {
                        Icon(Icons.Outlined.History, stringResource(R.string.historico_titulo))
                    }
                    BotaoEscanear { onFiltrosChange(estado.filtros.copy(codigo = it)) }
                    // Compras e conferência são só para quem gere o catálogo.
                    if (estado.papel.podeGerirCatalogo()) MenuMais(onCompras, onInventario)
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
                items(itens, key = { it.produto.id }) { item ->
                    LinhaEstoque(
                        item,
                        porLocal = estado.filtros.localId != null,
                        onClick = { onItemClick(item) },
                        onUmaUnidade = { onUmaUnidade(item, it) },
                    )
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

// Menu "Mais" da barra: o que se usa pouco.
@Composable
private fun MenuMais(onCompras: () -> Unit, onInventario: () -> Unit) {
    var aberto by rememberSaveable { mutableStateOf(false) }
    Box {
        IconButton(onClick = { aberto = true }) {
            Icon(Icons.Default.MoreVert, stringResource(R.string.comum_mais))
        }
        DropdownMenu(expanded = aberto, onDismissRequest = { aberto = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.compras_titulo)) },
                onClick = { aberto = false; onCompras() },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.inventario_titulo)) },
                onClick = { aberto = false; onInventario() },
            )
        }
    }
}

// Seletor de local (só com mais de um), estoque baixo e o código lido.
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Filtros(estado: EstoqueUiState, onChange: (FiltrosEstoque) -> Unit) {
    val filtros = estado.filtros
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
        OutlinedTextField(
            value = filtros.busca,
            onValueChange = { onChange(filtros.copy(busca = it)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            placeholder = { Text(stringResource(R.string.principal_buscar)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChipApp(
                rotulo = stringResource(R.string.estoque_so_baixo),
                selecionado = filtros.soEstoqueBaixo,
                onClick = { onChange(filtros.copy(soEstoqueBaixo = !filtros.soEstoqueBaixo)) },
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

// Card do produto: foto, nome, selo de situação e, à direita, − saldo +.
@Composable
private fun LinhaEstoque(
    item: ItemEstoque,
    porLocal: Boolean,
    onClick: () -> Unit,
    onUmaUnidade: (Boolean) -> Unit,
) {
    val produto = item.produto
    // O aviso de mínimo vale para o total da loja; no filtro por local, a linha mostra o total ao lado.
    val minimo = stringResource(R.string.estoque_minimo, produto.quantidadeMinima)
    CardProduto(
        produto = produto,
        informacao = if (porLocal) {
            "$minimo · " + stringResource(R.string.estoque_total_da_loja, produto.quantidadeTotal)
        } else {
            minimo
        },
        onClick = onClick,
        selo = { SeloStatus(statusDoEstoque(produto.quantidadeTotal, produto.quantidadeMinima)) },
        fim = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onUmaUnidade(false) }, enabled = item.saldo > 0) {
                    Icon(Icons.Default.Remove, stringResource(R.string.estoque_tirar_um, produto.nome))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(item.saldo.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        stringResource(produto.unidade.rotulo),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = { onUmaUnidade(true) }) {
                    Icon(Icons.Default.Add, stringResource(R.string.estoque_por_um, produto.nome))
                }
            }
        },
    )
}
