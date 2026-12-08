package com.example.portrasdobalcao.ui.features.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.data.prefs.PreferenciasRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AparelhoUiState(
    val avisoLigado: Boolean = false,
)

/*
 * O que faz: lê e grava as preferências que valem só para este aparelho.
 * Por que existe: aviso e bloqueio não dependem da loja.
 * O que quebra se sumir: os interruptores do Perfil não funcionam.
 */
class AparelhoViewModel(private val preferencias: PreferenciasRepository) : ViewModel() {
    val estado: StateFlow<AparelhoUiState> = preferencias.avisoEstoqueBaixo
        .map { AparelhoUiState(avisoLigado = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AparelhoUiState())

    fun onAvisoChange(ligado: Boolean) {
        viewModelScope.launch { preferencias.salvarAvisoEstoqueBaixo(ligado) }
    }
}
