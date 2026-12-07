package com.example.portrasdobalcao.ui.features.venda

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.ui.components.larguraDeFormulario
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.EstadoCarregando
import com.example.portrasdobalcao.ui.components.EstadoErro
import com.example.portrasdobalcao.ui.components.BotaoEscanear
import com.example.portrasdobalcao.ui.components.BotaoPrimario
import com.example.portrasdobalcao.ui.components.CampoComRotulo
import com.example.portrasdobalcao.ui.components.CardProduto
import com.example.portrasdobalcao.ui.components.DialogoConfirmacao
import com.example.portrasdobalcao.ui.components.TituloSecao
import com.example.portrasdobalcao.ui.components.MenuOpcoes
import com.example.portrasdobalcao.util.formatarCentavos

/*
 * O que faz: desenha a busca, os mais vendidos, o carrinho e a barra fixa com o total.
 * Por que existe: é a aba Vender.
 * O que quebra se sumir: a aba fica sem tela.
 */
@Composable
fun VendaScreen(
    estado: VendaUiState,
    onBuscaChange: (String) -> Unit,
    onCodigoLido: (String) -> Unit,
    onAdicionar: (Produto) -> Unit,
    onAlterar: (LinhaCarrinho) -> Unit,
    onRemover: (String) -> Unit,
    onLocalChange: (String) -> Unit,
    onMensagemConsumida: () -> Unit,
    onFinalizar: () -> Unit,
    onHistorico: () -> Unit,
    onTentarDeNovo: () -> Unit,
) {
    val avisos = remember { SnackbarHostState() }
    val mensagem = estado.mensagem?.let { stringResource(it) }
    LaunchedEffect(mensagem) {
        if (mensagem == null) return@LaunchedEffect
        // Mostra primeiro e só depois consome: consumir antes troca a chave do efeito e cancela o aviso.
        try {
            avisos.showSnackbar(mensagem)
        } finally {
            onMensagemConsumida()
        }
    }
    // A venda não se desfaz depois, então confirma antes (decisão D2 do grupo).
    var confirmando by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(avisos) },
        topBar = {
            BarraTopo(
                titulo = stringResource(R.string.venda_titulo),
                acoes = {
                    IconButton(onClick = onHistorico) {
                        Icon(Icons.Outlined.History, stringResource(R.string.vendas_titulo))
                    }
                    BotaoEscanear(onCodigoLido)
                },
            )
        },
        // O total e o botão ficam sempre à vista, fora da rolagem.
        bottomBar = {
            if (!estado.carregando && !estado.erroCarregar) {
                BarraDoTotal(estado) { confirmando = true }
            }
        },
    ) { padding ->
        if (estado.carregando) {
            EstadoCarregando(Modifier.padding(padding))
            return@Scaffold
        }
        if (estado.erroCarregar) {
            EstadoErro(stringResource(R.string.comum_erro_carregar), onTentarDeNovo, Modifier.padding(padding))
            return@Scaffold
        }
        LazyColumn(
            // O imePadding fica só na barra do total: ela sobe com o teclado e o Scaffold encolhe a lista.
            Modifier.padding(padding).fillMaxSize().larguraDeFormulario(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (estado.locais.size > 1) {
                        MenuOpcoes(
                            rotulo = stringResource(R.string.venda_local),
                            opcoes = estado.locais.map { it.id to it.nome },
                            selecionado = estado.localId,
                            onSelecionar = onLocalChange,
                        )
                    }
                    CampoComRotulo(
                        rotulo = stringResource(R.string.venda_buscar),
                        valor = estado.busca,
                        onValorChange = onBuscaChange,
                    )
                }
            }
            // Resultados da busca; sem busca, os mais vendidos que ainda não estão no carrinho.
            val noCarrinho = estado.linhas.map { it.produto.id }.toSet()
            val sugestoes = if (estado.busca.isBlank()) estado.maisVendidos.filter { it.id !in noCarrinho } else estado.encontrados
            if (estado.busca.isBlank() && sugestoes.isNotEmpty()) {
                item { TituloSecao(stringResource(R.string.venda_mais_vendidos)) }
            }
            if (estado.busca.isNotBlank() && sugestoes.isEmpty()) {
                item { Text(stringResource(R.string.principal_sem_resultado, estado.busca.trim())) }
            }
            items(sugestoes, key = { "sugestao-${it.id}" }) { produto ->
                CardProduto(
                    produto = produto,
                    informacao = produto.precoVendaCentavos?.let(::formatarCentavos),
                    onClick = { onAdicionar(produto) },
                    fim = { Icon(Icons.Default.Add, stringResource(R.string.venda_adicionar, produto.nome)) },
                )
            }
            if (estado.linhas.isEmpty()) {
                item { Text(stringResource(R.string.venda_carrinho_vazio)) }
            }
            items(estado.linhas, key = { it.produto.id }) { linha ->
                ItemCarrinho(linha, estado.localId, estado.podeEditarPreco, onAlterar, onRemover)
            }
        }
    }

    if (confirmando) {
        DialogoConfirmacao(
            titulo = stringResource(R.string.venda_confirmar_titulo),
            texto = stringResource(
                R.string.venda_confirmar_texto,
                estado.linhas.size,
                formatarCentavos(estado.totalCentavos),
            ),
            rotuloConfirmar = stringResource(R.string.venda_finalizar),
            onConfirmar = { confirmando = false; onFinalizar() },
            onCancelar = { confirmando = false },
        )
    }
}

// Total, o erro (uma vez só) e o botão de finalizar.
@Composable
private fun BarraDoTotal(estado: VendaUiState, onFinalizar: () -> Unit) {
    Surface(tonalElevation = 2.dp) {
        Column(
            Modifier.fillMaxWidth().larguraDeFormulario().imePadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            estado.erro?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
            Text(
                stringResource(R.string.pedido_total, formatarCentavos(estado.totalCentavos)),
                style = MaterialTheme.typography.headlineSmall,
            )
            BotaoPrimario(
                texto = stringResource(R.string.venda_finalizar),
                onClick = onFinalizar,
                enabled = estado.linhas.isNotEmpty(),
                motivoDesativado = stringResource(R.string.venda_adicione_um),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
