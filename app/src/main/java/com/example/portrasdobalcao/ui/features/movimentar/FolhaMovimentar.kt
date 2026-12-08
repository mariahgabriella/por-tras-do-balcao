package com.example.portrasdobalcao.ui.features.movimentar

import androidx.compose.ui.semantics.semantics
import com.example.portrasdobalcao.ui.theme.Espaco
import androidx.compose.ui.semantics.heading
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.model.TipoMovimento
import com.example.portrasdobalcao.domain.podeAjustarEstoque
import com.example.portrasdobalcao.domain.podeGerirCatalogo
import com.example.portrasdobalcao.ui.components.DivisorFino
import com.example.portrasdobalcao.domain.podeVerCusto
import com.example.portrasdobalcao.ui.components.BotaoPrimario
import com.example.portrasdobalcao.ui.components.BotaoSecundario
import com.example.portrasdobalcao.ui.components.BotaoTexto
import com.example.portrasdobalcao.ui.components.CampoComRotulo
import com.example.portrasdobalcao.ui.components.CampoDinheiro
import com.example.portrasdobalcao.ui.components.CampoData
import com.example.portrasdobalcao.ui.components.MenuOpcoes
import com.example.portrasdobalcao.ui.components.SeletorSegmentado
import com.example.portrasdobalcao.ui.components.rotulo

/*
 * O que faz: desenha a folha de baixo para movimentar um produto.
 * Por que existe: entrada, saída, transferência e ajuste ficam no mesmo lugar.
 * O que quebra se sumir: a movimentação fica sem interface.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolhaMovimentar(
    estado: MovimentarUiState,
    onCamposChange: (CamposMovimento) -> Unit,
    onConfirmar: () -> Unit,
    onSalvarMinima: () -> Unit,
    onFechar: () -> Unit,
) {
    val produto = estado.produto ?: return
    // Entrada e saída vêm primeiro; transferir, ajustar, lote, validade e aviso ficam recolhidos.
    // Abre sozinho quando o tipo escolhido já é transferir ou ajustar.
    var maisOpcoes by rememberSaveable { mutableStateOf(false) }
    val tipoRaro = estado.campos.tipo == TipoMovimento.TRANSFERENCIA || estado.campos.tipo == TipoMovimento.AJUSTE
    val mostrarMais = maisOpcoes || tipoRaro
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
                stringResource(R.string.movimento_ajuste),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                produto.nome,
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                stringResource(
                    R.string.movimento_saldo,
                    produto.quantidadeTotal,
                    stringResource(produto.unidade.rotulo),
                )
            )
            Campos(estado, produto, mostrarMais, onCamposChange)
            estado.erro?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
            BotaoPrimario(
                texto = stringResource(R.string.comum_confirmar),
                onClick = onConfirmar,
                enabled = estado.campos.quantidade.isNotEmpty(),
                motivoDesativado = stringResource(R.string.movimento_digite_quantidade),
                modifier = Modifier.fillMaxWidth(),
            )
            // Com transferir ou ajustar escolhido, as opções não fecham.
            BotaoTexto(
                texto = stringResource(if (mostrarMais) R.string.movimento_menos_opcoes else R.string.movimento_mais_opcoes),
                onClick = { maisOpcoes = !maisOpcoes },
                enabled = !tipoRaro,
            )
            if (mostrarMais && estado.papel.podeGerirCatalogo()) {
                AlertaMinimo(estado.campos, produto, onCamposChange, onSalvarMinima)
            }
        }
    }
}

// Quantidade mínima que dispara o aviso de estoque baixo.
@Composable
private fun AlertaMinimo(
    campos: CamposMovimento,
    produto: Produto,
    onChange: (CamposMovimento) -> Unit,
    onSalvar: () -> Unit,
) {
    val texto = campos.minima ?: produto.quantidadeMinima.toString()
    DivisorFino()
    CampoComRotulo(
        rotulo = stringResource(R.string.movimento_minima),
        valor = texto,
        onValorChange = { onChange(campos.copy(minima = it)) },
        teclado = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
    BotaoSecundario(
        texto = stringResource(R.string.movimento_salvar_minima),
        onClick = onSalvar,
        enabled = !campos.minima.isNullOrEmpty(),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun Campos(
    estado: MovimentarUiState,
    produto: Produto,
    mostrarMais: Boolean,
    onChange: (CamposMovimento) -> Unit,
) {
    val campos = estado.campos
    val variosLocais = estado.locais.size > 1

    // Transferência pede dois locais; ajuste é só para quem pode corrigir o estoque.
    val tipos = buildList {
        add(TipoMovimento.ENTRADA to stringResource(R.string.movimento_entrada))
        add(TipoMovimento.SAIDA to stringResource(R.string.movimento_saida))
        if (mostrarMais && variosLocais) {
            add(TipoMovimento.TRANSFERENCIA to stringResource(R.string.movimento_transferencia))
        }
        if (mostrarMais && estado.papel.podeAjustarEstoque()) {
            add(TipoMovimento.AJUSTE to stringResource(R.string.movimento_ajuste))
        }
    }
    SeletorSegmentado(tipos, campos.tipo, { onChange(campos.copy(tipo = it)) })

    if (campos.tipo == TipoMovimento.AJUSTE) {
        SeletorSegmentado(
            listOf(
                true to stringResource(R.string.movimento_somar),
                false to stringResource(R.string.movimento_subtrair),
            ),
            campos.ajusteSoma,
            { onChange(campos.copy(ajusteSoma = it)) },
        )
    }
    CampoComRotulo(
        rotulo = stringResource(R.string.movimento_quantidade),
        valor = campos.quantidade,
        onValorChange = { onChange(campos.copy(quantidade = it)) },
        teclado = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
    if (variosLocais) {
        // Mostra o saldo de cada local junto do nome.
        val opcoes = estado.locais.map { it.id to "${it.nome} (${produto.estoquePorLocal[it.id] ?: 0})" }
        val transferencia = campos.tipo == TipoMovimento.TRANSFERENCIA
        MenuOpcoes(
            rotulo = stringResource(if (transferencia) R.string.movimento_origem else R.string.estoque_local),
            opcoes = opcoes,
            selecionado = campos.origemId,
            onSelecionar = { onChange(campos.copy(origemId = it)) },
        )
        if (transferencia) {
            MenuOpcoes(
                rotulo = stringResource(R.string.movimento_destino),
                opcoes = opcoes.filter { it.first != campos.origemId },
                selecionado = campos.destinoId,
                onSelecionar = { onChange(campos.copy(destinoId = it)) },
            )
        }
    }
    if (campos.tipo != TipoMovimento.ENTRADA || !mostrarMais) return

    CampoComRotulo(
        rotulo = stringResource(R.string.movimento_lote),
        valor = campos.lote,
        onValorChange = { onChange(campos.copy(lote = it)) },
    )
    CampoData(stringResource(R.string.movimento_validade), campos.validade) {
        onChange(campos.copy(validade = it))
    }
    if (estado.papel.podeVerCusto()) {
        CampoDinheiro(
            valor = campos.custo,
            onValorChange = { onChange(campos.copy(custo = it)) },
            rotulo = stringResource(R.string.movimento_custo),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
