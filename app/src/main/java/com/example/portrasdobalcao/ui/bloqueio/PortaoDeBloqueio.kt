package com.example.portrasdobalcao.ui.bloqueio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.portrasdobalcao.AppContainer
import com.example.portrasdobalcao.domain.model.EstadoSessao
import kotlinx.coroutines.launch

/*
 * O que faz: mostra o conteúdo ou a tela de bloqueio.
 * Por que existe: bloqueado, o conteúdo nem é desenhado.
 * O que quebra se sumir: o bloqueio não cobre nada.
 */
@Composable
fun PortaoDeBloqueio(container: AppContainer, conteudo: @Composable () -> Unit) {
    val controle = container.controleDeBloqueio
    val ligado by controle.ligado.collectAsStateWithLifecycle()
    val bloqueado by controle.bloqueado.collectAsStateWithLifecycle()
    val sessao by container.sessaoRepository.estado.collectAsStateWithLifecycle()
    // Guarda a navegação enquanto o conteúdo está fora da tela.
    val guardado = rememberSaveableStateHolder()
    val escopo = rememberCoroutineScope()

    // Antes de saber a preferência, nada aparece.
    val querBloqueio = ligado ?: return
    // Sem conta não há o que proteger, e o login precisa aparecer.
    if (querBloqueio && bloqueado && sessao != EstadoSessao.Deslogado) {
        TelaBloqueio(
            onDesbloquear = controle::desbloquear,
            onSair = {
                escopo.launch { container.authRepository.sair() }
            },
        )
    } else {
        guardado.SaveableStateProvider("conteudo") { conteudo() }
    }
}
