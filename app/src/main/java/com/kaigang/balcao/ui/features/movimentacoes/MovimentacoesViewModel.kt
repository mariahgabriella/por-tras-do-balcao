package com.kaigang.balcao.ui.features.movimentacoes

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kaigang.balcao.data.firebase.SessaoRepository
import com.kaigang.balcao.domain.ErroApp
import com.kaigang.balcao.domain.Resultado
import com.kaigang.balcao.domain.model.EscolhaPeriodo
import com.kaigang.balcao.domain.model.EstadoSessao
import com.kaigang.balcao.domain.model.FiltroMovimentos
import com.kaigang.balcao.domain.model.Local
import com.kaigang.balcao.domain.model.Produto
import com.kaigang.balcao.domain.model.RegistroMovimento
import com.kaigang.balcao.domain.model.TipoMovimento
import com.kaigang.balcao.domain.repository.LocalRepository
import com.kaigang.balcao.domain.repository.MovimentoRepository
import com.kaigang.balcao.domain.repository.PedidoCompraRepository
import com.kaigang.balcao.domain.repository.ProdutoRepository
import com.kaigang.balcao.domain.usecase.calcularPeriodo
import com.kaigang.balcao.util.normalizar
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
    // Número da nota de cada pedido recebido.
    val notas: Map<String, String> = emptyMap(),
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
    private val pedidos: PedidoCompraRepository,
    produtoInicial: String?,
) : ViewModel() {
    private val _estado = MutableStateFlow(MovimentacoesUiState(produtoId = produtoInicial))
    val estado: StateFlow<MovimentacoesUiState> = _estado.asStateFlow()

    private var busca: Job? = null
    private var proxima: Any? = null

    private fun lojaId() = (sessao.estado.value as? EstadoSessao.ComLoja)?.lojaId

    init {
        observarNomes()
        observarNotas()
        recarregar()
    }

    // Nomes de produtos e locais, usados nos filtros.
    private fun observarNomes() {
        val loja = lojaId() ?: return
        viewModelScope.launch {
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

    private fun observarNotas() {
        val loja = lojaId() ?: return
        viewModelScope.launch {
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

    fun carregarMais() {
        if (_estado.value.carregando) return
        carregarPagina()
    }

    private fun carregarPagina() {
        val loja = lojaId() ?: return
        val s = _estado.value
        val filtro = FiltroMovimentos(s.produtoId, s.tipo, calcularPeriodo(s.periodo))
        _estado.update { it.copy(carregando = true, erro = null) }
        busca = viewModelScope.launch {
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
