// O que faz: o selo de status do estoque: Em dia, Acabando ou Zerado, com ícone e texto.
// Por que existe: a mesma situação tem sempre a mesma cor e o mesmo nome; a cor nunca vai sozinha.
// O que quebra se sumir: as listas ficam sem indicar a situação do estoque.

package com.example.portrasdobalcao.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.StatusEstoque
import com.example.portrasdobalcao.ui.theme.CorDeStatus
import com.example.portrasdobalcao.ui.theme.Espaco
import com.example.portrasdobalcao.ui.theme.status

@Composable
fun SeloStatus(status: StatusEstoque, modifier: Modifier = Modifier) {
    val cores: CorDeStatus
    val texto: Int
    val icone = when (status) {
        StatusEstoque.EM_DIA -> Icons.Default.CheckCircle
        StatusEstoque.ACABANDO -> Icons.Default.Warning
        StatusEstoque.ZERADO -> Icons.Default.Error
    }
    when (status) {
        StatusEstoque.EM_DIA -> { cores = MaterialTheme.status.sucesso; texto = R.string.status_em_dia }
        StatusEstoque.ACABANDO -> { cores = MaterialTheme.status.atencao; texto = R.string.status_acabando }
        StatusEstoque.ZERADO -> { cores = MaterialTheme.status.perigo; texto = R.string.status_zerado }
    }
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(cores.container)
            .padding(horizontal = Espaco.Pequeno, vertical = Espaco.Minimo),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icone, contentDescription = null, modifier = Modifier.size(16.dp), tint = cores.sobreContainer)
        Spacer(Modifier.width(Espaco.Minimo))
        Text(
            stringResource(texto),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = cores.sobreContainer,
        )
    }
}
