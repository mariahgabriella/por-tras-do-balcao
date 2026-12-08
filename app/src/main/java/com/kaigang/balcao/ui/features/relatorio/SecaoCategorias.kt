package com.kaigang.balcao.ui.features.relatorio

import androidx.compose.foundation.layout.Column
import com.kaigang.balcao.ui.theme.Espaco
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kaigang.balcao.R
import com.kaigang.balcao.ui.components.CartaoApp
import com.kaigang.balcao.util.formatarCentavos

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
