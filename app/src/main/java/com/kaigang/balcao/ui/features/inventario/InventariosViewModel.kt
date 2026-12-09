package com.kaigang.balcao.ui.features.inventario

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kaigang.balcao.data.firebase.SessaoRepository
import com.kaigang.balcao.domain.model.EstadoSessao
import com.kaigang.balcao.domain.model.Inventario
import com.kaigang.balcao.domain.model.Local
import com.kaigang.balcao.domain.podeGerirCatalogo
import com.kaigang.balcao.domain.repository.InventarioRepository
import com.kaigang.balcao.domain.repository.LocalRepository
import com.kaigang.balcao.ui.UiState
import com.kaigang.balcao.ui.observarDaLoja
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
