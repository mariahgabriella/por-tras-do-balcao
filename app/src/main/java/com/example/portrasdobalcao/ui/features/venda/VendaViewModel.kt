package com.example.portrasdobalcao.ui.features.venda

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.data.auth.GoogleAuthRepository
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.usecase.FinalizarVenda
import com.example.portrasdobalcao.domain.usecase.ItemParaVender
import com.example.portrasdobalcao.ui.mensagemRes
import com.example.portrasdobalcao.util.parseCentavos
import com.example.portrasdobalcao.domain.model.EstadoSessao
import com.example.portrasdobalcao.domain.model.ITENS_MAXIMOS_POR_VENDA
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.repository.LocalRepository
import com.example.portrasdobalcao.domain.repository.ProdutoRepository
import com.example.portrasdobalcao.domain.repository.VendaRepository
import com.example.portrasdobalcao.domain.model.Venda
import com.example.portrasdobalcao.domain.usecase.combinaCom
import com.example.portrasdobalcao.domain.usecase.semAgrupadores
import com.example.portrasdobalcao.util.centavosParaTexto
import com.example.portrasdobalcao.ui.esperarLoja
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val RESULTADOS_MAXIMOS = 8
private const val VENDAS_PARA_RANKING = 50
private const val MAIS_VENDIDOS_MAXIMO = 5

/*
 * O que faz: monta o carrinho por busca ou leitor de código.
 * Por que existe: é a lógica da aba Vender.
 * O que quebra se sumir: não há como registrar vendas.
 */
