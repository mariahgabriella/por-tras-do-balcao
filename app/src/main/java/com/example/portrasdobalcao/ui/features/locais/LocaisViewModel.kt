package com.example.portrasdobalcao.ui.features.locais

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.model.EstadoSessao
import com.example.portrasdobalcao.domain.model.Local
import com.example.portrasdobalcao.domain.podeGerirCatalogo
import com.example.portrasdobalcao.domain.repository.LocalRepository
import com.example.portrasdobalcao.domain.repository.ProdutoRepository
import com.example.portrasdobalcao.ui.UiState
import com.example.portrasdobalcao.ui.observarDaLoja
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class ItemLocal(val local: Local, val temSaldo: Boolean) {
    // O local padrão e os que têm estoque não podem sair.
    val podeRemover: Boolean get() = !local.padrao && !temSaldo
}

// Diálogo de criar (local == null) ou renomear.
data class EdicaoLocal(val local: Local?, val nome: String, @StringRes val erro: Int? = null)

data class LocaisUiState(
    val tela: UiState<List<ItemLocal>> = UiState.Carregando,
    val edicao: EdicaoLocal? = null,
)

/*
 * O que faz: cria, renomeia e remove locais de estoque.
 * Por que existe: uma loja pode ter mais de um lugar guardando produtos.
 * O que quebra se sumir: não há como criar um segundo local.
 */
class LocaisViewModel(
    private val sessao: SessaoRepository,
    private val locais: LocalRepository,
    produtos: ProdutoRepository,
) : ViewModel() {
    private val tentativa = MutableStateFlow(0)
    private val edicao = MutableStateFlow<EdicaoLocal?>(null)

    private val lista = sessao.observarDaLoja(tentativa) { loja ->
        combine(
            locais.observar(loja.lojaId),
            produtos.observarAtivos(loja.lojaId),
            produtos.observarArquivados(loja.lojaId),
        ) { todos, ativos, arquivados ->
            val comSaldo = (ativos + arquivados)
                .flatMap { p -> p.estoquePorLocal.filterValues { it != 0 }.keys }
                .toSet()
            todos.map { ItemLocal(it, it.id in comSaldo) }
        }
    }

    val estado: StateFlow<LocaisUiState> = combine(lista, edicao) { dados, aberta ->
        LocaisUiState(dados, aberta)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LocaisUiState())

    private fun lojaAtual() = (sessao.estado.value as? EstadoSessao.ComLoja)?.takeIf { it.papel.podeGerirCatalogo() }

    fun tentarDeNovo() {
        tentativa.value++
    }

    fun abrirEdicao(local: Local?) {
        edicao.value = EdicaoLocal(local, local?.nome.orEmpty())
    }

    fun onNomeChange(nome: String) = edicao.update { it?.copy(nome = nome, erro = null) }

    fun fecharEdicao() {
        edicao.value = null
    }

    fun salvar() {
        val loja = lojaAtual() ?: return
        val atual = edicao.value ?: return
        val nome = atual.nome.trim()
        if (nome.isEmpty()) {
            edicao.value = atual.copy(erro = R.string.comum_campo_vazio)
            return
        }
        fecharEdicao()
        if (atual.local == null) locais.criar(loja.lojaId, nome) else locais.renomear(loja.lojaId, atual.local.id, nome)
    }

    fun remover(item: ItemLocal) {
        val loja = lojaAtual() ?: return
        if (item.podeRemover) locais.remover(loja.lojaId, item.local.id)
    }
}
