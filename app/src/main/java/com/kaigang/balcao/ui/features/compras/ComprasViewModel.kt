package com.kaigang.balcao.ui.features.compras

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kaigang.balcao.data.firebase.SessaoRepository
import com.kaigang.balcao.domain.model.Fornecedor
import com.kaigang.balcao.domain.model.PedidoCompra
import com.kaigang.balcao.domain.repository.FornecedorRepository
import com.kaigang.balcao.domain.repository.PedidoCompraRepository
import com.kaigang.balcao.ui.UiState
import com.kaigang.balcao.ui.observarDaLoja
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
