package com.example.portrasdobalcao.ui.features.principal

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.StatusEstoque
import com.example.portrasdobalcao.ui.components.CardProduto
import com.example.portrasdobalcao.ui.components.SeloStatus
import com.example.portrasdobalcao.ui.components.rotulo

// Um produto na lista: nome, categoria, selo de estoque baixo e, à direita, a quantidade com a unidade.
// "Ocultar" e "Mostrar de novo" são botões visíveis; não dependem de deslizar o card.
@Composable
fun ItemProduto(
    item: ItemProdutoUi,
    podeGerir: Boolean,
    onClick: () -> Unit,
    onArquivar: () -> Unit,
    onRestaurar: () -> Unit,
) {
    val produto = item.produto
    CardProduto(
        produto = produto,
        informacao = item.categoria,
        onClick = onClick,
        selo = {
            if (!produto.ativo) {
                Text(stringResource(R.string.produto_arquivado), style = MaterialTheme.typography.labelSmall)
                if (podeGerir) {
                    TextButton(onClick = onRestaurar) { Text(stringResource(R.string.produto_restaurar)) }
                }
            }
            if (item.grupo.estoqueBaixo) SeloStatus(StatusEstoque.ACABANDO)
            // Pai com variações não é ocultado daqui: cada variação tem o seu botão.
            if (podeGerir && produto.ativo && !item.grupo.ehPai) {
                TextButton(onClick = onArquivar) { Text(stringResource(R.string.produto_arquivar)) }
            }
        },
        fim = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    item.grupo.quantidade.toString(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    stringResource(produto.unidade.rotulo),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}
