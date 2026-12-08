package com.kaigang.balcao.ui.features.categorias

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kaigang.balcao.R
import com.kaigang.balcao.data.firebase.SessaoRepository
import com.kaigang.balcao.domain.model.Categoria
import com.kaigang.balcao.domain.model.EstadoSessao
import com.kaigang.balcao.domain.podeGerirCatalogo
import com.kaigang.balcao.domain.repository.CategoriaRepository
import com.kaigang.balcao.domain.repository.ProdutoRepository
import com.kaigang.balcao.ui.UiState
import com.kaigang.balcao.ui.observarDaLoja
import com.kaigang.balcao.util.normalizar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ItemCategoria(val categoria: Categoria, val emUso: Boolean)

// Diálogo de criar (categoria == null) ou renomear.
data class EdicaoCategoria(
    val categoria: Categoria?,
    val nome: String,
    @StringRes val erro: Int? = null,
)

data class CategoriasUiState(
    val tela: UiState<List<ItemCategoria>> = UiState.Carregando,
    val edicao: EdicaoCategoria? = null,
)

/*
 * O que faz: cria, renomeia e remove categorias.
 * Por que existe: categoria é um cadastro da loja.
 * O que quebra se sumir: não há como arrumar categorias.
 */
class CategoriasViewModel(
    private val sessao: SessaoRepository,
    private val categorias: CategoriaRepository,
    produtos: ProdutoRepository,
) : ViewModel() {
    private val tentativa = MutableStateFlow(0)
    private val edicao = MutableStateFlow<EdicaoCategoria?>(null)

    // Uma categoria está em uso se algum produto, mesmo arquivado, aponta para ela.
    private val lista = sessao.observarDaLoja(tentativa) { loja ->
        combine(
            categorias.observar(loja.lojaId),
            produtos.observarAtivos(loja.lojaId),
            produtos.observarArquivados(loja.lojaId),
        ) { cats, ativos, arquivados ->
            val usadas = (ativos + arquivados).map { it.categoriaId }.toSet()
            cats.map { ItemCategoria(it, it.id in usadas) }
        }
    }

    val estado: StateFlow<CategoriasUiState> = combine(lista, edicao) { dados, aberta ->
        val tela = if (dados is UiState.Sucesso && dados.itens.isEmpty()) UiState.Vazio else dados
        CategoriasUiState(tela, aberta)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CategoriasUiState())

    private fun lojaAtual() = (sessao.estado.value as? EstadoSessao.ComLoja)?.takeIf { it.papel.podeGerirCatalogo() }

    fun tentarDeNovo() {
        tentativa.value++
    }

    fun abrirEdicao(categoria: Categoria?) {
        edicao.value = EdicaoCategoria(categoria, categoria?.nome.orEmpty())
    }

    fun onNomeChange(nome: String) = edicao.update { it?.copy(nome = nome, erro = null) }

    fun fecharEdicao() {
        edicao.value = null
    }

    // Recusa nome vazio ou igual a outro, sem diferenciar acento ou maiúscula.
    fun salvar() {
        val loja = lojaAtual() ?: return
        val atual = edicao.value ?: return
        val nome = atual.nome.trim()
        val itens = (estado.value.tela as? UiState.Sucesso)?.itens.orEmpty()
        val repetida = itens.any {
            it.categoria.id != atual.categoria?.id && it.categoria.nomeNormalizado == normalizar(nome)
        }
        val erro = when {
            nome.isEmpty() -> R.string.comum_campo_vazio
            repetida -> R.string.categoria_erro_repetida
            else -> null
        }
        if (erro != null) {
            edicao.value = atual.copy(erro = erro)
            return
        }
        fecharEdicao()
        viewModelScope.launch {
            if (atual.categoria == null) {
                categorias.criar(loja.lojaId, nome)
            } else {
                categorias.renomear(loja.lojaId, atual.categoria.id, nome)
            }
        }
    }

    fun remover(item: ItemCategoria) {
        val loja = lojaAtual() ?: return
        if (item.emUso) return
        viewModelScope.launch { categorias.remover(loja.lojaId, item.categoria.id) }
    }
}
