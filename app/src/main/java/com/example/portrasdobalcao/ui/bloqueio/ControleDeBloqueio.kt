package com.example.portrasdobalcao.ui.bloqueio

import android.os.SystemClock
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.example.portrasdobalcao.data.prefs.PreferenciasRepository
import com.example.portrasdobalcao.domain.usecase.passouOTempo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn

/*
 * O que faz: decide quando o app fica bloqueado: na abertura, ao voltar do segundo plano e parado.
 * Por que existe: o bloqueio vale para o app inteiro, não para uma tela.
 * O que quebra se sumir: o bloqueio não funciona.
 */
class ControleDeBloqueio(
    preferencias: PreferenciasRepository,
    escopo: CoroutineScope,
    private val relogio: () -> Long = SystemClock::elapsedRealtime,
) : DefaultLifecycleObserver {
    // Todo processo novo começa bloqueado; só vale se o bloqueio estiver ligado.
    private val _bloqueado = MutableStateFlow(true)
    val bloqueado: StateFlow<Boolean> = _bloqueado.asStateFlow()

    // Nulo enquanto a preferência não foi lida.
    val ligado: StateFlow<Boolean?> =
        preferencias.biometriaAtiva.stateIn(escopo, SharingStarted.Eagerly, null)
    private val minutos: StateFlow<Int> =
        preferencias.bloqueioMinutos.stateIn(escopo, SharingStarted.Eagerly, 0)

    private var saiuEm: Long? = null
    private var ultimoToque = relogio()

    // O app inteiro foi para o segundo plano.
    override fun onStop(owner: LifecycleOwner) {
        saiuEm = relogio()
    }

    override fun onStart(owner: LifecycleOwner) {
        val desde = saiuEm ?: return
        saiuEm = null
        if (passouOTempo(desde, relogio(), minutos.value)) _bloqueado.value = true
    }

    fun tocou() {
        ultimoToque = relogio()
    }

    // Chamado de tempos em tempos com o app aberto.
    fun conferirInatividade() {
        // "Imediato" vale só para a saída do app; parado, bloquearia o tempo todo.
        val limite = minutos.value.takeIf { it > 0 } ?: return
        if (passouOTempo(ultimoToque, relogio(), limite)) _bloqueado.value = true
    }

    fun desbloquear() {
        saiuEm = null
        tocou()
        _bloqueado.value = false
    }
}
