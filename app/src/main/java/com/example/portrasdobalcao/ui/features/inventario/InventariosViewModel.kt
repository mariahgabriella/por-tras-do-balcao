package com.example.portrasdobalcao.ui.features.inventario

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.model.EstadoSessao
import com.example.portrasdobalcao.domain.model.Inventario
import com.example.portrasdobalcao.domain.model.Local
import com.example.portrasdobalcao.domain.podeGerirCatalogo
import com.example.portrasdobalcao.domain.repository.InventarioRepository
import com.example.portrasdobalcao.domain.repository.LocalRepository
import com.example.portrasdobalcao.ui.UiState
import com.example.portrasdobalcao.ui.observarDaLoja
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ListaInventarios(val inventarios: List<Inventario>, val locais: List<Local>)

/*
 * O que faz: lista os inventários e começa um novo.
 * Por que existe: é a tela Estoque → Inventário.
 * O que quebra se sumir: não há como abrir uma contagem.
 */
class InventariosViewModel(
    private val sessao: SessaoRepository,
    private val inventarios: InventarioRepository,
    locais: LocalRepository,
) : ViewModel() {
    private val tentativa = MutableStateFlow(0)

    val estado: StateFlow<UiState<ListaInventarios>> = sessao.observarDaLoja(tentativa) { loja ->
        combine(inventarios.observarTodos(loja.lojaId), locais.observar(loja.lojaId), ::ListaInventarios)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Carregando)

    // Devolve o id para a tela abrir a contagem, ou null para quem não pode.
    fun iniciar(localId: String): String? {
        val loja = sessao.estado.value as? EstadoSessao.ComLoja ?: return null
        if (!loja.papel.podeGerirCatalogo()) return null
        return inventarios.criar(loja.lojaId, localId)
    }

    fun tentarDeNovo() {
        tentativa.value++
    }
}
