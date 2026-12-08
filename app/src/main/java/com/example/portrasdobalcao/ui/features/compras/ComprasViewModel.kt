package com.example.portrasdobalcao.ui.features.compras

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.model.Fornecedor
import com.example.portrasdobalcao.domain.model.PedidoCompra
import com.example.portrasdobalcao.domain.repository.FornecedorRepository
import com.example.portrasdobalcao.domain.repository.PedidoCompraRepository
import com.example.portrasdobalcao.ui.UiState
import com.example.portrasdobalcao.ui.observarDaLoja
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ListaCompras(val pedidos: List<PedidoCompra>, val fornecedores: List<Fornecedor>)

/*
 * O que faz: lista os pedidos de compra.
 * Por que existe: é a tela Estoque → Compras.
 * O que quebra se sumir: a tela Compras não abre.
 */
class ComprasViewModel(
    sessao: SessaoRepository,
    pedidos: PedidoCompraRepository,
    fornecedores: FornecedorRepository,
) : ViewModel() {
    private val tentativa = MutableStateFlow(0)

    val estado: StateFlow<UiState<ListaCompras>> = sessao.observarDaLoja(tentativa) { loja ->
        combine(pedidos.observarTodos(loja.lojaId), fornecedores.observarTodos(loja.lojaId), ::ListaCompras)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Carregando)

    fun tentarDeNovo() {
        tentativa.value++
    }
}
