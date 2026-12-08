package com.kaigang.balcao.ui.features.analise

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kaigang.balcao.data.firebase.DIAS_PARADO_PADRAO
import com.kaigang.balcao.data.firebase.LojaRepository
import com.kaigang.balcao.data.firebase.SessaoRepository
import com.kaigang.balcao.domain.model.Produto
import com.kaigang.balcao.domain.model.TipoMovimento
import com.kaigang.balcao.domain.podeVerCusto
import com.kaigang.balcao.domain.repository.MovimentoRepository
import com.kaigang.balcao.domain.repository.ProdutoRepository
import com.kaigang.balcao.domain.usecase.inicioDaJanelaParada
import com.kaigang.balcao.domain.usecase.produtosParados
import com.kaigang.balcao.ui.UiState
import com.kaigang.balcao.ui.observarDaLoja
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

    @OptIn(ExperimentalCoroutinesApi::class)
    val estado: StateFlow<UiState<List<Produto>>> = sessao.observarDaLoja(tentativa) { loja ->
        if (!loja.papel.podeVerCusto()) return@observarDaLoja flowOf(emptyList<Produto>())
        lojas.observar(loja.lojaId)
            .map { it?.diasParado ?: DIAS_PARADO_PADRAO }
            .distinctUntilChanged()
            .flatMapLatest { quantos ->
                dias.value = quantos
                val agora = System.currentTimeMillis()
                combine(
                    produtos.observarAtivos(loja.lojaId),
                    movimentos.observarDesde(loja.lojaId, inicioDaJanelaParada(quantos, agora), saidas),
                ) { lista, lidos -> produtosParados(lista, lidos, quantos, agora) }
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Carregando)

    fun tentarDeNovo() {
        tentativa.value++
    }
}
