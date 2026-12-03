package com.example.portrasdobalcao.ui.features.movimentacoes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.EscolhaPeriodo
import com.example.portrasdobalcao.domain.model.FiltroMovimentos
import com.example.portrasdobalcao.domain.model.Local
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.model.RegistroMovimento
import com.example.portrasdobalcao.domain.model.TipoMovimento
import com.example.portrasdobalcao.domain.repository.LocalRepository
import com.example.portrasdobalcao.domain.repository.MovimentoRepository
import com.example.portrasdobalcao.domain.repository.ProdutoRepository
import com.example.portrasdobalcao.domain.usecase.calcularPeriodo
import com.example.portrasdobalcao.util.normalizar
import com.example.portrasdobalcao.ui.esperarLoja
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MovimentacoesUiState(
    val itens: List<RegistroMovimento> = emptyList(),
    val carregando: Boolean = true,
    val erro: ErroApp? = null,
    val temMais: Boolean = false,
    val produtoId: String? = null,
    val tipo: TipoMovimento? = null,
    val periodo: EscolhaPeriodo = EscolhaPeriodo(),
    // Usados nos filtros e para mostrar o nome do local.
    val produtos: List<Produto> = emptyList(),
    val locais: List<Local> = emptyList(),
)

/*
 * O que faz: carrega o histórico de movimentos, 50 por vez.
 * Por que existe: o histórico cresce sem parar e não pode vir inteiro.
 * O que quebra se sumir: a tela Movimentações não abre.
 */
class MovimentacoesViewModel(
    private val sessao: SessaoRepository,
    private val movimentos: MovimentoRepository,
    private val produtos: ProdutoRepository,
    private val locais: LocalRepository,
    produtoInicial: String?,
) : ViewModel() {
    private val _estado = MutableStateFlow(MovimentacoesUiState(produtoId = produtoInicial))
    val estado: StateFlow<MovimentacoesUiState> = _estado.asStateFlow()

    private var busca: Job? = null
    private var proxima: Any? = null

    private var leituras: Job? = null

    init {
        iniciar()
    }

    // Liga a leitura dos nomes e das notas e carrega a primeira página.
    private fun iniciar() {
        leituras?.cancel()
        leituras = viewModelScope.launch {
            val loja = sessao.esperarLoja()?.lojaId ?: return@launch
            observarNomes(loja)
            observarNotas(loja)
        }
        recarregar()
    }

    // Nomes de produtos e locais, usados nos filtros.
    private fun CoroutineScope.observarNomes(loja: String) {
        launch {
            combine(
                produtos.observarAtivos(loja),
                produtos.observarArquivados(loja),
                locais.observar(loja),
            ) { ativos, arquivados, onde ->
                (ativos + arquivados).sortedBy { normalizar(it.nome) } to onde
            }
                // Sem os nomes o histórico ainda funciona.
                .catch { }
                .collect { (lista, onde) -> _estado.update { it.copy(produtos = lista, locais = onde) } }
        }
    }

    private fun CoroutineScope.observarNotas(loja: String) {
        launch {
            pedidos.observarTodos(loja)
                // Sem as notas o histórico ainda funciona.
                .catch { }
                .collect { lista ->
                    val notas = lista.filter { it.numeroNota.isNotEmpty() }.associate { it.id to it.numeroNota }
                    _estado.update { it.copy(notas = notas) }
                }
        }
    }

    fun onFiltrosChange(produtoId: String?, tipo: TipoMovimento?, periodo: EscolhaPeriodo) {
        _estado.update { it.copy(produtoId = produtoId, tipo = tipo, periodo = periodo) }
        recarregar()
    }

    // Volta para a primeira página.
    fun recarregar() {
        busca?.cancel()
        proxima = null
        _estado.update { it.copy(itens = emptyList(), temMais = false) }
        carregarPagina()
    }

    // Com erro, o botão "Tentar de novo" recomeça tudo; sem erro, pede a próxima página.
    fun carregarMais() {
        if (_estado.value.carregando) return
        if (_estado.value.erro != null) iniciar() else carregarPagina()
    }

    private fun carregarPagina() {
        val s = _estado.value
        val filtro = FiltroMovimentos(s.produtoId, s.tipo, calcularPeriodo(s.periodo))
        _estado.update { it.copy(carregando = true, erro = null) }
        busca = viewModelScope.launch {
            val loja = sessao.esperarLoja()?.lojaId
            if (loja == null) {
                _estado.update { it.copy(carregando = false, erro = ErroApp.SemConexao) }
                return@launch
            }
            when (val resultado = movimentos.buscarPagina(loja, filtro, proxima)) {
                is Resultado.Sucesso -> {
                    proxima = resultado.valor.proxima
                    _estado.update {
                        it.copy(
                            itens = it.itens + resultado.valor.itens,
                            carregando = false,
                            temMais = resultado.valor.proxima != null,
                        )
                    }
                }
                is Resultado.Falha -> _estado.update { it.copy(carregando = false, erro = resultado.erro) }
            }
        }
    }
}
