package com.example.portrasdobalcao.ui.features.relatorio

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.model.EscolhaPeriodo
import com.example.portrasdobalcao.domain.model.OpcaoPeriodo
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.podeVerCusto
import com.example.portrasdobalcao.domain.repository.CategoriaRepository
import com.example.portrasdobalcao.domain.usecase.ReceitaDoDia
import com.example.portrasdobalcao.domain.usecase.ResultadoCategoria
import com.example.portrasdobalcao.domain.usecase.receitaPorDia
import com.example.portrasdobalcao.domain.usecase.relatorioPorCategoria
import com.example.portrasdobalcao.domain.repository.ProdutoRepository
import com.example.portrasdobalcao.domain.repository.VendaRepository
import com.example.portrasdobalcao.domain.usecase.ResumoVendas
import com.example.portrasdobalcao.domain.usecase.calcularPeriodo
import com.example.portrasdobalcao.domain.usecase.resumirVendas
import com.example.portrasdobalcao.domain.usecase.semAgrupadores
import com.example.portrasdobalcao.domain.usecase.totalInvestido
import com.example.portrasdobalcao.ui.RenovadorDeDia
import com.example.portrasdobalcao.ui.UiState
import com.example.portrasdobalcao.ui.observarDaLoja
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

// Tudo o que a aba mostra para o período escolhido.
data class Relatorio(
    // Não depende do período.
    val investidoCentavos: Long,
    val resumo: ResumoVendas,
    val quantidadeProdutos: Int,
    val totalItens: Int,
    val porValor: List<Produto>,
    val categorias: List<CategoriaRelatorio>,
    val receitaPorDia: List<ReceitaDoDia>,
)

// Os números de uma categoria com o nome dela.
data class CategoriaRelatorio(val nome: String, val resultado: ResultadoCategoria)

data class RelatorioUiState(
    val tela: UiState<Relatorio> = UiState.Carregando,
    val periodo: EscolhaPeriodo = EscolhaPeriodo(OpcaoPeriodo.SETE_DIAS),
)

/*
 * O que faz: junta produtos e vendas do período e calcula o relatório.
 * Por que existe: é a lógica da aba Relatório.
 * O que quebra se sumir: a aba não abre.
 */
class RelatorioViewModel(
    sessao: SessaoRepository,
    produtos: ProdutoRepository,
    vendas: VendaRepository,
    categorias: CategoriaRepository,
) : ViewModel() {
    private val tentativa = MutableStateFlow(0)
    private val periodo = MutableStateFlow(RelatorioUiState().periodo)
    private val dia = RenovadorDeDia()

    @OptIn(ExperimentalCoroutinesApi::class)
    private val dados = sessao.observarDaLoja(tentativa) { loja ->
        // A aba é escondida do funcionário; aqui nada é lido para ele.
        if (!loja.papel.podeVerCusto()) return@observarDaLoja flowOf<Relatorio?>(null)
        combine(periodo, dia.versao) { escolha, _ -> escolha }.flatMapLatest { escolha ->
            dia.marcar()
            val intervalo = calcularPeriodo(escolha)
            combine(
                produtos.observarAtivos(loja.lojaId),
                // Produto arquivado ainda conta na receita da categoria dele.
                produtos.observarArquivados(loja.lojaId),
                categorias.observar(loja.lojaId),
                vendas.observarDoPeriodo(loja.lojaId, intervalo),
            ) { lista, arquivados, cadastradas, doPeriodo ->
                val comEstoque = semAgrupadores(lista)
                val nomes = cadastradas.associate { it.id to it.nome }
                Relatorio(
                    investidoCentavos = totalInvestido(lista),
                    resumo = resumirVendas(doPeriodo),
                    quantidadeProdutos = comEstoque.size,
                    totalItens = comEstoque.sumOf { it.quantidadeTotal },
                    porValor = comEstoque.sortedByDescending { it.valorInvestidoCentavos },
                    categorias = relatorioPorCategoria(lista + arquivados, doPeriodo)
                        .map { CategoriaRelatorio(nomes[it.categoriaId].orEmpty(), it) },
                    receitaPorDia = receitaPorDia(doPeriodo, intervalo),
                )
            }
        }
    }

    val estado: StateFlow<RelatorioUiState> = combine(dados, periodo) { lidos, escolha ->
        val tela: UiState<Relatorio> = when (lidos) {
            is UiState.Sucesso -> lidos.itens?.let { UiState.Sucesso(it) } ?: UiState.Vazio
            is UiState.Erro -> lidos
            else -> UiState.Carregando
        }
        RelatorioUiState(tela, escolha)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RelatorioUiState())

    fun onPeriodoChange(novo: EscolhaPeriodo) {
        periodo.value = novo
    }

    // Ao voltar para a tela: se passou da meia-noite, o período é calculado de novo.
    fun voltouParaATela() = dia.verificar()

    fun tentarDeNovo() {
        tentativa.value++
    }
}
