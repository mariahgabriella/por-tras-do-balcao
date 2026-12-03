package com.example.portrasdobalcao.ui.features.estoque

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.model.Local
import com.example.portrasdobalcao.domain.model.Papel
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.repository.LocalRepository
import com.example.portrasdobalcao.domain.repository.ProdutoRepository
import com.example.portrasdobalcao.domain.usecase.semAgrupadores
import com.example.portrasdobalcao.ui.UiState
import com.example.portrasdobalcao.ui.observarDaLoja
import com.example.portrasdobalcao.util.normalizar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

// Um produto e o saldo mostrado: do local escolhido ou o total.
data class ItemEstoque(val produto: Produto, val saldo: Int)

// O que foi escolhido na tela.
data class FiltrosEstoque(
    val localId: String? = null,
    val soEstoqueBaixo: Boolean = false,
    // Preenchido pelo leitor de código de barras.
    val codigo: String? = null,
)

data class EstoqueUiState(
    val tela: UiState<List<ItemEstoque>> = UiState.Carregando,
    val locais: List<Local> = emptyList(),
    val papel: Papel = Papel.FUNCIONARIO,
    val filtros: FiltrosEstoque = FiltrosEstoque(),
)

private data class Dados(val papel: Papel, val produtos: List<Produto>, val locais: List<Local>)

/*
 * O que faz: monta a lista de saldos da aba Estoque.
 * Por que existe: a tela só desenha o estado.
 * O que quebra se sumir: a aba Estoque não abre.
 */
class EstoqueViewModel(
    sessao: SessaoRepository,
    produtos: ProdutoRepository,
    locais: LocalRepository,
) : ViewModel() {
    private val tentativa = MutableStateFlow(0)
    private val filtros = MutableStateFlow(FiltrosEstoque())

    private val dados = sessao.observarDaLoja(tentativa) { loja ->
        combine(produtos.observarAtivos(loja.lojaId), locais.observar(loja.lojaId)) { lista, onde ->
            // O produto que agrupa variações não tem estoque.
            Dados(loja.papel, semAgrupadores(lista), onde)
        }
    }

    val estado: StateFlow<EstoqueUiState> = combine(dados, filtros, ::montar)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EstoqueUiState())

    private fun montar(dados: UiState<Dados>, escolha: FiltrosEstoque): EstoqueUiState {
        if (dados !is UiState.Sucesso) {
            val outro: UiState<List<ItemEstoque>> = if (dados is UiState.Erro) dados else UiState.Carregando
            return EstoqueUiState(tela = outro, filtros = escolha)
        }
        val loja = dados.itens
        // Um local removido deixa de valer como filtro.
        val localId = escolha.localId?.takeIf { id -> loja.locais.any { it.id == id } }
        val itens = loja.produtos
            .filter { !escolha.soEstoqueBaixo || it.estoqueBaixo }
            .filter { escolha.codigo == null || it.codigoBarras == escolha.codigo }
            .sortedBy { normalizar(it.nome) }
            .map { ItemEstoque(it, if (localId == null) it.quantidadeTotal else it.estoquePorLocal[localId] ?: 0) }
        return EstoqueUiState(
            tela = if (loja.produtos.isEmpty()) UiState.Vazio else UiState.Sucesso(itens),
            locais = loja.locais,
            papel = loja.papel,
            filtros = escolha.copy(localId = localId),
        )
    }

    fun onFiltrosChange(novos: FiltrosEstoque) {
        filtros.value = novos
    }

    fun tentarDeNovo() {
        tentativa.value++
    }
}
