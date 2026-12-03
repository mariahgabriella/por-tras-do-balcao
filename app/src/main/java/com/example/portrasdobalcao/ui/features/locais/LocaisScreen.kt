package com.example.portrasdobalcao.ui.features.locais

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
import com.example.portrasdobalcao.domain.model.Local
import com.example.portrasdobalcao.ui.components.BarraTopo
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
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraTopo(titulo = stringResource(R.string.locais_titulo), onVoltar = onVoltar) },
        floatingActionButton = {
            FloatingActionButton(onClick = { onAbrirEdicao(null) }) {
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
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(itens, key = { it.local.id }) { item ->
                    CartaoApp(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(start = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(item.local.nome, style = MaterialTheme.typography.titleMedium)
                                if (item.local.padrao || item.temSaldo) {
                                    Text(
                                        stringResource(
                                            if (item.local.padrao) R.string.local_padrao else R.string.local_com_saldo
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }
                            }
                            IconButton(onClick = { onAbrirEdicao(item.local) }) {
                                Icon(Icons.Outlined.Edit, stringResource(R.string.local_renomear))
                            }
                            // O padrão e os locais com estoque não saem.
                            IconButton(onClick = { onRemover(item) }, enabled = item.podeRemover) {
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
            confirmButton = { TextButton(onClick = onSalvar) { Text(stringResource(R.string.comum_salvar)) } },
            dismissButton = { TextButton(onClick = onFechar) { Text(stringResource(R.string.comum_cancelar)) } },
        )
    }
}
