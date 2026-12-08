package com.example.portrasdobalcao.ui.features.produto

import androidx.compose.foundation.layout.Arrangement
import com.example.portrasdobalcao.ui.theme.Espaco
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.model.statusDoEstoque
import com.example.portrasdobalcao.domain.podeAjustarEstoque
import com.example.portrasdobalcao.domain.podeVerCusto
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.BotaoPrimario
import com.example.portrasdobalcao.ui.components.BotaoSecundario
import com.example.portrasdobalcao.ui.components.BotaoTexto
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.ui.components.DialogoConfirmacao
import com.example.portrasdobalcao.ui.components.EstadoCarregando
import com.example.portrasdobalcao.ui.components.EstadoErro
import com.example.portrasdobalcao.ui.components.FotoProduto
import com.example.portrasdobalcao.ui.components.SeloStatus
import com.example.portrasdobalcao.ui.components.TextoMargem
import com.example.portrasdobalcao.ui.components.TituloSecao
import com.example.portrasdobalcao.ui.components.larguraDeFormulario
import com.example.portrasdobalcao.ui.components.rotulo
import com.example.portrasdobalcao.util.formatarCentavos

/*
 * O que faz: mostra um produto só para leitura, com Editar, Registrar entrada e Ocultar.
 * Por que existe: todo mundo consulta o produto aqui; só quem gere o catálogo vê as ações que mudam algo.
 * O que quebra se sumir: tocar num produto da lista não leva a lugar nenhum.
 */
@Composable
fun ProdutoDetalheScreen(
    estado: ProdutoFormUiState,
    avisos: SnackbarHostState,
    onVoltar: () -> Unit,
    onEditar: () -> Unit,
    onMovimentar: () -> Unit,
    onHistorico: () -> Unit,
    onHistoricoCusto: () -> Unit,
    onAbrirVariacao: (String) -> Unit,
    onConfirmarArquivarChange: (Boolean) -> Unit,
    onArquivar: () -> Unit,
    onConcluido: (Produto?) -> Unit,
    onTentarDeNovo: () -> Unit,
) {
    val concluir by rememberUpdatedState(onConcluido)
    LaunchedEffect(estado.concluido) {
        if (estado.concluido) concluir(estado.arquivado)
    }
    val produto = estado.original

    Scaffold(
        snackbarHost = { SnackbarHost(avisos) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraTopo(titulo = stringResource(R.string.produto_titulo_detalhe), onVoltar = onVoltar) },
    ) { padding ->
        when {
            estado.carregando -> EstadoCarregando(Modifier.padding(padding))
            estado.erroCarregar || produto == null ->
                EstadoErro(stringResource(R.string.comum_erro_carregar), onTentarDeNovo, Modifier.padding(padding))
            else -> Column(
                Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .larguraDeFormulario()
                    .verticalScroll(rememberScrollState())
                    .padding(Espaco.Grande),
                verticalArrangement = Arrangement.spacedBy(Espaco.Grande),
            ) {
                Cabecalho(estado, produto)
                Precos(estado, produto)
                Fornecedores(estado, produto)
                Variacoes(estado, onAbrirVariacao)
                Acoes(estado, produto, onEditar, onMovimentar, onHistorico, onHistoricoCusto) {
                    onConfirmarArquivarChange(true)
                }
            }
        }
    }

    if (estado.confirmandoArquivar) {
        DialogoConfirmacao(
            titulo = stringResource(R.string.produto_arquivar_titulo),
            texto = stringResource(R.string.produto_arquivar_texto),
            rotuloConfirmar = stringResource(R.string.produto_arquivar),
            onConfirmar = onArquivar,
            onCancelar = { onConfirmarArquivarChange(false) },
            perigo = true,
        )
    }
}

