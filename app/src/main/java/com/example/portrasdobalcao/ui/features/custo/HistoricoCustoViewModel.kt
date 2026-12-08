package com.example.portrasdobalcao.ui.features.custo

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.data.firebase.EquipeRepository
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.model.RegistroCusto
import com.example.portrasdobalcao.domain.podeVerCusto
import com.example.portrasdobalcao.domain.repository.ProdutoRepository
import com.example.portrasdobalcao.domain.usecase.variacaoPercentual
import com.example.portrasdobalcao.ui.UiState
import com.example.portrasdobalcao.ui.observarDaLoja
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class LinhaCusto(
    val registro: RegistroCusto,
    val usuario: String,
    // Em relação ao registro anterior no tempo.
    val variacao: Double?,
    // Quanto mudou em centavos; nulo no primeiro custo registrado.
    val diferencaCentavos: Long?,
)

/*
 * O que faz: monta o histórico de custo de um produto.
 * Por que existe: a variação e o nome do usuário não são gravados no registro.
 * O que quebra se sumir: a tela de custo não abre.
 */
class HistoricoCustoViewModel(
    sessao: SessaoRepository,
    produtos: ProdutoRepository,
    equipe: EquipeRepository,
    produtoId: String,
) : ViewModel() {
    private val tentativa = MutableStateFlow(0)

    val estado: StateFlow<UiState<List<LinhaCusto>>> = sessao.observarDaLoja(tentativa) { loja ->
        // Quem não vê custo recebe a lista vazia.
        if (!loja.papel.podeVerCusto()) return@observarDaLoja flowOf(emptyList<LinhaCusto>())
        combine(
            produtos.observarHistoricoCusto(loja.lojaId, produtoId),
            equipe.observarMembros(loja.lojaId).map { membros -> membros.associate { it.uid to it.nome } },
        ) { registros, nomes ->
            // A lista vem do mais novo para o mais antigo.
            registros.mapIndexed { indice, atual ->
                val anterior = registros.getOrNull(indice + 1)
                LinhaCusto(
                    registro = atual,
                    usuario = nomes[atual.uid] ?: "—",
                    variacao = anterior?.let { variacaoPercentual(it.custoCentavos, atual.custoCentavos) },
                    diferencaCentavos = anterior?.let { atual.custoCentavos - it.custoCentavos },
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Carregando)

    fun tentarDeNovo() {
        tentativa.value++
    }
}
