package com.example.portrasdobalcao.ui.features.categorias

import androidx.compose.foundation.layout.Arrangement
import com.example.portrasdobalcao.ui.theme.Espaco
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.Categoria
import com.example.portrasdobalcao.ui.components.BotaoFlutuante
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.BotaoTexto
import com.example.portrasdobalcao.ui.components.DialogoConfirmacao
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
    var removendoId by rememberSaveable { mutableStateOf<String?>(null) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraTopo(titulo = stringResource(R.string.categorias_titulo), onVoltar = onVoltar) },
        floatingActionButton = {
            BotaoFlutuante(onClick = { onAbrirEdicao(null) }) {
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
                contentPadding = PaddingValues(start = Espaco.Medio, top = Espaco.Medio, end = Espaco.Medio, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(Espaco.Pequeno),
            ) {
                items(itens, key = { it.categoria.id }) { item ->
                    CartaoApp(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(start = Espaco.Medio, top = 12.dp, end = Espaco.Pequeno, bottom = Espaco.Minimo)) {
                            Text(item.categoria.nome, style = MaterialTheme.typography.titleMedium)
                            // Diz por que não dá para excluir, em vez de só apagar o botão.
                            if (item.emUso) {
                                Text(
                                    stringResource(R.string.categoria_em_uso),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Row {
                                BotaoTexto(
                                    stringResource(R.string.categoria_renomear),
                                    { onAbrirEdicao(item.categoria) },
                                    icone = Icons.Outlined.Edit,
                                )
                                // Só dá para excluir o que nenhum produto usa.
                                BotaoTexto(
                                    stringResource(R.string.comum_excluir),
                                    { removendoId = item.categoria.id },
                                    enabled = !item.emUso,
                                    perigo = true,
                                    icone = Icons.Outlined.Delete,
                                )
                            }
                        }
                    }
                }
            }
            // Excluir pede confirmação, com o nome da categoria.
            val removendo = itens.firstOrNull { it.categoria.id == removendoId }
            if (removendo != null) {
                DialogoConfirmacao(
                    titulo = stringResource(R.string.categoria_excluir_titulo),
                    texto = stringResource(R.string.categoria_excluir_texto, removendo.categoria.nome),
                    rotuloConfirmar = stringResource(R.string.comum_excluir),
                    onConfirmar = { removendoId = null; onRemover(removendo) },
                    onCancelar = { removendoId = null },
                    perigo = true,
                )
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
            confirmButton = { BotaoTexto(stringResource(R.string.comum_salvar), onSalvar) },
            dismissButton = { BotaoTexto(stringResource(R.string.comum_cancelar), onFechar) },
        )
    }
}
