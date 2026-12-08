package com.example.portrasdobalcao.ui.bloqueio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.delay

private const val CONFERIR_A_CADA_MS = 10_000L

/*
 * O que faz: anota cada toque na tela e confere de tempos em tempos se o app ficou parado.
 * Por que existe: é o bloqueio por inatividade com o app aberto.
 * O que quebra se sumir: o app aberto nunca bloqueia sozinho.
 */
@Composable
fun vigiarInatividade(controle: ControleDeBloqueio): Modifier {
    LaunchedEffect(controle) {
        while (true) {
            delay(CONFERIR_A_CADA_MS)
            controle.conferirInatividade()
        }
    }
    return Modifier.pointerInput(controle) {
        awaitPointerEventScope {
            while (true) {
                // Só observa: o toque segue para quem está embaixo.
                awaitPointerEvent(PointerEventPass.Initial)
                controle.tocou()
            }
        }
    }
}
