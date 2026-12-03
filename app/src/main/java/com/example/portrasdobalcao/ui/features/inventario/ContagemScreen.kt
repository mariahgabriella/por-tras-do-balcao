package com.example.portrasdobalcao.ui.features.inventario

import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.BotaoPrimario
import com.example.portrasdobalcao.ui.components.FotoDoProduto
import com.example.portrasdobalcao.ui.components.BotaoEscanear
import com.example.portrasdobalcao.ui.components.CampoComRotulo
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.ui.components.EstadoTela

/*
 * O que faz: lista os produtos do local com o campo "Contado".
 * Por que existe: é onde a contagem física é digitada ou escaneada.
 * O que quebra se sumir: a rota do inventário fica sem tela.
 */
@Composable
fun ContagemScreen(
    estado: ContagemUiState,
    onVoltar: () -> Unit,
    onBuscaChange: (String) -> Unit,
    onContadoChange: (String, String) -> Unit,
    onCodigoLido: (String) -> Unit,
    onMensagemConsumida: () -> Unit,
    onRevisar: () -> Unit,
    onFecharRevisao: () -> Unit,
    onConcluir: () -> Unit,
    onTentarDeNovo: () -> Unit,
) {
    val avisos = remember { SnackbarHostState() }
    val mensagem = estado.mensagem?.let { stringResource(it) }
    LaunchedEffect(mensagem) {
        if (mensagem == null) return@LaunchedEffect
        avisos.showSnackbar(mensagem)
        onMensagemConsumida()
    }
    estado.revisao?.let { DialogoRevisao(it, onConcluir, onFecharRevisao) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(avisos) },
        topBar = {
            BarraTopo(
                titulo = stringResource(R.string.inventario_titulo),
                onVoltar = onVoltar,
                acoes = { BotaoEscanear(onCodigoLido) },
            )
        },
    ) { padding ->
        EstadoTela(
            estado = estado.tela,
            textoVazio = stringResource(R.string.inventario_nao_encontrado),
            modifier = Modifier.padding(padding),
            onTentarDeNovo = onTentarDeNovo,
        ) { contagem ->
            val aberto = contagem.inventario.aberto
            Column(Modifier.padding(padding).fillMaxSize().imePadding()) {
                if (aberto) {
                    CampoComRotulo(
                        rotulo = stringResource(R.string.inventario_buscar),
                        valor = estado.busca,
                        onValorChange = onBuscaChange,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                } else {
                    Text(stringResource(R.string.inventario_somente_consulta), Modifier.padding(16.dp))
                }
                LazyColumn(
                    Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // A busca rola com a lista, para sobrar espaço em paisagem.
                    item(key = "busca") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (aberto) {
                                // Uma frase diz o que fazer e quanto falta.
                                Text(stringResource(R.string.inventario_frase), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                val contados = contagem.itens.count { it.contado.isNotBlank() }
                                Text(
                                    stringResource(R.string.inventario_progresso, contados, contagem.itens.size),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                LinearProgressIndicator(
                                    progress = { if (contagem.itens.isEmpty()) 0f else contados / contagem.itens.size.toFloat() },
                                    Modifier.fillMaxWidth(),
                                )
                                CampoComRotulo(
                                    rotulo = stringResource(R.string.inventario_buscar),
                                    valor = estado.busca,
                                    onValorChange = onBuscaChange,
                                )
                            } else {
                                Text(stringResource(R.string.inventario_somente_consulta))
                            }
                        }
                    }
                    items(contagem.itens, key = { it.produto.id }) { item ->
                        LinhaContagem(item, aberto) { onContadoChange(item.produto.id, it) }
                    }
                }
                if (aberto) {
                    BotaoPrimario(
                        stringResource(R.string.inventario_concluir),
                        onRevisar,
                        Modifier.fillMaxWidth().padding(16.dp),
                    )
                }
            }
        }
    }
}

// O saldo do sistema não aparece aqui, para não influenciar a contagem.
@Composable
private fun LinhaContagem(item: ItemContagem, aberto: Boolean, onChange: (String) -> Unit) {
    CartaoApp(Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FotoDoProduto(item.produto, Modifier.size(48.dp))
            Text(item.produto.nome, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            CampoComRotulo(
                rotulo = stringResource(R.string.inventario_contado),
                valor = item.contado,
                onValorChange = onChange,
                modifier = Modifier.widthIn(min = 112.dp, max = 160.dp),
                enabled = aberto,
                teclado = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
        }
    }
}
