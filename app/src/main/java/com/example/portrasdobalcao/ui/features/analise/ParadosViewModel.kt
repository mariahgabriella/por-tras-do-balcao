package com.example.portrasdobalcao.ui.features.analise

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.data.firebase.DIAS_PARADO_PADRAO
import com.example.portrasdobalcao.data.firebase.LojaRepository
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.model.TipoMovimento
import com.example.portrasdobalcao.domain.podeVerCusto
import com.example.portrasdobalcao.domain.repository.MovimentoRepository
import com.example.portrasdobalcao.domain.repository.ProdutoRepository
import com.example.portrasdobalcao.domain.usecase.inicioDaJanelaParada
import com.example.portrasdobalcao.domain.usecase.produtosParados
import com.example.portrasdobalcao.ui.RenovadorDeDia
import com.example.portrasdobalcao.ui.UiState
import com.example.portrasdobalcao.ui.observarDaLoja
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/*
 * O que faz: lista os produtos sem saída nem venda há mais dias que o configurado.
 * Por que existe: mostra dinheiro parado na prateleira.
 * O que quebra se sumir: a tela Produtos parados não abre.
 */
class ParadosViewModel(
    sessao: SessaoRepository,
    lojas: LojaRepository,
    produtos: ProdutoRepository,
    movimentos: MovimentoRepository,
) : ViewModel() {
    private val tentativa = MutableStateFlow(0)
    private val saidas = listOf(TipoMovimento.SAIDA, TipoMovimento.VENDA)

    // Dias configurados na loja, mostrados na explicação.
    val dias = MutableStateFlow(DIAS_PARADO_PADRAO)
    private val dia = RenovadorDeDia()

    @OptIn(ExperimentalCoroutinesApi::class)
    val estado: StateFlow<UiState<List<Produto>>> = sessao.observarDaLoja(tentativa) { loja ->
        if (!loja.papel.podeVerCusto()) return@observarDaLoja flowOf(emptyList<Produto>())
        combine(
            lojas.observar(loja.lojaId).map { it?.diasParado ?: DIAS_PARADO_PADRAO }.distinctUntilChanged(),
            dia.versao,
        ) { quantos, _ -> quantos }
            .flatMapLatest { quantos ->
                dias.value = quantos
                dia.marcar()
                val agora = System.currentTimeMillis()
                combine(
                    produtos.observarAtivos(loja.lojaId),
                    movimentos.observarDesde(loja.lojaId, inicioDaJanelaParada(quantos, agora), saidas),
                ) { lista, lidos -> produtosParados(lista, lidos, quantos, agora) }
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Carregando)

    // Ao voltar para a tela: se passou da meia-noite, a janela é calculada de novo.
    fun voltouParaATela() = dia.verificar()

    fun tentarDeNovo() {
        tentativa.value++
    }
}
