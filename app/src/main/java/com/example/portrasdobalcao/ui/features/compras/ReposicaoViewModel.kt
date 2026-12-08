package com.example.portrasdobalcao.ui.features.compras

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.model.EstadoSessao
import com.example.portrasdobalcao.domain.model.ITENS_MAXIMOS_POR_PEDIDO
import com.example.portrasdobalcao.domain.model.ItemPedido
import com.example.portrasdobalcao.domain.model.PedidoCompra
import com.example.portrasdobalcao.domain.podeGerirCatalogo
import com.example.portrasdobalcao.domain.repository.FornecedorRepository
import com.example.portrasdobalcao.domain.repository.PedidoCompraRepository
import com.example.portrasdobalcao.domain.repository.ProdutoRepository
import com.example.portrasdobalcao.domain.usecase.GrupoReposicao
import com.example.portrasdobalcao.domain.usecase.sugerirReposicao
import com.example.portrasdobalcao.ui.UiState
import com.example.portrasdobalcao.ui.observarDaLoja
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class ReposicaoUiState(
    val tela: UiState<List<GrupoReposicao>> = UiState.Carregando,
    // Quantidades que a pessoa mudou, por produto.
    val digitado: Map<String, String> = emptyMap(),
)

/*
 * O que faz: mostra o que repor e gera o rascunho de cada fornecedor.
 * Por que existe: é a tela de reposição sugerida.
 * O que quebra se sumir: o pedido precisa ser montado item por item.
 */
class ReposicaoViewModel(
    private val sessao: SessaoRepository,
    produtos: ProdutoRepository,
    fornecedores: FornecedorRepository,
    private val pedidos: PedidoCompraRepository,
) : ViewModel() {
    private val tentativa = MutableStateFlow(0)
    private val digitado = MutableStateFlow(emptyMap<String, String>())

    private val grupos = sessao.observarDaLoja(tentativa) { loja ->
        combine(
            produtos.observarAtivos(loja.lojaId),
            fornecedores.observarTodos(loja.lojaId),
            ::sugerirReposicao,
        )
    }

    val estado: StateFlow<ReposicaoUiState> = combine(grupos, digitado) { dados, textos ->
        val tela = if (dados is UiState.Sucesso && dados.itens.isEmpty()) UiState.Vazio else dados
        ReposicaoUiState(tela, textos)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReposicaoUiState())

    fun onQuantidadeChange(produtoId: String, texto: String) {
        if (texto.all { it.isDigit() }) digitado.update { it + (produtoId to texto) }
    }

    // Cria o rascunho com o custo atual e devolve o id. Quantidade zero fica de fora.
    fun gerarPedido(grupo: GrupoReposicao): String? {
        val loja = sessao.estado.value as? EstadoSessao.ComLoja ?: return null
        if (!loja.papel.podeGerirCatalogo()) return null
        val fornecedor = grupo.fornecedor ?: return null
        val itens = grupo.sugestoes.mapNotNull { sugestao ->
            val texto = digitado.value[sugestao.produto.id]
            val quantidade = if (texto == null) sugestao.quantidade else texto.toIntOrNull() ?: 0
            val produto = sugestao.produto
            ItemPedido(produto.id, produto.nome, quantidade, produto.precoCustoCentavos)
                .takeIf { quantidade > 0 }
        }
        if (itens.isEmpty()) return null
        // Acima do limite, os itens são divididos em mais de um rascunho.
        return itens.chunked(ITENS_MAXIMOS_POR_PEDIDO)
            .map { pedidos.salvar(loja.lojaId, PedidoCompra(fornecedorId = fornecedor.id, itens = it)) }
            .first()
    }

    fun tentarDeNovo() {
        tentativa.value++
    }
}
