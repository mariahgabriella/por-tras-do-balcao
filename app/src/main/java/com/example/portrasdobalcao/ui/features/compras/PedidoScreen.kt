package com.example.portrasdobalcao.ui.features.compras

import androidx.compose.foundation.layout.Arrangement
import com.example.portrasdobalcao.ui.theme.Espaco
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.ui.components.larguraDeFormulario
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.StatusPedido
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.CampoComRotulo
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.ui.components.EntregaDeArquivo
import com.example.portrasdobalcao.ui.components.MenuOpcoes
import com.example.portrasdobalcao.ui.components.compartilharTexto
import com.example.portrasdobalcao.util.formatarCentavos

/*
 * O que faz: mostra um pedido; rascunho pode ser editado.
 * Por que existe: é onde os itens, quantidades e custos são definidos.
 * O que quebra se sumir: a rota do pedido fica sem tela.
 */
@Composable
fun PedidoScreen(
    estado: PedidoUiState,
    onVoltar: () -> Unit,
    onAdicionar: (String) -> Unit,
    onAlterar: (LinhaPedido) -> Unit,
    onRemover: (String) -> Unit,
    onSalvar: () -> Unit,
    onMarcarEnviado: () -> Unit,
    onCancelar: () -> Unit,
    onReceber: (String) -> Unit,
    onGerarPdf: () -> Unit,
    onFecharArquivo: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraTopo(titulo = stringResource(R.string.pedido_titulo), onVoltar = onVoltar) },
    ) { padding ->
        val pedido = estado.pedido
        if (pedido == null) {
            CircularProgressIndicator(Modifier.padding(padding).padding(24.dp))
            return@Scaffold
        }
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .larguraDeFormulario()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(Espaco.Medio),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(estado.fornecedor, style = MaterialTheme.typography.titleLarge)
            Text(stringResource(pedido.status.rotulo))
            if (pedido.numeroNota.isNotEmpty()) {
                Text(stringResource(R.string.pedido_nota, pedido.numeroNota))
            }
            estado.linhas.forEach { Linha(it, estado.editavel, onAlterar, onRemover) }
            if (estado.editavel) {
                val usados = estado.linhas.map { it.produtoId }.toSet()
                MenuOpcoes(
                    rotulo = stringResource(R.string.pedido_adicionar),
                    opcoes = estado.produtos.filterNot { it.id in usados }.map { it.id to it.nome },
                    selecionado = null,
                    onSelecionar = onAdicionar,
                )
            }
            Text(
                stringResource(R.string.pedido_total, formatarCentavos(estado.totalCentavos)),
                style = MaterialTheme.typography.titleMedium,
            )
            estado.erro?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }

            if (estado.editavel) {
                Button(onClick = onSalvar, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.pedido_salvar))
                }
                OutlinedButton(onClick = onMarcarEnviado, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.pedido_marcar_enviado))
                }
            }
            if (pedido.status == StatusPedido.ENVIADO) {
                Button(onClick = { onReceber(pedido.id) }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.pedido_receber))
                }
            }
            if (estado.linhas.isNotEmpty()) {
                val contexto = LocalContext.current
                val mensagem = textoDoPedido(estado)
                OutlinedButton(
                    onClick = { compartilharTexto(contexto, mensagem) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.comum_compartilhar))
                }
                OutlinedButton(onClick = onGerarPdf, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.pedido_pdf))
                }
            }
            if (pedido.id.isNotEmpty() && pedido.status.podeMudarPara(StatusPedido.CANCELADO)) {
                TextButton(onClick = onCancelar) { Text(stringResource(R.string.pedido_cancelar)) }
            }
        }
    }
    EntregaDeArquivo(estado.arquivo, onFecharArquivo)
}

// Texto para mandar ao fornecedor.
@Composable
private fun textoDoPedido(estado: PedidoUiState): String {
    val itens = estado.linhas.map {
        stringResource(R.string.compartilhar_item, it.nome, it.quantidade)
    }
    val titulo = stringResource(R.string.compartilhar_pedido, estado.fornecedor)
    return (listOf(titulo) + itens).joinToString("\n")
}

@Composable
private fun Linha(
    linha: LinhaPedido,
    editavel: Boolean,
    onAlterar: (LinhaPedido) -> Unit,
    onRemover: (String) -> Unit,
) {
    CartaoApp(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(Espaco.Pequeno)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (produto != null) FotoDoProduto(produto, Modifier.size(48.dp))
                Text(linha.nome, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                if (editavel) {
                    IconButton(onClick = { onRemover(linha.produtoId) }) {
                        Icon(Icons.Default.Close, stringResource(R.string.pedido_tirar_item, linha.nome))
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Espaco.Pequeno)) {
                CampoComRotulo(
                    rotulo = stringResource(R.string.movimento_quantidade),
                    valor = linha.quantidade,
                    onValorChange = { onAlterar(linha.copy(quantidade = it)) },
                    modifier = Modifier.weight(1f),
                    enabled = editavel,
                    teclado = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                CampoComRotulo(
                    rotulo = stringResource(R.string.pedido_custo),
                    valor = linha.custo,
                    onValorChange = { onAlterar(linha.copy(custo = it)) },
                    modifier = Modifier.weight(1f),
                    enabled = editavel,
                    teclado = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            }
            if (editavel) {
                TextButton(onClick = { onRemover(linha.produtoId) }) {
                    Text(stringResource(R.string.pedido_remover))
                }
            }
        }
    }
}
