// O que faz: mostra uma mensagem de sucesso na parte de baixo, com "Desfazer" quando houver como.
// Por que existe: toda ação que muda algo avisa do mesmo jeito.
// O que quebra se sumir: as telas perdem o aviso padronizado.

package com.example.portrasdobalcao.ui.components

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult

// Devolve verdadeiro se a pessoa tocou em "Desfazer". Sem rótulo, é só um aviso.
suspend fun SnackbarHostState.avisar(mensagem: String, rotuloDesfazer: String? = null): Boolean {
    val resultado = showSnackbar(
        message = mensagem,
        actionLabel = rotuloDesfazer,
        duration = if (rotuloDesfazer == null) SnackbarDuration.Short else SnackbarDuration.Long,
    )
    return resultado == SnackbarResult.ActionPerformed
}
