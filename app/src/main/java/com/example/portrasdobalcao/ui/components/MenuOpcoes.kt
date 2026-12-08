package com.example.portrasdobalcao.ui.components

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/*
 * O que faz: campo com rótulo que abre uma lista de opções.
 * Por que existe: categoria, unidade, local e fornecedor são escolhidos de uma lista.
 * O que quebra se sumir: as telas ficam sem seletor.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> MenuOpcoes(
    rotulo: String,
    opcoes: List<Pair<T, String>>,
    selecionado: T?,
    onSelecionar: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
    mensagemErro: String? = null,
    // Itens extras no fim da lista, como "Nova categoria".
    itensExtras: (@Composable ColumnScope.(fechar: () -> Unit) -> Unit)? = null,
) {
    var aberto by rememberSaveable { mutableStateOf(false) }
    Column(modifier) {
        Text(rotulo, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        ExposedDropdownMenuBox(expanded = aberto, onExpandedChange = { aberto = enabled && it }) {
            OutlinedTextField(
                value = opcoes.firstOrNull { it.first == selecionado }?.second.orEmpty(),
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                isError = isError,
                supportingText = mensagemErro?.let { { Text(it) } },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(aberto) },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled),
            )
            ExposedDropdownMenu(expanded = aberto, onDismissRequest = { aberto = false }) {
                opcoes.forEach { (valor, texto) ->
                    DropdownMenuItem(
                        text = { Text(texto) },
                        onClick = {
                            aberto = false
                            onSelecionar(valor)
                        },
                    )
                }
                itensExtras?.invoke(this) { aberto = false }
            }
        }
    }
}
