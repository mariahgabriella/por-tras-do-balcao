package com.kaigang.balcao.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.kaigang.balcao.R
import com.kaigang.balcao.domain.model.Produto
import com.kaigang.balcao.domain.usecase.lucroUnitario
import com.kaigang.balcao.domain.usecase.margemUnitaria
import com.kaigang.balcao.util.formatarCentavos
import com.kaigang.balcao.util.formatarPercentual

/*
 * O que faz: mostra o lucro e a margem de uma unidade.
 * Por que existe: lista e detalhe mostram a mesma informação, só para gestor.
 * O que quebra se sumir: a margem deixa de aparecer.
 */
@Composable
fun TextoMargem(produto: Produto) {
    // Sem preço de venda não há o que calcular.
    val lucro = lucroUnitario(produto)?.let(::formatarCentavos) ?: "—"
    val margem = margemUnitaria(produto)?.let(::formatarPercentual) ?: "—"
    Text(
        stringResource(R.string.produto_margem, lucro, margem),
        style = MaterialTheme.typography.bodySmall,
    )
}
