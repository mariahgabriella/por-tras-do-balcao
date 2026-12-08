// O que faz: os três botões do app (principal, secundário e de texto), todos com 48 dp de altura.
// Por que existe: um botão só muda de aparência aqui, e o botão desativado explica o motivo.
// O que quebra se sumir: as telas ficam sem botões padronizados.

package com.example.portrasdobalcao.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.ui.theme.Espaco
import com.example.portrasdobalcao.ui.theme.Raio

private val AlturaDoBotao = Espaco.AlvoDeToque

// Conteúdo de todos os botões: ícone opcional e texto.
@Composable
private fun ConteudoDoBotao(texto: String, icone: ImageVector?) {
    if (icone != null) {
        Icon(icone, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(Espaco.Pequeno))
    }
    Text(texto, fontWeight = FontWeight.Bold)
}

// Explica por que o botão não funciona; só aparece quando ele está desativado.
@Composable
private fun Motivo(motivo: String?, ativo: Boolean) {
    if (ativo || motivo == null) return
    Text(
        motivo,
        modifier = Modifier.padding(top = Espaco.Minimo),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

// A ação principal da tela. Só deve haver uma por tela.
@Composable
fun BotaoPrimario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    motivoDesativado: String? = null,
    icone: ImageVector? = null,
) {
    Column(modifier) {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().heightIn(min = AlturaDoBotao),
            shape = RoundedCornerShape(Raio.Medio),
        ) { ConteudoDoBotao(texto, icone) }
        Motivo(motivoDesativado, enabled)
    }
}

// Ação importante, mas que não é a principal.
@Composable
fun BotaoSecundario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    motivoDesativado: String? = null,
    icone: ImageVector? = null,
) {
    Column(modifier) {
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().heightIn(min = AlturaDoBotao),
            shape = RoundedCornerShape(Raio.Medio),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) { ConteudoDoBotao(texto, icone) }
        Motivo(motivoDesativado, enabled)
    }
}

// Ação leve. Com perigo = true, serve para ações que apagam ou escondem algo.
@Composable
fun BotaoTexto(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    perigo: Boolean = false,
    icone: ImageVector? = null,
) {
    val cores = if (perigo) {
        ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
    } else {
        ButtonDefaults.textButtonColors()
    }
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = AlturaDoBotao),
        colors = cores,
    ) { ConteudoDoBotao(texto, icone) }
}
