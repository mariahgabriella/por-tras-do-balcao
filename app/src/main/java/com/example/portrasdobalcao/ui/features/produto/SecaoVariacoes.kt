package com.example.portrasdobalcao.ui.features.produto

import androidx.compose.foundation.layout.Arrangement
import com.example.portrasdobalcao.ui.theme.Espaco
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.ui.components.CampoComRotulo
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.ui.components.TituloSecao
import com.example.portrasdobalcao.ui.components.rotulo

// Pares atributo/valor de uma variação, como "Tamanho" e "M".
@Composable
fun CamposDeAtributos(campos: CamposProduto, editavel: Boolean, onChange: (CamposProduto) -> Unit) {
    TituloSecao(stringResource(R.string.variacao_atributos))
    campos.atributos.forEachIndexed { indice, (nome, valor) ->
        fun trocar(par: Pair<String, String>) =
            onChange(campos.copy(atributos = campos.atributos.toMutableList().also { it[indice] = par }))
        Row(horizontalArrangement = Arrangement.spacedBy(Espaco.Pequeno)) {
            CampoComRotulo(
                rotulo = stringResource(R.string.variacao_atributo),
                valor = nome,
                onValorChange = { trocar(it to valor) },
                modifier = Modifier.weight(1f),
                enabled = editavel,
            )
            CampoComRotulo(
                rotulo = stringResource(R.string.variacao_valor),
                valor = valor,
                onValorChange = { trocar(nome to it) },
                modifier = Modifier.weight(1f),
                enabled = editavel,
            )
        }
    }
    if (editavel) {
        TextButton(onClick = { onChange(campos.copy(atributos = campos.atributos + ("" to ""))) }) {
            Text(stringResource(R.string.variacao_novo_atributo))
        }
    }
}

// Lista as variações do produto e permite criar outra.
@Composable
fun SecaoVariacoes(
    estado: ProdutoFormUiState,
    onAbrir: (String) -> Unit,
    onAdicionar: () -> Unit,
) {
    val produto = estado.original ?: return
    // Uma variação não pode ter variações.
    if (produto.produtoPaiId != null) return
    if (!estado.podeEditar && !estado.ehPai) return

    TituloSecao(stringResource(R.string.variacao_titulo))
    estado.variacoes.forEach { variacao ->
        CartaoApp(Modifier.fillMaxWidth(), onClick = { onAbrir(variacao.id) }) {
            Column(Modifier.padding(Espaco.Medio)) {
                Text(variacao.nome)
                Text(variacao.atributos.entries.joinToString { "${it.key}: ${it.value}" })
                Text("${variacao.quantidadeTotal} ${stringResource(variacao.unidade.rotulo)}")
            }
        }
    }
    if (!estado.podeEditar) return
    // O pai não tem estoque, então o saldo precisa estar zerado antes da primeira variação.
    if (produto.quantidadeTotal > 0) {
        Text(stringResource(R.string.variacao_zere_estoque))
    } else {
        OutlinedButton(onClick = onAdicionar, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.variacao_adicionar))
        }
    }
}
