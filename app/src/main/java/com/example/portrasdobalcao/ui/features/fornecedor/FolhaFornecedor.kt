package com.example.portrasdobalcao.ui.features.fornecedor

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.ui.semantics.semantics
import com.example.portrasdobalcao.ui.theme.Espaco
import androidx.compose.ui.semantics.heading
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.Fornecedor
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.ui.components.TituloSecao
import androidx.compose.material3.TextButton
import com.example.portrasdobalcao.domain.usecase.CampoFornecedor
import com.example.portrasdobalcao.ui.components.BotaoPrimario
import com.example.portrasdobalcao.ui.components.BotaoTexto
import com.example.portrasdobalcao.ui.components.CampoComRotulo
import com.example.portrasdobalcao.ui.components.DialogoConfirmacao

/*
 * O que faz: folha com os dados de um fornecedor.
 * Por que existe: criar e editar usam o mesmo formulário.
 * O que quebra se sumir: a lista fica sem como cadastrar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolhaFornecedor(
    edicao: EdicaoFornecedor,
    onChange: (Fornecedor) -> Unit,
    onSalvar: () -> Unit,
    onArquivar: () -> Unit,
    onFechar: () -> Unit,
    // Conteúdo extra depois do formulário.
    extra: @Composable ColumnScope.() -> Unit = {},
) {
    val dados = edicao.dados
    var confirmandoOcultar by rememberSaveable { mutableStateOf(false) }
    ModalBottomSheet(
        onDismissRequest = onFechar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(start = Espaco.Grande, end = Espaco.Grande, bottom = Espaco.Grande),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                stringResource(if (dados.id.isEmpty()) R.string.fornecedor_novo else R.string.fornecedor_editar),
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
            )
            Campo(R.string.fornecedor_nome, dados.nome, edicao.erros[CampoFornecedor.NOME]) {
                onChange(dados.copy(nome = it))
            }
            Campo(
                R.string.fornecedor_telefone,
                dados.telefone,
                edicao.erros[CampoFornecedor.TELEFONE],
                KeyboardType.Phone,
            ) { onChange(dados.copy(telefone = it)) }
            Campo(
                R.string.fornecedor_email,
                dados.email,
                edicao.erros[CampoFornecedor.EMAIL],
                KeyboardType.Email,
            ) { onChange(dados.copy(email = it)) }
            Campo(R.string.fornecedor_documento, dados.documento, null) { onChange(dados.copy(documento = it)) }
            BotaoPrimario(stringResource(R.string.comum_salvar), onSalvar, Modifier.fillMaxWidth())
            // Ocultar tira o fornecedor da lista, então pede confirmação.
            if (dados.id.isNotEmpty()) {
                BotaoTexto(
                    stringResource(R.string.fornecedor_arquivar),
                    { confirmandoOcultar = true },
                    Modifier.fillMaxWidth(),
                    perigo = true,
                )
            }
            extra()
        }
    }
    if (confirmandoOcultar) {
        DialogoConfirmacao(
            titulo = stringResource(R.string.fornecedor_ocultar_titulo),
            texto = stringResource(R.string.fornecedor_ocultar_texto, dados.nome),
            rotuloConfirmar = stringResource(R.string.fornecedor_arquivar),
            onConfirmar = { confirmandoOcultar = false; onArquivar() },
            onCancelar = { confirmandoOcultar = false },
            perigo = true,
        )
    }
}

@Composable
private fun Campo(
    rotulo: Int,
    valor: String,
    erro: Int?,
    teclado: KeyboardType = KeyboardType.Text,
    onChange: (String) -> Unit,
) {
    CampoComRotulo(
        rotulo = stringResource(rotulo),
        valor = valor,
        onValorChange = onChange,
        isError = erro != null,
        mensagemErro = erro?.let { stringResource(it) },
        teclado = KeyboardOptions(keyboardType = teclado),
    )
}

// Lista os produtos que apontam para este fornecedor.
@Composable
fun ProdutosDoFornecedor(produtos: List<Produto>, onAbrir: (String) -> Unit) {
    if (produtos.isEmpty()) return
    TituloSecao(stringResource(R.string.fornecedor_produtos))
    produtos.forEach { produto ->
        TextButton(onClick = { onAbrir(produto.id) }) { Text(produto.nome) }
    }
}
