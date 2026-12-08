package com.example.portrasdobalcao.ui.features.compras

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.platform.LocalContext
import com.example.portrasdobalcao.ui.components.EntregaDeArquivo
import com.example.portrasdobalcao.ui.components.compartilharTexto
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.StatusPedido
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.BotaoPrimario
import com.example.portrasdobalcao.ui.components.BotaoSecundario
import com.example.portrasdobalcao.ui.components.CampoDinheiro
import com.example.portrasdobalcao.ui.components.DialogoConfirmacao
import com.example.portrasdobalcao.ui.components.EstadoVazio
import com.example.portrasdobalcao.ui.components.FotoDoProduto
import com.example.portrasdobalcao.ui.components.EstadoCarregando
import com.example.portrasdobalcao.ui.components.EstadoErro
import com.example.portrasdobalcao.ui.components.CampoComRotulo
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.ui.components.MenuOpcoes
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
    onTentarDeNovo: () -> Unit,
) {
    var confirmandoCancelar by rememberSaveable { mutableStateOf(false) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraTopo(titulo = stringResource(R.string.pedido_titulo), onVoltar = onVoltar) },
    ) { padding ->
        val pedido = estado.pedido
        // Leitura terminou sem achar o pedido: explica em vez de girar para sempre.
        if (pedido == null && estado.erroCarregar) {
            EstadoErro(stringResource(R.string.comum_erro_carregar), onTentarDeNovo, Modifier.padding(padding))
            return@Scaffold
        }
        if (pedido == null && estado.naoEncontrado) {
            EstadoVazio(stringResource(R.string.pedido_nao_encontrado), Modifier.padding(padding))
            return@Scaffold
        }
        if (pedido == null) {
            CircularProgressIndicator(Modifier.padding(padding).padding(24.dp))
            return@Scaffold
        }
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(estado.fornecedor, style = MaterialTheme.typography.titleLarge)
            // Uma frase diz em que ponto o pedido está e o que fazer.
            Text(stringResource(pedido.status.frase), color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (pedido.numeroNota.isNotEmpty()) {
                Text(stringResource(R.string.pedido_nota, pedido.numeroNota))
            }
            estado.linhas.forEach { linha ->
                Linha(linha, estado.produtos.firstOrNull { it.id == linha.produtoId }, estado.editavel, onAlterar, onRemover)
            }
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

            // Uma ação principal por situação; o resto fica em "Mais".
            if (estado.editavel) {
                BotaoPrimario(stringResource(R.string.pedido_salvar), onSalvar, Modifier.fillMaxWidth())
            }
            if (pedido.status == StatusPedido.ENVIADO) {
                BotaoPrimario(stringResource(R.string.pedido_receber), { onReceber(pedido.id) }, Modifier.fillMaxWidth())
            }
            MaisAcoes(estado, pedido.status, onMarcarEnviado, onGerarPdf, { confirmandoCancelar = true }, textoDoPedido(estado))
        }
    }
    EntregaDeArquivo(estado.arquivo, onFecharArquivo)
    if (confirmandoCancelar) {
        DialogoConfirmacao(
            titulo = stringResource(R.string.pedido_cancelar_titulo),
            texto = stringResource(R.string.pedido_cancelar_texto),
            rotuloConfirmar = stringResource(R.string.pedido_cancelar),
            rotuloCancelar = stringResource(R.string.comum_voltar),
            onConfirmar = { confirmandoCancelar = false; onCancelar() },
            onCancelar = { confirmandoCancelar = false },
            perigo = true,
        )
    }
}

// Frase de cada situação do pedido.
private val StatusPedido.frase: Int
    get() = when (this) {
        StatusPedido.RASCUNHO -> R.string.pedido_frase_rascunho
        StatusPedido.ENVIADO -> R.string.pedido_frase_enviado
        StatusPedido.RECEBIDO -> R.string.pedido_frase_recebido
        StatusPedido.CANCELADO -> R.string.pedido_frase_cancelado
    }

// Menu "Mais": marcar como enviado, compartilhar, PDF e cancelar. Só aparece o que vale para a situação.
@Composable
private fun MaisAcoes(
    estado: PedidoUiState,
    status: StatusPedido,
    onMarcarEnviado: () -> Unit,
    onGerarPdf: () -> Unit,
    onPedirCancelar: () -> Unit,
    mensagem: String,
) {
    val contexto = LocalContext.current
    var aberto by rememberSaveable { mutableStateOf(false) }
    val podeCancelar = estado.pedido?.id?.isNotEmpty() == true && status.podeMudarPara(StatusPedido.CANCELADO)
    if (!estado.editavel && estado.linhas.isEmpty() && !podeCancelar) return
    Box(Modifier.fillMaxWidth()) {
        BotaoSecundario(stringResource(R.string.comum_mais), { aberto = true }, Modifier.fillMaxWidth(), icone = Icons.Default.MoreVert)
        DropdownMenu(expanded = aberto, onDismissRequest = { aberto = false }) {
            if (estado.editavel) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.pedido_marcar_enviado)) },
                    onClick = { aberto = false; onMarcarEnviado() },
                )
            }
            if (estado.linhas.isNotEmpty()) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.comum_compartilhar)) },
                    onClick = { aberto = false; compartilharTexto(contexto, mensagem) },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.pedido_pdf)) },
                    onClick = { aberto = false; onGerarPdf() },
                )
            }
            if (podeCancelar) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.pedido_cancelar), color = MaterialTheme.colorScheme.error) },
                    onClick = { aberto = false; onPedirCancelar() },
                )
            }
        }
    }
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
    produto: Produto?,
    editavel: Boolean,
    onAlterar: (LinhaPedido) -> Unit,
    onRemover: (String) -> Unit,
) {
    CartaoApp(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (produto != null) FotoDoProduto(produto, Modifier.size(48.dp))
                Text(linha.nome, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                if (editavel) {
                    IconButton(onClick = { onRemover(linha.produtoId) }) {
                        Icon(Icons.Default.Close, stringResource(R.string.pedido_tirar_item, linha.nome))
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoComRotulo(
                    rotulo = stringResource(R.string.movimento_quantidade),
                    valor = linha.quantidade,
                    onValorChange = { onAlterar(linha.copy(quantidade = it)) },
                    modifier = Modifier.weight(1f),
                    enabled = editavel,
                    teclado = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                CampoDinheiro(
                    valor = linha.custo,
                    onValorChange = { onAlterar(linha.copy(custo = it)) },
                    rotulo = stringResource(R.string.pedido_custo),
                    modifier = Modifier.weight(1f),
                    enabled = editavel,
                )
            }
        }
    }
}
