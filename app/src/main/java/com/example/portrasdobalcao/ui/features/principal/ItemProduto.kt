package com.example.portrasdobalcao.ui.features.principal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.ui.draw.clip
import com.example.portrasdobalcao.R
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import com.example.portrasdobalcao.ui.components.FotoProduto
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.ui.components.SeloEstoqueBaixo
import com.example.portrasdobalcao.ui.components.rotulo

// Um produto na lista: nome, categoria, quantidade com unidade e o selo de estoque baixo.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemProduto(
    item: ItemProdutoUi,
    podeGerir: Boolean,
    onClick: () -> Unit,
    onArquivar: () -> Unit,
    onRestaurar: () -> Unit,
) {
    val produto = item.produto
    if (!podeGerir || !produto.ativo) {
        CartaoProduto(item, onClick, onRestaurar.takeIf { podeGerir && !produto.ativo })
        return
    }
    // Deslizar para a esquerda arquiva; a lista se atualiza sozinha.
    val deslize = rememberSwipeToDismissBoxState(
        confirmValueChange = { valor ->
            if (valor == SwipeToDismissBoxValue.EndToStart) onArquivar()
            false
        },
    )
    SwipeToDismissBox(
        state = deslize,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(end = 24.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Icon(
                    Icons.Outlined.Archive,
                    contentDescription = stringResource(R.string.produto_arquivar),
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        },
    ) {
        CartaoProduto(item, onClick, onRestaurar = null)
    }
}

// O cartão em si. Produto arquivado mostra o aviso e, para gestor, o botão de restaurar.
@Composable
private fun CartaoProduto(
    item: ItemProdutoUi,
    onClick: () -> Unit,
    onRestaurar: (() -> Unit)?,
) {
    val produto = item.produto
    CartaoApp(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Enquanto a foto não sobe, a lista mostra o ícone.
            FotoProduto(produto.fotoUrl, produto.nome, Modifier.size(56.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(produto.nome, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    item.categoria,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!produto.ativo) {
                    Text(stringResource(R.string.produto_arquivado), style = MaterialTheme.typography.labelSmall)
                    onRestaurar?.let {
                        TextButton(onClick = it) { Text(stringResource(R.string.produto_restaurar)) }
                    }
                }
                if (produto.estoqueBaixo) {
                    Spacer(Modifier.height(6.dp))
                    SeloEstoqueBaixo()
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    produto.quantidadeTotal.toString(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    stringResource(produto.unidade.rotulo),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
