package com.example.portrasdobalcao.ui.features.perfil

import com.example.portrasdobalcao.ui.bloqueio.ControleDeBloqueio
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.data.prefs.PreferenciasRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AparelhoUiState(
    val avisoLigado: Boolean = false,
    val biometriaAtiva: Boolean = false,
    val bloqueioMinutos: Int = 0,
)

/*
 * O que faz: lê e grava as preferências que valem só para este aparelho.
 * Por que existe: aviso e bloqueio não dependem da loja.
 * O que quebra se sumir: os interruptores do Perfil não funcionam.
 */
class AparelhoViewModel(
    private val preferencias: PreferenciasRepository,
    private val bloqueio: ControleDeBloqueio,
) : ViewModel() {
    val estado: StateFlow<AparelhoUiState> =
        combine(
            preferencias.avisoEstoqueBaixo,
            preferencias.biometriaAtiva,
            preferencias.bloqueioMinutos,
        ) { aviso, biometria, minutos -> AparelhoUiState(aviso, biometria, minutos) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AparelhoUiState())

    fun onBloqueioMinutosChange(minutos: Int) {
        viewModelScope.launch { preferencias.salvarBloqueioMinutos(minutos) }
    }

    fun onBiometriaChange(ligada: Boolean) {
        // Quem acabou de se autenticar não é bloqueado na hora.
        if (ligada) bloqueio.desbloquear()
        viewModelScope.launch { preferencias.salvarBiometriaAtiva(ligada) }
    }

    fun onAvisoChange(ligado: Boolean) {
        viewModelScope.launch { preferencias.salvarAvisoEstoqueBaixo(ligado) }
    }
}