class VendaViewModel(
    private val sessao: SessaoRepository,
    private val produtos: ProdutoRepository,
    private val locais: LocalRepository,
    private val vendas: VendaRepository,
    private val auth: GoogleAuthRepository,
    private val finalizarVenda: FinalizarVenda,
) : ViewModel() {
    private val _estado = MutableStateFlow(VendaUiState())
    val estado: StateFlow<VendaUiState> = _estado.asStateFlow()
    private var catalogo = emptyList<Produto>()

    private var leitura: Job? = null

    init {
        carregar()
    }

    // Espera a sessão (até 10 s) e observa catálogo e locais; sem loja, mostra o erro.
    private fun carregar() {
        leitura?.cancel()
        _estado.update { it.copy(carregando = true, erroCarregar = false) }
        leitura = viewModelScope.launch {
            val loja = sessao.esperarLoja()
            if (loja == null) {
                _estado.update { it.copy(carregando = false, erroCarregar = true) }
                return@launch
            }
            _estado.update { it.copy(papel = loja.papel) }
            // Se as vendas recentes falharem, só some o "Mais vendidos"; a venda continua funcionando.
            val recentes = vendas.observarRecentes(loja.lojaId, VENDAS_PARA_RANKING).catch { emit(emptyList()) }
            combine(produtos.observarAtivos(loja.lojaId), locais.observar(loja.lojaId), recentes) { p, l, v ->
                Triple(p, l, v)
            }
                .catch { _estado.update { it.copy(carregando = false, erroCarregar = true) } }
                .collect { (lista, onde, recentes) ->
                    catalogo = semAgrupadores(lista)
                    _estado.update { s ->
                        // O saldo mostrado e validado é sempre o mais recente.
                        val linhas = s.linhas.map { linha ->
                            val atual = catalogo.firstOrNull { it.id == linha.produto.id }
                            if (atual == null) linha else linha.copy(produto = atual)
                        }
                        s.copy(
                            carregando = false,
                            linhas = linhas,
                            locais = onde,
                            encontrados = buscar(s.busca),
                            maisVendidos = maisVendidosDe(recentes),
                        )
                    }
                }
        }
    }

    fun tentarDeNovo() = carregar()

    // Soma as quantidades das vendas recentes e fica com os ativos que mais saíram.
    private fun maisVendidosDe(recentes: List<Venda>): List<Produto> {
        val total = recentes.flatMap { it.itens }.groupBy { it.produtoId }.mapValues { (_, itens) -> itens.sumOf { it.quantidade } }
        return catalogo.filter { it.id in total }.sortedByDescending { total[it.id] }.take(MAIS_VENDIDOS_MAXIMO)
    }

    private fun buscar(texto: String) =
        if (texto.isBlank()) emptyList() else catalogo.filter { it.combinaCom(texto) }.take(RESULTADOS_MAXIMOS)

    fun onBuscaChange(texto: String) =
        _estado.update { it.copy(busca = texto, encontrados = buscar(texto), erro = null) }

    // Cada leitura soma 1.
    fun onCodigoLido(codigo: String) {
        val produto = catalogo.firstOrNull { it.codigoBarras == codigo }
        if (produto == null) {
            _estado.update { it.copy(erro = R.string.venda_codigo_desconhecido) }
            return
        }
        adicionar(produto)
    }

    // Adicionar um produto que já está no carrinho aumenta a quantidade.
    fun adicionar(produto: Produto) = _estado.update { s ->
        val existente = s.linhas.firstOrNull { it.produto.id == produto.id }
        if (existente != null) {
            val nova = existente.copy(quantidade = ((existente.quantidade.toIntOrNull() ?: 0) + 1).toString())
            return@update s.copy(linhas = trocar(s, nova), busca = "", encontrados = emptyList(), erro = null)
        }
        if (s.linhas.size >= ITENS_MAXIMOS_POR_VENDA) return@update s.copy(erro = R.string.venda_erro_limite)
        if (produto.precoVendaCentavos == null && !s.podeEditarPreco) {
            return@update s.copy(erro = R.string.venda_erro_sem_preco)
        }
        val preco = produto.precoVendaCentavos?.let(::centavosParaTexto).orEmpty()
        s.copy(
            linhas = s.linhas + LinhaCarrinho(produto, "1", preco),
            busca = "",
            encontrados = emptyList(),
            erro = null,
        )
    }

    private fun trocar(s: VendaUiState, linha: LinhaCarrinho) =
        s.linhas.map { if (it.produto.id == linha.produto.id) linha else it }

    fun alterar(linha: LinhaCarrinho) {
        if (!linha.quantidade.all { it.isDigit() }) return
        _estado.update { it.copy(linhas = trocar(it, linha), erro = null) }
    }

    fun remover(produtoId: String) =
        _estado.update { s -> s.copy(linhas = s.linhas.filterNot { it.produto.id == produtoId }, erro = null) }

    fun onLocalChange(id: String) = _estado.update { it.copy(localId = id, erro = null) }

    // O carrinho só é esvaziado se a venda for aceita.
    fun finalizar() {
        val loja = sessao.estado.value as? EstadoSessao.ComLoja ?: return
        val s = _estado.value
        if (s.linhas.isEmpty()) return
        // O catálogo só tem produtos ativos: quem sumiu dele foi ocultado.
        if (s.linhas.any { linha -> catalogo.none { it.id == linha.produto.id } }) {
            _estado.update { it.copy(erro = R.string.venda_erro_oculto) }
            return
        }
        val itens = s.linhas.map {
            ItemParaVender(it.produto, it.quantidade.toIntOrNull() ?: 0, parseCentavos(it.preco))
        }
        val autor = Autor(loja.uid, auth.usuarioAtual?.nome.orEmpty())
        when (val resultado = finalizarVenda(loja.lojaId, autor, s.localId, itens, s.podeEditarPreco)) {
            is Resultado.Sucesso -> _estado.update {
                it.copy(linhas = emptyList(), erro = null, mensagem = R.string.venda_concluida)
            }
            is Resultado.Falha -> _estado.update { it.copy(erro = resultado.erro.mensagemRes()) }
        }
    }

    fun mensagemConsumida() = _estado.update { it.copy(mensagem = null) }
}
