// O que faz: o diálogo de confirmação, com título claro e botão com verbo.
// Por que existe: ocultar, remover e cancelar sempre pedem confirmação do mesmo jeito.
// O que quebra se sumir: as telas perdem a confirmação padronizada.

package com.example.portrasdobalcao.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.portrasdobalcao.R

// Com perigo = true, o botão de confirmar usa a cor de perigo (ações que apagam ou escondem).
@Composable
fun DialogoConfirmacao(
    titulo: String,
    texto: String,
    rotuloConfirmar: String,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit,
    perigo: Boolean = false,
    // Troque quando "Cancelar" confundiria, como em "Cancelar pedido?".
    rotuloCancelar: String = stringResource(R.string.comum_cancelar),
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(titulo) },
        text = { Text(texto) },
        confirmButton = { BotaoTexto(rotuloConfirmar, onConfirmar, perigo = perigo) },
        dismissButton = { BotaoTexto(rotuloCancelar, onCancelar) },
    )
}
