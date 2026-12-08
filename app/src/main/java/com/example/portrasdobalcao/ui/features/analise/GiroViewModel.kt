package com.example.portrasdobalcao.ui.features.analise

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.model.EscolhaPeriodo
import com.example.portrasdobalcao.domain.model.OpcaoPeriodo
import com.example.portrasdobalcao.domain.podeVerCusto
import com.example.portrasdobalcao.domain.repository.MovimentoRepository
import com.example.portrasdobalcao.domain.repository.ProdutoRepository
import com.example.portrasdobalcao.domain.usecase.LinhaGiro
import com.example.portrasdobalcao.domain.usecase.calcularGiro
import com.example.portrasdobalcao.domain.usecase.calcularPeriodo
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

/*
 * O que faz: calcula o giro de cada produto no período.
 * Por que existe: mostra o que vende rápido em relação ao que fica guardado.
 * O que quebra se sumir: a tela Giro não abre.
 */
class GiroViewModel(
    sessao: SessaoRepository,
    produtos: ProdutoRepository,
    movimentos: MovimentoRepository,
) : ViewModel() {
    private val tentativa = MutableStateFlow(0)
    val periodo = MutableStateFlow(EscolhaPeriodo(OpcaoPeriodo.TRINTA_DIAS))
    private val dia = RenovadorDeDia()

    @OptIn(ExperimentalCoroutinesApi::class)
    val estado: StateFlow<UiState<List<LinhaGiro>>> = sessao.observarDaLoja(tentativa) { loja ->
        if (!loja.papel.podeVerCusto()) return@observarDaLoja flowOf(emptyList<LinhaGiro>())
        combine(periodo, dia.versao) { escolha, _ -> escolha }.flatMapLatest { escolha ->
            dia.marcar()
            val intervalo = calcularPeriodo(escolha)
            // Os movimentos vão até hoje, para reconstruir o saldo de um período passado.
            combine(
                produtos.observarAtivos(loja.lojaId),
                movimentos.observarDesde(loja.lojaId, intervalo.inicio ?: 0),
            ) { lista, lidos -> calcularGiro(lista, lidos, intervalo) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Carregando)

    // Ao voltar para a tela: se passou da meia-noite, o período é calculado de novo.
    fun voltouParaATela() = dia.verificar()

    fun tentarDeNovo() {
        tentativa.value++
    }
}
