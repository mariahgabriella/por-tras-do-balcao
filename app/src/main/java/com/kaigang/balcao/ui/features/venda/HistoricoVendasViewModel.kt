package com.kaigang.balcao.ui.features.venda

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kaigang.balcao.data.firebase.EquipeRepository
import com.kaigang.balcao.data.firebase.SessaoRepository
import com.kaigang.balcao.domain.model.Venda
import com.kaigang.balcao.domain.podeVerCusto
import com.kaigang.balcao.domain.repository.VendaRepository
import com.kaigang.balcao.ui.UiState
import com.kaigang.balcao.ui.observarDaLoja
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

private const val POR_PAGINA = 50

data class LinhaVenda(val venda: Venda, val vendedor: String)

data class ListaVendas(
    val vendas: List<LinhaVenda>,
    val temMais: Boolean,
    val verCusto: Boolean,
)

/*
 * O que faz: lista as vendas mais recentes, 50 por vez.
 * Por que existe: é o histórico de vendas.
 * O que quebra se sumir: não há como consultar o que foi vendido.
 */
class HistoricoVendasViewModel(
    sessao: SessaoRepository,
    vendas: VendaRepository,
    equipe: EquipeRepository,
) : ViewModel() {
    private val tentativa = MutableStateFlow(0)
    private val limite = MutableStateFlow(POR_PAGINA)

    @OptIn(ExperimentalCoroutinesApi::class)
    val estado: StateFlow<UiState<ListaVendas>> = sessao.observarDaLoja(tentativa) { loja ->
        limite.flatMapLatest { quantas ->
            combine(
                vendas.observarRecentes(loja.lojaId, quantas),
                equipe.observarMembros(loja.lojaId),
            ) { lista, membros ->
                val nomes = membros.associate { it.uid to it.nome }
                ListaVendas(
                    vendas = lista.map { LinhaVenda(it, nomes[it.uid] ?: "—") },
                    temMais = lista.size >= quantas,
                    verCusto = loja.papel.podeVerCusto(),
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Carregando)

    fun carregarMais() {
        limite.value += POR_PAGINA
    }

    fun tentarDeNovo() {
        tentativa.value++
    }
}
