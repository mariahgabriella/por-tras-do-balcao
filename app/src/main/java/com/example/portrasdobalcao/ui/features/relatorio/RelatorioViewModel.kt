package com.example.portrasdobalcao.ui.features.relatorio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.model.ProdutoItem
import com.example.portrasdobalcao.data.repository.ProdutoRepository
import com.example.portrasdobalcao.ui.UiState
import com.example.portrasdobalcao.ui.observarDaLoja
import com.example.portrasdobalcao.util.inicioDoDia
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// O que faz: guarda o estado da tela de relatório, usando os 4 estados do UiState.
// Por que existe: evita guardar totais calculados separados da lista, que podem ficar dessincronizados.
// O que quebra se sumir: a tela volta a mostrar carregando/erro soltos, e os totais voltam a ser guardados à parte.
data class RelatorioUiState(
    val tela: UiState = UiState.Carregando,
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
    // Sobe quando o dia muda, para "Hoje" e "Últimos 7 dias" serem calculados de novo.
    private val renovacao = MutableStateFlow(0)
    private var diaDoCalculo = inicioDoDia(System.currentTimeMillis())

    @OptIn(ExperimentalCoroutinesApi::class)
    private val dados = sessao.observarDaLoja(tentativa) { loja ->
        // A aba é escondida do funcionário; aqui nada é lido para ele.
        if (!loja.papel.podeVerCusto()) return@observarDaLoja flowOf<Relatorio?>(null)
        combine(periodo, renovacao) { escolha, _ -> escolha }.flatMapLatest { escolha ->
            diaDoCalculo = inicioDoDia(System.currentTimeMillis())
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

    private var job: Job? = null

    init {
        carregar()
    }

    // Ao voltar para a tela: se passou da meia-noite, o período é calculado de novo.
    fun voltouParaATela() {
        if (inicioDoDia(System.currentTimeMillis()) != diaDoCalculo) renovacao.value++
    }

    fun tentarDeNovo() {
        tentativa.value++
    }
}
