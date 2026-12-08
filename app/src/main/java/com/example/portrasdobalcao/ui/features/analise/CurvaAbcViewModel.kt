package com.example.portrasdobalcao.ui.features.analise

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.model.EscolhaPeriodo
import com.example.portrasdobalcao.domain.model.OpcaoPeriodo
import com.example.portrasdobalcao.domain.podeVerCusto
import com.example.portrasdobalcao.domain.repository.VendaRepository
import com.example.portrasdobalcao.domain.usecase.LinhaAbc
import com.example.portrasdobalcao.domain.usecase.calcularPeriodo
import com.example.portrasdobalcao.domain.usecase.curvaAbc
import com.example.portrasdobalcao.ui.UiState
import com.example.portrasdobalcao.ui.observarDaLoja
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/*
 * O que faz: calcula a curva ABC das vendas do período.
 * Por que existe: mostra quais produtos trazem a maior parte da receita.
 * O que quebra se sumir: a tela Curva ABC não abre.
 */
class CurvaAbcViewModel(sessao: SessaoRepository, vendas: VendaRepository) : ViewModel() {
    private val tentativa = MutableStateFlow(0)
    val periodo = MutableStateFlow(EscolhaPeriodo(OpcaoPeriodo.TRINTA_DIAS))

    @OptIn(ExperimentalCoroutinesApi::class)
    val estado: StateFlow<UiState<List<LinhaAbc>>> = sessao.observarDaLoja(tentativa) { loja ->
        if (!loja.papel.podeVerCusto()) return@observarDaLoja flowOf(emptyList<LinhaAbc>())
        periodo.flatMapLatest { escolha ->
            vendas.observarDoPeriodo(loja.lojaId, calcularPeriodo(escolha)).map(::curvaAbc)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Carregando)

    fun tentarDeNovo() {
        tentativa.value++
    }
}
