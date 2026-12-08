package com.example.portrasdobalcao.ui.features.locais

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
import com.example.portrasdobalcao.domain.model.Local
import com.example.portrasdobalcao.ui.components.BotaoFlutuante
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.BotaoTexto
import com.example.portrasdobalcao.ui.components.DialogoConfirmacao
import com.example.portrasdobalcao.ui.components.CampoComRotulo
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.ui.components.EstadoTela

/*
 * O que faz: lista os locais com criar, renomear e remover.
 * Por que existe: é a tela Perfil → Locais.
 * O que quebra se sumir: a rota de locais fica sem tela.
 */
@Composable
fun LocaisScreen(
    estado: LocaisUiState,
    onVoltar: () -> Unit,
    onAbrirEdicao: (Local?) -> Unit,
    onNomeChange: (String) -> Unit,
    onSalvar: () -> Unit,
    onFechar: () -> Unit,
    onRemover: (ItemLocal) -> Unit,
    onTentarDeNovo: () -> Unit,
) {
    var removendoId by rememberSaveable { mutableStateOf<String?>(null) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraTopo(titulo = stringResource(R.string.locais_titulo), onVoltar = onVoltar) },
        floatingActionButton = {
            BotaoFlutuante(onClick = { onAbrirEdicao(null) }) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.local_novo))
            }
        },
    ) { padding ->
        EstadoTela(
            estado = estado.tela,
            textoVazio = stringResource(R.string.locais_vazio),
            modifier = Modifier.padding(padding),
            onTentarDeNovo = onTentarDeNovo,
        ) { itens ->
            LazyColumn(
                Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(start = Espaco.Medio, top = Espaco.Medio, end = Espaco.Medio, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(Espaco.Pequeno),
            ) {
                items(itens, key = { it.local.id }) { item ->
                    CartaoApp(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(start = Espaco.Medio, top = 12.dp, end = Espaco.Pequeno, bottom = Espaco.Minimo)) {
                            Text(item.local.nome, style = MaterialTheme.typography.titleMedium)
                            // Diz por que o local não sai: é o padrão ou ainda tem estoque.
                            if (item.local.padrao || item.temSaldo) {
                                Text(
                                    stringResource(
                                        if (item.local.padrao) R.string.local_padrao else R.string.local_com_saldo
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Row {
                                BotaoTexto(
                                    stringResource(R.string.local_renomear),
                                    { onAbrirEdicao(item.local) },
                                    icone = Icons.Outlined.Edit,
                                )
                                // O padrão e os locais com estoque não saem.
                                BotaoTexto(
                                    stringResource(R.string.comum_excluir),
                                    { removendoId = item.local.id },
                                    enabled = item.podeRemover,
                                    perigo = true,
                                    icone = Icons.Outlined.Delete,
                                )
                            }
                        }
                    }
                }
            }
            // Excluir pede confirmação, com o nome do local.
            val removendo = itens.firstOrNull { it.local.id == removendoId }
            if (removendo != null) {
                DialogoConfirmacao(
                    titulo = stringResource(R.string.local_excluir_titulo),
                    texto = stringResource(R.string.local_excluir_texto, removendo.local.nome),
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
            if (edicao.local == null) R.string.local_novo else R.string.local_renomear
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
