// O que faz: o chip de filtro do app, com marca de seleção além da cor.
// Por que existe: todos os filtros (ordem, período, ocultos) têm a mesma cara.
// O que quebra se sumir: as telas ficam sem chips padronizados.

package com.example.portrasdobalcao.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.ui.theme.Raio

// Um filtro. Marcado mostra um "certo" e muda de cor, para não depender só da cor.
@Composable
fun ChipApp(
    rotulo: String,
    selecionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icone: ImageVector? = null,
) {
    val cores = MaterialTheme.colorScheme
    FilterChip(
        selected = selecionado,
        onClick = onClick,
        modifier = modifier,
        label = { Text(rotulo) },
        shape = androidx.compose.foundation.shape.RoundedCornerShape(Raio.Pequeno),
        leadingIcon = when {
            selecionado -> { { Icon(Icons.Default.Check, contentDescription = null, Modifier.size(18.dp)) } }
            icone != null -> { { Icon(icone, contentDescription = null, Modifier.size(18.dp)) } }
            else -> null
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = cores.primary,
            selectedLabelColor = cores.onPrimary,
            selectedLeadingIconColor = cores.onPrimary,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selecionado,
            borderColor = cores.outline,
            selectedBorderColor = cores.primary,
        ),
    )
}
