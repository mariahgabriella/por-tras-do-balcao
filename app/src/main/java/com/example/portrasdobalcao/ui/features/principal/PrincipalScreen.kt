package com.example.portrasdobalcao.ui.features.principal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarResult
import androidx.compose.ui.platform.LocalContext
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.usecase.GrupoProduto
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.TextButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.podeGerirCatalogo
import com.example.portrasdobalcao.domain.podeVerCusto
import com.example.portrasdobalcao.domain.podeVerCusto
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.BotaoEscanear
import com.example.portrasdobalcao.ui.components.EstadoTela

/*
 * O que faz: lista os produtos da loja com busca.
 * Por que existe: é a tela inicial do app.
 * O que quebra se sumir: a aba Produtos fica sem tela.
 */
@Composable
fun PrincipalScreen(
    estado: PrincipalUiState,
    onBuscaChange: (String) -> Unit,
    onNovoProduto: () -> Unit,
    onEditarProduto: (String) -> Unit,
    onAbrirRelatorio: () -> Unit,
    onFiltrosChange: (Filtros) -> Unit,
    onArquivar: (Produto) -> Unit,
    onRestaurar: (String) -> Unit,
    onSnackbarConsumida: () -> Unit,
    onAlternarGrupo: (String) -> Unit,
    onTentarDeNovo: () -> Unit,
) {
    val avisos = remember { SnackbarHostState() }
    val contexto = LocalContext.current

    LaunchedEffect(estado.snackbar) {
        when (val aviso = estado.snackbar ?: return@LaunchedEffect) {
            SnackbarProduto.Salvo -> avisos.showSnackbar(contexto.getString(R.string.principal_salvo))
            is SnackbarProduto.Arquivado -> {
                val resultado = avisos.showSnackbar(
                    message = contexto.getString(R.string.principal_arquivado, aviso.nome),
                    actionLabel = contexto.getString(R.string.principal_desfazer),
                    duration = SnackbarDuration.Long,
                )
                if (resultado == SnackbarResult.ActionPerformed) onRestaurar(aviso.id)
            }
        }
        onSnackbarConsumida()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BarraTopo(
                titulo = stringResource(R.string.principal_titulo),
                acoes = {
                    if (estado.papel.podeVerCusto()) {
                        IconButton(onClick = onAbrirRelatorio) {
                            Icon(
                                Icons.Outlined.BarChart,
                                contentDescription = stringResource(R.string.principal_relatorio),
                            )
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(avisos) },
        floatingActionButton = {
            if (estado.papel.podeGerirCatalogo()) {
                FloatingActionButton(
                    onClick = onNovoProduto,
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                ) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.principal_novo))
                }
            }
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            CampoBusca(valor = estado.busca, onValorChange = onBuscaChange)
            Spacer(Modifier.height(8.dp))
            FiltrosProdutos(estado.filtros, estado.categorias, estado.papel.podeVerCusto(), onFiltrosChange)
            EstadoTela(
                estado = estado.tela,
                textoVazio = stringResource(R.string.principal_vazio),
                onTentarDeNovo = onTentarDeNovo,
            ) { itens ->
                if (itens.isEmpty()) {
                    Text(
                        if (estado.busca.isBlank()) {
                            stringResource(R.string.principal_filtro_vazio)
                        } else {
                            stringResource(R.string.principal_sem_resultado, estado.busca.trim())
                        },
                        Modifier.fillMaxWidth().padding(24.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(top = 8.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (estado.papel.podeGerirCatalogo()) {
                            item {
                                Text(
                                    stringResource(R.string.principal_dica),
                                    Modifier.fillMaxWidth(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                        items(itens, key = { it.produto.id }) { item ->
                            val podeGerir = estado.papel.podeGerirCatalogo()
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ItemProduto(
                                    item = item,
                                    podeGerir = podeGerir,
                                    verCusto = estado.papel.podeVerCusto(),
                                    onClick = { onEditarProduto(item.produto.id) },
                                    onArquivar = { onArquivar(item.produto) },
                                    onRestaurar = { onRestaurar(item.produto.id) },
                                )
                                if (item.grupo.ehPai) {
                                    TextButton(onClick = { onAlternarGrupo(item.produto.id) }) {
                                        val rotulo = if (item.expandido) {
                                            R.string.variacao_ocultar
                                        } else {
                                            R.string.variacao_mostrar
                                        }
                                        Text(stringResource(rotulo, item.grupo.variacoes.size))
                                    }
                                }
                                if (item.expandido) {
                                    item.grupo.variacoes.forEach { variacao ->
                                        Box(Modifier.padding(start = 24.dp)) {
                                            ItemProduto(
                                                item = ItemProdutoUi(GrupoProduto(variacao), item.categoria),
                                                podeGerir = podeGerir,
                                                verCusto = estado.papel.podeVerCusto(),
                                                onClick = { onEditarProduto(variacao.id) },
                                                onArquivar = { onArquivar(variacao) },
                                                onRestaurar = { onRestaurar(variacao.id) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CampoBusca(valor: String, onValorChange: (String) -> Unit) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValorChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        placeholder = { Text(stringResource(R.string.principal_buscar)) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        // O código lido vira o texto da busca.
        trailingIcon = { BotaoEscanear(onLido = onValorChange) },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        ),
    )
}
