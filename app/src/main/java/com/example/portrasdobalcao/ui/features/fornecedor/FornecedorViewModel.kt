package com.example.portrasdobalcao.ui.features.fornecedor

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.model.EstadoSessao
import com.example.portrasdobalcao.domain.model.Fornecedor
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.repository.ProdutoRepository
import com.example.portrasdobalcao.domain.podeGerirCatalogo
import com.example.portrasdobalcao.domain.repository.FornecedorRepository
import com.example.portrasdobalcao.domain.usecase.CampoFornecedor
import com.example.portrasdobalcao.domain.usecase.validarFornecedor
import com.example.portrasdobalcao.ui.UiState
import com.example.portrasdobalcao.ui.observarDaLoja
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

// Fornecedor sendo criado ou editado.
data class EdicaoFornecedor(
    val dados: Fornecedor,
    val erros: Map<CampoFornecedor, Int> = emptyMap(),
    // Produtos ligados a este fornecedor.
    val produtos: List<Produto> = emptyList(),
)

data class FornecedoresUiState(
    val tela: UiState<List<Fornecedor>> = UiState.Carregando,
    val edicao: EdicaoFornecedor? = null,
)

/*
 * O que faz: lista, cria, edita e arquiva fornecedores.
 * Por que existe: é a tela Perfil → Fornecedores.
 * O que quebra se sumir: não há como cadastrar fornecedores.
 */
class FornecedorViewModel(
    private val sessao: SessaoRepository,
    private val fornecedores: FornecedorRepository,
    produtos: ProdutoRepository,
) : ViewModel() {
    private val tentativa = MutableStateFlow(0)
    private val edicao = MutableStateFlow<EdicaoFornecedor?>(null)

    private val dados = sessao.observarDaLoja(tentativa) { loja ->
        combine(fornecedores.observarTodos(loja.lojaId), produtos.observarAtivos(loja.lojaId)) { todos, itens ->
            todos.filter { it.ativo } to itens
        }
    }

    val estado: StateFlow<FornecedoresUiState> = combine(dados, edicao) { lidos, aberta ->
        val tela: UiState<List<Fornecedor>> = when (lidos) {
            is UiState.Sucesso -> {
                val lista = lidos.itens.first
                if (lista.isEmpty()) UiState.Vazio else UiState.Sucesso(lista)
            }
            is UiState.Erro -> lidos
            else -> UiState.Carregando
        }
        val itens = (lidos as? UiState.Sucesso)?.itens?.second.orEmpty()
        val comProdutos = aberta?.copy(
            produtos = itens.filter { aberta.dados.id.isNotEmpty() && aberta.dados.id in it.fornecedorIds }
        )
        FornecedoresUiState(tela, comProdutos)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FornecedoresUiState())

    private fun lojaAtual() = (sessao.estado.value as? EstadoSessao.ComLoja)?.takeIf { it.papel.podeGerirCatalogo() }

    fun tentarDeNovo() {
        tentativa.value++
    }

    // Nulo abre o formulário vazio.
    fun abrir(fornecedor: Fornecedor?) {
        edicao.value = EdicaoFornecedor(fornecedor ?: Fornecedor(nome = "", telefone = ""))
    }

    fun onChange(dados: Fornecedor) {
        if (!dados.telefone.all { it.isDigit() }) return
        edicao.update { it?.copy(dados = dados, erros = emptyMap()) }
    }

    fun fechar() {
        edicao.value = null
    }

    fun salvar() {
        val loja = lojaAtual() ?: return
        val atual = edicao.value ?: return
        val limpo = atual.dados.copy(
            nome = atual.dados.nome.trim(),
            email = atual.dados.email.trim(),
            documento = atual.dados.documento.trim(),
        )
        val erros = validarFornecedor(limpo)
        if (erros.isNotEmpty()) {
            edicao.value = atual.copy(erros = erros)
            return
        }
        fornecedores.salvar(loja.lojaId, limpo)
        fechar()
    }

    // Exclusão lógica: o documento continua para os pedidos antigos.
    fun arquivar() {
        val loja = lojaAtual() ?: return
        val id = edicao.value?.dados?.id?.takeIf { it.isNotEmpty() } ?: return
        fornecedores.arquivar(loja.lojaId, id)
        fechar()
    }
}
