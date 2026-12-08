package com.example.portrasdobalcao.ui.features.compras

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.data.arquivos.PdfRelatorio
import com.example.portrasdobalcao.data.firebase.LojaRepository
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.ArquivoGerado
import com.example.portrasdobalcao.domain.model.MIME_PDF
import com.example.portrasdobalcao.domain.repository.ArquivoRepository
import com.example.portrasdobalcao.ui.esperarLoja
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.model.EstadoSessao
import com.example.portrasdobalcao.domain.model.ITENS_MAXIMOS_POR_PEDIDO
import com.example.portrasdobalcao.domain.model.ItemPedido
import com.example.portrasdobalcao.domain.model.PedidoCompra
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.model.StatusPedido
import com.example.portrasdobalcao.domain.podeGerirCatalogo
import com.example.portrasdobalcao.domain.repository.FornecedorRepository
import com.example.portrasdobalcao.domain.repository.PedidoCompraRepository
import com.example.portrasdobalcao.domain.repository.ProdutoRepository
import com.example.portrasdobalcao.domain.usecase.semAgrupadores
import com.example.portrasdobalcao.util.centavosParaTexto
import com.example.portrasdobalcao.util.normalizar
import com.example.portrasdobalcao.util.parseCentavos
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Um item como está digitado.
data class LinhaPedido(
    val produtoId: String,
    val nome: String,
    val quantidade: String,
    val custo: String,
)

data class PedidoUiState(
    // Nulo enquanto carrega.
    val pedido: PedidoCompra? = null,
    val fornecedor: String = "",
    val linhas: List<LinhaPedido> = emptyList(),
    val produtos: List<Produto> = emptyList(),
    @StringRes val erro: Int? = null,
    // A sessão ou a leitura falhou; a tela oferece "Tentar de novo".
    val erroCarregar: Boolean = false,
    val arquivo: ArquivoGerado? = null,
    // A leitura terminou sem achar o pedido.
    val naoEncontrado: Boolean = false,
) {
    // Só rascunho pode ser editado.
    val editavel: Boolean get() = pedido?.status == StatusPedido.RASCUNHO

    // Total do que está na tela; linhas incompletas valem zero.
    val totalCentavos: Long
        get() = linhas.sumOf { (it.quantidade.toIntOrNull() ?: 0) * (parseCentavos(it.custo) ?: 0) }
}

/*
 * O que faz: edita um rascunho e muda o status do pedido.
 * Por que existe: é a tela de um pedido de compra.
 * O que quebra se sumir: não há como montar pedidos.
 */
