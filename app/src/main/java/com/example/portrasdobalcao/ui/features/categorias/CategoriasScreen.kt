package com.example.portrasdobalcao.ui.features.categorias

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.Categoria
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.CampoComRotulo
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.ui.components.EstadoTela

/*
 * O que faz: lista as categorias com criar, renomear e remover.
 * Por que existe: é a tela Perfil → Categorias.
 * O que quebra se sumir: a rota de categorias fica sem tela.
 */
@Composable
fun CategoriasScreen(
    estado: CategoriasUiState,
    onVoltar: () -> Unit,
    onAbrirEdicao: (Categoria?) -> Unit,
    onNomeChange: (String) -> Unit,
    onSalvar: () -> Unit,
    onFechar: () -> Unit,
    onRemover: (ItemCategoria) -> Unit,
    onTentarDeNovo: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraTopo(titulo = stringResource(R.string.categorias_titulo), onVoltar = onVoltar) },
        floatingActionButton = {
            FloatingActionButton(onClick = { onAbrirEdicao(null) }) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.produto_nova_categoria))
            }
        },
    ) { padding ->
        EstadoTela(
            estado = estado.tela,
            textoVazio = stringResource(R.string.categorias_vazio),
            modifier = Modifier.padding(padding),
            onTentarDeNovo = onTentarDeNovo,
        ) { itens ->
            LazyColumn(
                Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(itens, key = { it.categoria.id }) { item ->
                    CartaoApp(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(start = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(item.categoria.nome, style = MaterialTheme.typography.titleMedium)
                                if (item.emUso) {
                                    Text(
                                        stringResource(R.string.categoria_em_uso),
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }
                            }
                            IconButton(onClick = { onAbrirEdicao(item.categoria) }) {
                                Icon(Icons.Outlined.Edit, stringResource(R.string.categoria_renomear))
                            }
                            // Só dá para remover o que nenhum produto usa.
                            IconButton(onClick = { onRemover(item) }, enabled = !item.emUso) {
                                Icon(Icons.Outlined.Delete, stringResource(R.string.comum_excluir))
                            }
                        }
                    }
                }
            }
        }
    }

    estado.edicao?.let { edicao ->
        val titulo =
            if (edicao.categoria == null) R.string.produto_nova_categoria else R.string.categoria_renomear
        AlertDialog(
            onDismissRequest = onFechar,
            title = { Text(stringResource(titulo)) },
            text = {
                CampoComRotulo(
                    rotulo = stringResource(R.string.produto_nome),
                    valor = edicao.nome,
                    onValorChange = onNomeChange,
                    isError = edicao.erro != null,
                    mensagemErro = edicao.erro?.let { stringResource(it) },
                )
            },
            confirmButton = { TextButton(onClick = onSalvar) { Text(stringResource(R.string.comum_salvar)) } },
            dismissButton = { TextButton(onClick = onFechar) { Text(stringResource(R.string.comum_cancelar)) } },
        )
    }
}