// Foto, nome, categoria, saldo com o selo de situação e os códigos.
@Composable
private fun Cabecalho(estado: ProdutoFormUiState, produto: Produto) {
    // O pai não tem saldo próprio: vale a soma das variações.
    val saldo = if (estado.ehPai) estado.variacoes.sumOf { it.quantidadeTotal } else produto.quantidadeTotal
    val categoria = estado.categorias.firstOrNull { it.id == produto.categoriaId }?.nome
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Espaco.Pequeno)) {
        FotoProduto(estado.fotoMostrada, produto.nome, Modifier.size(120.dp))
        Text(produto.nome, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        if (categoria != null) {
            Text(categoria, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
            stringResource(R.string.produto_quantidade_atual, saldo, stringResource(produto.unidade.rotulo)),
            style = MaterialTheme.typography.titleLarge,
        )
        SeloStatus(statusDoEstoque(saldo, produto.quantidadeMinima))
        if (!produto.ativo) Text(stringResource(R.string.produto_arquivado), color = MaterialTheme.colorScheme.onSurfaceVariant)
        listOf(produto.sku, produto.codigoBarras).filter { it.isNotBlank() }.forEach {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// Preço de venda para todos; custo e margem só para quem pode ver custo.
@Composable
private fun Precos(estado: ProdutoFormUiState, produto: Produto) {
    // O pai não tem preço próprio: os preços aparecem nas variações.
    if (estado.ehPai) return
    TituloSecao(stringResource(R.string.produto_secao_precos))
    Column(verticalArrangement = Arrangement.spacedBy(Espaco.Pequeno)) {
        Text(
            produto.precoVendaCentavos?.let { stringResource(R.string.detalhe_venda, formatarCentavos(it)) }
                ?: stringResource(R.string.detalhe_sem_venda),
        )
        if (estado.papel.podeVerCusto()) {
            Text(stringResource(R.string.detalhe_custo, formatarCentavos(produto.precoCustoCentavos)))
            TextoMargem(produto)
        }
    }
}

// Nomes dos fornecedores marcados; funcionário não os vê.
@Composable
private fun Fornecedores(estado: ProdutoFormUiState, produto: Produto) {
    if (!estado.papel.podeVerCusto()) return
    val nomes = estado.fornecedores.filter { it.id in produto.fornecedorIds }.map { it.nome }
    if (nomes.isEmpty()) return
    TituloSecao(stringResource(R.string.fornecedores_titulo))
    Text(nomes.joinToString())
}

// Variações do produto pai; tocar abre o detalhe da variação.
@Composable
private fun Variacoes(estado: ProdutoFormUiState, onAbrir: (String) -> Unit) {
    if (!estado.ehPai) return
    TituloSecao(stringResource(R.string.variacao_titulo))
    Column(verticalArrangement = Arrangement.spacedBy(Espaco.Pequeno)) {
        estado.variacoes.forEach { variacao ->
            CartaoApp(Modifier.fillMaxWidth(), onClick = { onAbrir(variacao.id) }) {
                Column(Modifier.padding(Espaco.Medio)) {
                    Text(variacao.atributos.entries.joinToString { "${it.key}: ${it.value}" }.ifBlank { variacao.nome })
                    Text("${variacao.quantidadeTotal} ${stringResource(variacao.unidade.rotulo)}")
                }
            }
        }
    }
}

// Editar é a ação principal; entrada, histórico e ocultar vêm depois, conforme a permissão.
@Composable
private fun Acoes(
    estado: ProdutoFormUiState,
    produto: Produto,
    onEditar: () -> Unit,
    onMovimentar: () -> Unit,
    onHistorico: () -> Unit,
    onHistoricoCusto: () -> Unit,
    onOcultar: () -> Unit,
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Espaco.Pequeno)) {
        if (estado.podeEditar) BotaoPrimario(stringResource(R.string.detalhe_editar), onEditar, Modifier.fillMaxWidth())
        // O pai não se movimenta, e quem só vende não ajusta estoque.
        if (estado.papel.podeAjustarEstoque() && !estado.ehPai) {
            BotaoSecundario(stringResource(R.string.produto_movimentar), onMovimentar, Modifier.fillMaxWidth())
        }
        if (!estado.ehPai) BotaoTexto(stringResource(R.string.produto_historico), onHistorico)
        if (estado.papel.podeVerCusto()) BotaoTexto(stringResource(R.string.custo_titulo), onHistoricoCusto)
        if (estado.podeEditar && produto.ativo && !estado.ehPai) {
            BotaoTexto(stringResource(R.string.produto_arquivar), onOcultar, perigo = true)
        }
    }
}