class PedidoViewModel(
    private val sessao: SessaoRepository,
    private val pedidos: PedidoCompraRepository,
    private val fornecedores: FornecedorRepository,
    private val produtos: ProdutoRepository,
    private val lojas: LojaRepository,
    private val pdf: PdfRelatorio,
    private val arquivos: ArquivoRepository,
    // Um dos dois: pedido existente ou fornecedor de um novo.
    private var pedidoId: String?,
    private val fornecedorId: String?,
) : ViewModel() {
    private val _estado = MutableStateFlow(PedidoUiState())
    val estado: StateFlow<PedidoUiState> = _estado.asStateFlow()

    private fun lojaAtual() = (sessao.estado.value as? EstadoSessao.ComLoja)?.takeIf { it.papel.podeGerirCatalogo() }

    private var leitura: Job? = null

    init {
        carregar()
    }

    fun tentarDeNovo() = carregar()

    // Espera a sessão (até 10 s) e observa pedidos, fornecedores e produtos; sem loja ou sem permissão, mostra o erro.
    private fun carregar() {
        leitura?.cancel()
        _estado.update { it.copy(erroCarregar = false) }
        leitura = viewModelScope.launch {
            val loja = sessao.esperarLoja()?.takeIf { it.papel.podeGerirCatalogo() }
            if (loja == null) {
                _estado.update { it.copy(erroCarregar = true) }
                return@launch
            }
            combine(
                pedidos.observarTodos(loja.lojaId),
                fornecedores.observarTodos(loja.lojaId),
                produtos.observarAtivos(loja.lojaId),
            ) { todos, quem, itens -> Triple(todos, quem, itens) }
                .catch { _estado.update { it.copy(erroCarregar = true) } }
                .collect { (todos, quem, itens) ->
                    _estado.update { atual ->
                        val salvo = todos.firstOrNull { it.id == pedidoId }
                        val pedido = salvo ?: fornecedorId?.let { PedidoCompra(fornecedorId = it) }
                        // O que está sendo digitado não é sobrescrito por uma releitura.
                        val primeira = atual.pedido == null
                        val mudouStatus = pedido?.status != atual.pedido?.status
                        atual.copy(
                            pedido = pedido,
                            naoEncontrado = pedido == null,
                            fornecedor = quem.firstOrNull { it.id == pedido?.fornecedorId }?.nome.orEmpty(),
                            linhas = if (primeira || mudouStatus) pedido.linhas() else atual.linhas,
                            produtos = semAgrupadores(itens).sortedBy { normalizar(it.nome) },
                        )
                    }
                }
        }
    }

    private fun PedidoCompra?.linhas() = this?.itens.orEmpty().map {
        LinhaPedido(it.produtoId, it.nome, it.quantidade.toString(), centavosParaTexto(it.custoUnitarioCentavos))
    }

    // O custo começa com o atual do produto.
    fun adicionar(produtoId: String) {
        val s = _estado.value
        val produto = s.produtos.firstOrNull { it.id == produtoId } ?: return
        if (s.linhas.size >= ITENS_MAXIMOS_POR_PEDIDO) {
            _estado.update { it.copy(erro = R.string.pedido_erro_limite) }
            return
        }
        val linha = LinhaPedido(produto.id, produto.nome, "1", centavosParaTexto(produto.precoCustoCentavos))
        _estado.update { it.copy(linhas = it.linhas + linha, erro = null) }
    }

    fun alterar(linha: LinhaPedido) {
        if (!linha.quantidade.all { it.isDigit() }) return
        _estado.update { s ->
            s.copy(linhas = s.linhas.map { if (it.produtoId == linha.produtoId) linha else it }, erro = null)
        }
    }

    fun remover(produtoId: String) {
        _estado.update { s -> s.copy(linhas = s.linhas.filterNot { it.produtoId == produtoId }) }
    }

    // Salva o rascunho; devolve falso se algum item estiver errado.
    fun salvar(): Boolean {
        val loja = lojaAtual() ?: return false
        val s = _estado.value
        val pedido = s.pedido ?: return false
        if (!s.editavel) return false
        val itens = itensDigitados() ?: return false
        val salvo = pedido.copy(itens = itens)
        pedidoId = pedidos.salvar(loja.lojaId, salvo)
        _estado.update { it.copy(pedido = salvo.copy(id = pedidoId.orEmpty()), erro = null) }
        return true
    }

    // Os itens da tela; nulo (com aviso) se não há itens ou algum está errado.
    private fun itensDigitados(): List<ItemPedido>? {
        val linhas = _estado.value.linhas
        val itens = linhas.mapNotNull { linha ->
            val quantidade = linha.quantidade.toIntOrNull()?.takeIf { it > 0 } ?: return@mapNotNull null
            val custo = parseCentavos(linha.custo) ?: return@mapNotNull null
            ItemPedido(linha.produtoId, linha.nome, quantidade, custo)
        }
        if (itens.isEmpty() || itens.size != linhas.size) {
            _estado.update { it.copy(erro = R.string.pedido_erro_itens) }
            return null
        }
        return itens
    }

    // Gera o PDF com o que está na tela, sem salvar o pedido.
    fun gerarPdf() {
        val loja = lojaAtual() ?: return
        val pedido = _estado.value.pedido ?: return
        val itens = itensDigitados() ?: return
        viewModelScope.launch {
            val nomeDaLoja = lojas.observar(loja.lojaId).first()?.nome.orEmpty()
            val conteudo = pdf.pedido(nomeDaLoja, _estado.value.fornecedor, pedido.copy(itens = itens))
            when (val gravado = arquivos.gravar("pedido_compra.pdf", MIME_PDF, conteudo)) {
                is Resultado.Sucesso -> _estado.update { it.copy(arquivo = gravado.valor, erro = null) }
                is Resultado.Falha -> _estado.update { it.copy(erro = R.string.arquivo_erro) }
            }
        }
    }

    fun fecharArquivo() = _estado.update { it.copy(arquivo = null) }

    // O app não envia nada: a pessoa marca depois de mandar o pedido por conta própria.
    fun marcarEnviado() {
        if (salvar()) mudarStatus(StatusPedido.ENVIADO)
    }

    fun cancelar() = mudarStatus(StatusPedido.CANCELADO)

    private fun mudarStatus(novo: StatusPedido) {
        val loja = lojaAtual() ?: return
        val pedido = _estado.value.pedido ?: return
        if (pedido.id.isEmpty() || !pedido.status.podeMudarPara(novo)) return
        pedidos.mudarStatus(loja.lojaId, pedido.id, novo)
    }
}
