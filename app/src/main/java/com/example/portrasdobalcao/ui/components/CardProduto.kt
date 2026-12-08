// O que faz: o card de produto: foto, nome, uma linha de informação, selo e uma ação à direita.
// Por que existe: Produtos, Estoque, Vender e as demais listas mostram o produto do mesmo jeito.
// O que quebra se sumir: cada lista voltaria a desenhar o seu próprio card.

package com.example.portrasdobalcao.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.ui.theme.Espaco

private val LadoDaFoto = 56.dp

@Composable
fun CardProduto(
    produto: Produto,
    modifier: Modifier = Modifier,
    informacao: String? = null,
    onClick: (() -> Unit)? = null,
    selo: (@Composable () -> Unit)? = null,
    // Coluna da direita: quantidade, botões + e −, preço…
    fim: @Composable () -> Unit = {},
) {
    CartaoApp(modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            Modifier.fillMaxWidth().padding(Espaco.Medio),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FotoDoProduto(produto, Modifier.size(LadoDaFoto))
            Spacer(Modifier.width(Espaco.Medio))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Espaco.Minimo)) {
                Text(
                    produto.nome,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (informacao != null) {
                    Text(
                        informacao,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                selo?.invoke()
            }
            Spacer(Modifier.width(Espaco.Pequeno))
            fim()
        }
    }
}
