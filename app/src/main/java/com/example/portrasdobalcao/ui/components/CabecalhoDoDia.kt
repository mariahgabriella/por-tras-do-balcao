// O que faz: o título de um grupo de dia nas listas de histórico: "Hoje", "Ontem" ou a data.
// Por que existe: movimentações e vendas agrupam por dia do mesmo jeito.
// O que quebra se sumir: os históricos voltam a mostrar a data em cada linha.

package com.example.portrasdobalcao.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.ui.theme.Espaco
import com.example.portrasdobalcao.util.formatarDataLocal
import com.example.portrasdobalcao.util.inicioDoDia

// Recebe a meia-noite do dia (veja inicioDoDia).
@Composable
fun CabecalhoDoDia(diaMillis: Long, modifier: Modifier = Modifier) {
    val hoje = inicioDoDia(System.currentTimeMillis())
    val texto = when {
        diaMillis == hoje -> stringResource(R.string.dia_hoje)
        diaMillis == inicioDoDia(hoje - 1) -> stringResource(R.string.dia_ontem)
        else -> formatarDataLocal(diaMillis)
    }
    Text(
        texto,
        modifier.padding(top = Espaco.Pequeno).semantics { heading() },
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
