package com.example.portrasdobalcao.ui.features.venda

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.ui.components.CampoComRotulo
import com.example.portrasdobalcao.ui.components.CampoDinheiro
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.ui.components.FotoDoProduto
import com.example.portrasdobalcao.ui.components.rotulo
import com.example.portrasdobalcao.util.formatarCentavos
import com.example.portrasdobalcao.util.parseCentavos

// Um produto no carrinho: foto, nome, saldo no local, quantidade e preço. O X tira o item.
@Composable
fun ItemCarrinho(
    linha: LinhaCarrinho,
    localId: String,
    podeEditarPreco: Boolean,
    onAlterar: (LinhaCarrinho) -> Unit,
    onRemover: (String) -> Unit,
) {
    val produto = linha.produto
    CartaoApp(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FotoDoProduto(produto, Modifier.size(48.dp))
                Column(Modifier.weight(1f)) {
                    Text(produto.nome, style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(
                            R.string.venda_saldo,
                            produto.estoquePorLocal[localId] ?: 0,
                            stringResource(produto.unidade.rotulo),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    if (!produto.ativo) {
                        Text(
                            stringResource(R.string.venda_item_oculto),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                IconButton(onClick = { onRemover(produto.id) }) {
                    Icon(Icons.Default.Close, stringResource(R.string.venda_tirar_item, produto.nome))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoComRotulo(
                    rotulo = stringResource(R.string.movimento_quantidade),
                    valor = linha.quantidade,
                    onValorChange = { onAlterar(linha.copy(quantidade = it)) },
                    modifier = Modifier.weight(1f),
                    teclado = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                if (podeEditarPreco) {
                    CampoDinheiro(
                        valor = linha.preco,
                        onValorChange = { onAlterar(linha.copy(preco = it)) },
                        rotulo = stringResource(R.string.venda_preco),
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    // Quem só vende vê o preço, mas não o muda.
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.venda_preco), style = MaterialTheme.typography.labelLarge)
                        Text(formatarCentavos(parseCentavos(linha.preco) ?: 0), style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}
