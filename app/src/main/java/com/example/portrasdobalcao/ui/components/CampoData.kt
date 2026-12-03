package com.example.portrasdobalcao.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.util.formatarData

/*
 * O que faz: botão que abre o calendário e devolve a data escolhida (meia-noite em UTC).
 * Por que existe: validade e previsão de pedido são datas opcionais.
 * O que quebra se sumir: não há como informar datas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampoData(rotulo: String, valor: Long?, onChange: (Long?) -> Unit) {
    var aberto by rememberSaveable { mutableStateOf(false) }
    Row {
        OutlinedButton(onClick = { aberto = true }) {
            Text(if (valor == null) rotulo else "$rotulo: ${formatarData(valor)}")
        }
        if (valor != null) {
            TextButton(onClick = { onChange(null) }) { Text(stringResource(R.string.comum_limpar)) }
        }
    }
    if (!aberto) return
    val estado = rememberDatePickerState(initialSelectedDateMillis = valor)
    DatePickerDialog(
        onDismissRequest = { aberto = false },
        confirmButton = {
            TextButton(onClick = {
                aberto = false
                onChange(estado.selectedDateMillis)
            }) {
                Text(stringResource(R.string.comum_confirmar))
            }
        },
        dismissButton = {
            TextButton(onClick = { aberto = false }) { Text(stringResource(R.string.comum_cancelar)) }
        },
    ) {
        DatePicker(estado)
    }
}
