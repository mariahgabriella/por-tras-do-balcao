package com.example.portrasdobalcao.ui.features.produto

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.ui.components.TextoMargem
import com.example.portrasdobalcao.util.parseCentavos
import com.example.portrasdobalcao.domain.podeVerCusto
import com.example.portrasdobalcao.domain.model.Unidade
import com.example.portrasdobalcao.domain.usecase.CampoProduto
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.BotaoEscanear
import com.example.portrasdobalcao.ui.components.CampoComRotulo
import com.example.portrasdobalcao.ui.components.MenuOpcoes
import com.example.portrasdobalcao.ui.components.rotulo

/*
 * O que faz: formulário de produto; para funcionário, é o detalhe só de leitura.
 * Por que existe: é onde o catálogo é cadastrado e consultado.
 * O que quebra se sumir: as rotas de produto ficam sem tela.
 */
@Composable
fun ProdutoFormScreen(
    estado: ProdutoFormUiState,
    onCamposChange: (CamposProduto) -> Unit,
    onNovaCategoriaChange: (String?) -> Unit,
    onConfirmarNovaCategoria: () -> Unit,
    onSalvar: () -> Unit,
    onVoltar: () -> Unit,
    onMovimentar: () -> Unit,
    onAbrirVariacao: (String) -> Unit,
    onAdicionarVariacao: () -> Unit,
    onConfirmarArquivarChange: (Boolean) -> Unit,
    onArquivar: () -> Unit,
    onConcluido: () -> Unit,
    onTentarDeNovo: () -> Unit,
) {
    val concluir by rememberUpdatedState(onConcluido)
    LaunchedEffect(estado.concluido) {
        if (estado.concluido) concluir()
    }

    val titulo = when {
        !estado.editando -> R.string.produto_titulo_novo
        estado.podeEditar -> R.string.produto_titulo_editar
        else -> R.string.produto_titulo_detalhe
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraTopo(titulo = stringResource(titulo), onVoltar = onVoltar) },
    ) { padding ->
        when {
            estado.carregando -> Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            estado.erroCarregar -> Column(
                Modifier.padding(padding).fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(stringResource(R.string.comum_erro_carregar))
                Button(onClick = onTentarDeNovo) { Text(stringResource(R.string.comum_tentar_de_novo)) }
            }

            else -> Column(
                Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Cadastro(estado, onCamposChange, onNovaCategoriaChange)
                // Acompanha o que está digitado nos preços.
                if (estado.papel.podeVerCusto() && !estado.ehPai) {
                    TextoMargem(
                        Produto(
                            id = "",
                            nome = "",
                            precoCustoCentavos = parseCentavos(estado.campos.custo) ?: 0,
                            precoVendaCentavos = parseCentavos(estado.campos.venda),
                        )
                    )
                }
                if (estado.paiId != null || estado.original?.produtoPaiId != null) {
                    CamposDeAtributos(estado.campos, estado.podeEditar, onCamposChange)
                }
                // O produto pai não tem quantidade própria.
                if (!estado.ehPai) Quantidade(estado, onCamposChange, onMovimentar)
                SecaoVariacoes(estado, onAbrirVariacao, onAdicionarVariacao)
                if (estado.podeEditar) {
                    Button(
                        onClick = onSalvar,
                        enabled = !estado.salvando,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text(stringResource(R.string.comum_salvar), fontWeight = FontWeight.Bold)
                    }
                    // Um pai com variações ativas não pode ser arquivado.
                    if (estado.original?.ativo == true && !estado.ehPai) {
                        OutlinedButton(
                            onClick = { onConfirmarArquivarChange(true) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Text(stringResource(R.string.produto_arquivar))
                        }
                    }
                }
            }
        }
    }

    estado.novaCategoria?.let { texto ->
        AlertDialog(
            onDismissRequest = { onNovaCategoriaChange(null) },
            title = { Text(stringResource(R.string.produto_nova_categoria)) },
            text = {
                CampoComRotulo(stringResource(R.string.produto_nome), texto, { onNovaCategoriaChange(it) })
            },
            confirmButton = {
                TextButton(onClick = onConfirmarNovaCategoria) { Text(stringResource(R.string.comum_salvar)) }
            },
            dismissButton = {
                TextButton(onClick = { onNovaCategoriaChange(null) }) { Text(stringResource(R.string.comum_cancelar)) }
            },
        )
    }

    if (estado.confirmandoArquivar) {
        AlertDialog(
            onDismissRequest = { onConfirmarArquivarChange(false) },
            title = { Text(stringResource(R.string.produto_arquivar_titulo)) },
            text = { Text(stringResource(R.string.produto_arquivar_texto)) },
            confirmButton = {
                TextButton(onClick = onArquivar) { Text(stringResource(R.string.produto_arquivar)) }
            },
            dismissButton = {
                TextButton(onClick = { onConfirmarArquivarChange(false) }) {
                    Text(stringResource(R.string.comum_cancelar))
                }
            },
        )
    }
}

