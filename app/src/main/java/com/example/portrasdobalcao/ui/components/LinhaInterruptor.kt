package com.example.portrasdobalcao.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/*
 * O que faz: um texto com interruptor; a linha inteira é clicável.
 * Por que existe: avisos e bloqueio usam o mesmo desenho, bom para o TalkBack.
 * O que quebra se sumir: as preferências ficam sem controle.
 */
@Composable
fun LinhaInterruptor(
    texto: String,
    ligado: Boolean,
    onChange: (Boolean) -> Unit,
    habilitado: Boolean = true,
    // Linha menor abaixo do texto, quando há algo a explicar.
    explicacao: String? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(value = ligado, enabled = habilitado, role = Role.Switch, onValueChange = onChange)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 16.dp)) {
            Text(texto, style = MaterialTheme.typography.bodyLarge)
            explicacao?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        // O clique é da linha inteira.
        Switch(checked = ligado, onCheckedChange = null, enabled = habilitado)
    }
}
