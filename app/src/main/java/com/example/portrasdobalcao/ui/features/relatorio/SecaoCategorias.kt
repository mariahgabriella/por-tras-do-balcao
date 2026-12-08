package com.example.portrasdobalcao.ui.features.relatorio

import androidx.compose.foundation.layout.Column
import com.example.portrasdobalcao.ui.theme.Espaco
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.util.formatarCentavos

// Investido, receita e lucro de uma categoria.
@Composable
fun ItemCategoriaRelatorio(item: CategoriaRelatorio) {
    val resultado = item.resultado
    CartaoApp(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(Espaco.Medio)) {
            Text(
                item.nome.ifEmpty { stringResource(R.string.relatorio_sem_categoria) },
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                stringResource(
                    R.string.relatorio_linha_categoria,
                    formatarCentavos(resultado.investidoCentavos),
                    formatarCentavos(resultado.receitaCentavos),
                    formatarCentavos(resultado.lucroCentavos),
                ),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