// Dados do cadastro. O custo só aparece para quem pode vê-lo.
@Composable
private fun Cadastro(
    estado: ProdutoFormUiState,
    onChange: (CamposProduto) -> Unit,
    onNovaCategoriaChange: (String?) -> Unit,
) {
    val campos = estado.campos
    val editavel = estado.podeEditar
    val erro: @Composable (CampoProduto) -> String? = { campo -> estado.erros[campo]?.let { stringResource(it) } }
    CampoTexto(R.string.produto_nome, campos.nome, editavel, erro = erro(CampoProduto.NOME)) {
        onChange(campos.copy(nome = it))
    }
    CampoTexto(R.string.produto_sku, campos.sku, editavel, erro = erro(CampoProduto.SKU)) {
        onChange(campos.copy(sku = it))
    }
    CampoTexto(
        R.string.produto_codigo,
        campos.codigoBarras,
        editavel,
        erro = erro(CampoProduto.CODIGO),
        iconeFinal = if (editavel) {
            { BotaoEscanear { onChange(campos.copy(codigoBarras = it)) } }
        } else {
            null
        },
    ) {
        onChange(campos.copy(codigoBarras = it))
    }
    MenuOpcoes(
        rotulo = stringResource(R.string.produto_categoria),
        opcoes = estado.categorias.map { it.id to it.nome },
        selecionado = campos.categoriaId,
        onSelecionar = { onChange(campos.copy(categoriaId = it)) },
        enabled = editavel,
        isError = CampoProduto.CATEGORIA in estado.erros,
        mensagemErro = erro(CampoProduto.CATEGORIA),
        itensExtras = { fechar ->
            TextButton(onClick = { fechar(); onNovaCategoriaChange("") }) {
                Text(stringResource(R.string.produto_nova_categoria))
            }
        },
    )
    MenuOpcoes(
        rotulo = stringResource(R.string.produto_unidade),
        opcoes = Unidade.entries.map { it to stringResource(it.rotulo) },
        selecionado = campos.unidade,
        onSelecionar = { onChange(campos.copy(unidade = it)) },
        enabled = editavel,
    )
    if (estado.papel.podeVerCusto()) {
        CampoTexto(R.string.produto_custo, campos.custo, editavel, KeyboardType.Decimal, erro(CampoProduto.CUSTO)) {
            onChange(campos.copy(custo = it))
        }
    }
    CampoTexto(R.string.produto_venda, campos.venda, editavel, KeyboardType.Decimal, erro(CampoProduto.VENDA)) {
        onChange(campos.copy(venda = it))
    }
    CampoTexto(R.string.produto_minima, campos.minima, editavel, KeyboardType.Number, erro(CampoProduto.MINIMA)) {
        onChange(campos.copy(minima = it.filter(Char::isDigit)))
    }
}

// Quantidade inicial ao criar; depois, só leitura com atalho para movimentar.
@Composable
private fun Quantidade(
    estado: ProdutoFormUiState,
    onChange: (CamposProduto) -> Unit,
    onMovimentar: () -> Unit,
) {
    val produto = estado.original
    if (produto == null) {
        val campos = estado.campos
        val erro = estado.erros[CampoProduto.QUANTIDADE]?.let { stringResource(it) }
        CampoTexto(R.string.produto_quantidade_inicial, campos.quantidadeInicial, true, KeyboardType.Number, erro) {
            onChange(campos.copy(quantidadeInicial = it.filter(Char::isDigit)))
        }
        return
    }
    Text(
        stringResource(
            R.string.produto_quantidade_atual,
            produto.quantidadeTotal,
            stringResource(produto.unidade.rotulo),
        ),
        style = MaterialTheme.typography.titleMedium,
    )
    TextButton(onClick = onMovimentar) { Text(stringResource(R.string.produto_movimentar)) }
}
