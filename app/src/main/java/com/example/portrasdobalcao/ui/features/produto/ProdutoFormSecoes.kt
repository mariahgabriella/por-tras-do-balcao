package com.example.portrasdobalcao.ui.features.produto

import androidx.compose.foundation.layout.Arrangement
import com.example.portrasdobalcao.ui.theme.Espaco
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.model.Unidade
import com.example.portrasdobalcao.domain.podeVerCusto
import com.example.portrasdobalcao.domain.usecase.CampoProduto
import com.example.portrasdobalcao.ui.components.BotaoEscanear
import com.example.portrasdobalcao.ui.components.BotaoSecundario
import com.example.portrasdobalcao.ui.components.BotaoTexto
import com.example.portrasdobalcao.ui.components.CampoDinheiro
import com.example.portrasdobalcao.ui.components.MenuOpcoes
import com.example.portrasdobalcao.ui.components.TextoMargem
import com.example.portrasdobalcao.ui.components.TituloSecao
import com.example.portrasdobalcao.ui.components.rotulo
import com.example.portrasdobalcao.util.parseCentavos
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.text.input.KeyboardType

// Texto do erro de um campo, se houver.
@Composable
private fun ProdutoFormUiState.erroDe(campo: CampoProduto): String? =
    erros[campo]?.let { stringResource(it) }

// ── Básico: nome, categoria e unidade ──
@Composable
fun SecaoBasico(
    estado: ProdutoFormUiState,
    onChange: (CamposProduto) -> Unit,
    onNovaCategoriaChange: (String?) -> Unit,
) {
    val campos = estado.campos
    val editavel = estado.podeEditar
    TituloSecao(stringResource(R.string.produto_secao_basico))
    Column(verticalArrangement = Arrangement.spacedBy(Espaco.Medio)) {
        CampoTexto(R.string.produto_nome, campos.nome, editavel, erro = estado.erroDe(CampoProduto.NOME)) {
            onChange(campos.copy(nome = it))
        }
        MenuOpcoes(
            rotulo = stringResource(R.string.produto_categoria),
            opcoes = estado.categorias.map { it.id to it.nome },
            selecionado = campos.categoriaId,
            onSelecionar = { onChange(campos.copy(categoriaId = it)) },
            enabled = editavel,
            isError = CampoProduto.CATEGORIA in estado.erros,
            mensagemErro = estado.erroDe(CampoProduto.CATEGORIA),
            itensExtras = { fechar ->
                BotaoTexto(
                    stringResource(R.string.produto_nova_categoria),
                    { fechar(); onNovaCategoriaChange("") },
                )
            },
        )
        MenuOpcoes(
            rotulo = stringResource(R.string.produto_unidade),
            opcoes = Unidade.entries.map { it to stringResource(it.rotulo) },
            selecionado = campos.unidade,
            onSelecionar = { onChange(campos.copy(unidade = it)) },
            enabled = editavel,
        )
    }
}

// ── Preços: custo (só para quem pode ver), venda e a margem do que está digitado ──
@Composable
fun SecaoPrecos(estado: ProdutoFormUiState, onChange: (CamposProduto) -> Unit) {
    val campos = estado.campos
    val verCusto = estado.papel.podeVerCusto()
    TituloSecao(stringResource(R.string.produto_secao_precos))
    Column(verticalArrangement = Arrangement.spacedBy(Espaco.Medio)) {
        if (verCusto) {
            CampoDinheiro(
                valor = campos.custo,
                onValorChange = { onChange(campos.copy(custo = it)) },
                rotulo = stringResource(R.string.produto_custo),
                modifier = Modifier.fillMaxWidth(),
                erro = estado.erroDe(CampoProduto.CUSTO),
            )
        }
        CampoDinheiro(
            valor = campos.venda,
            onValorChange = { onChange(campos.copy(venda = it)) },
            rotulo = stringResource(R.string.produto_venda),
            modifier = Modifier.fillMaxWidth(),
            erro = estado.erroDe(CampoProduto.VENDA),
        )
        // O pai não tem preço próprio: a margem aparece nas variações.
        if (verCusto && !estado.ehPai) {
            TextoMargem(
                Produto(
                    id = "",
                    nome = "",
                    precoCustoCentavos = parseCentavos(campos.custo) ?: 0,
                    precoVendaCentavos = parseCentavos(campos.venda),
                )
            )
        }
    }
}

// ── Estoque: quantidade inicial ao criar; depois, o saldo com atalho para registrar entrada ou saída ──
@Composable
fun SecaoEstoque(
    estado: ProdutoFormUiState,
    onChange: (CamposProduto) -> Unit,
    onMovimentar: () -> Unit,
) {
    // O produto pai não tem quantidade própria.
    if (estado.ehPai) return
    val campos = estado.campos
    val produto = estado.original
    TituloSecao(stringResource(R.string.produto_secao_estoque))
    Column(verticalArrangement = Arrangement.spacedBy(Espaco.Medio)) {
        if (produto == null) {
            CampoTexto(
                R.string.produto_quantidade_inicial, campos.quantidadeInicial, true,
                KeyboardType.Number, estado.erroDe(CampoProduto.QUANTIDADE),
            ) { onChange(campos.copy(quantidadeInicial = it.filter(Char::isDigit))) }
        } else {
            Text(
                stringResource(
                    R.string.produto_quantidade_atual,
                    produto.quantidadeTotal,
                    stringResource(produto.unidade.rotulo),
                ),
                style = MaterialTheme.typography.titleMedium,
            )
            BotaoSecundario(stringResource(R.string.produto_movimentar), onMovimentar)
        }
        CampoTexto(
            R.string.produto_minima, campos.minima, estado.podeEditar,
            KeyboardType.Number, estado.erroDe(CampoProduto.MINIMA),
        ) { onChange(campos.copy(minima = it.filter(Char::isDigit))) }
    }
}

// ── Códigos: o código interno e o de barras, que pode ser lido pela câmera ──
@Composable
fun CamposDeCodigo(estado: ProdutoFormUiState, onChange: (CamposProduto) -> Unit) {
    val campos = estado.campos
    val editavel = estado.podeEditar
    Column(verticalArrangement = Arrangement.spacedBy(Espaco.Medio)) {
        CampoTexto(R.string.produto_sku, campos.sku, editavel, erro = estado.erroDe(CampoProduto.SKU)) {
            onChange(campos.copy(sku = it))
        }
        CampoTexto(
            R.string.produto_codigo,
            campos.codigoBarras,
            editavel,
            erro = estado.erroDe(CampoProduto.CODIGO),
            iconeFinal = if (editavel) {
                { BotaoEscanear { onChange(campos.copy(codigoBarras = it)) } }
            } else {
                null
            },
        ) { onChange(campos.copy(codigoBarras = it)) }
    }
}
