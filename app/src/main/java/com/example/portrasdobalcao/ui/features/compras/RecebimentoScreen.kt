package com.example.portrasdobalcao.ui.features.compras

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.ui.components.larguraDeFormulario
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.CampoComRotulo
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.ui.components.EstadoCarregando
import com.example.portrasdobalcao.ui.components.EstadoErro
import com.example.portrasdobalcao.ui.components.MenuOpcoes

/*
 * O que faz: mostra os itens do pedido para conferir o que chegou.
 * Por que existe: é a tela "Receber".
 * O que quebra se sumir: a rota de recebimento fica sem tela.
 */
@Composable
fun RecebimentoScreen(
    estado: RecebimentoUiState,
    onVoltar: () -> Unit,
    onNotaChange: (String) -> Unit,
    onLocalChange: (String) -> Unit,
    onLinhaChange: (LinhaRecebimento) -> Unit,
    onConfirmar: () -> Unit,
    onTentarDeNovo: () -> Unit,
) {
    LaunchedEffect(estado.concluido) { if (estado.concluido) onVoltar() }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraTopo(titulo = stringResource(R.string.recebimento_titulo), onVoltar = onVoltar) },
    ) { padding ->
        if (estado.carregando || estado.erroCarregar) {
            val modificador = Modifier.padding(padding)
            if (estado.erroCarregar) {
                EstadoErro(stringResource(R.string.comum_erro_carregar), onTentarDeNovo, modificador)
            } else {
                EstadoCarregando(modificador)
            }
            return@Scaffold
        }
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .larguraDeFormulario()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CampoComRotulo(
                rotulo = stringResource(R.string.recebimento_nota),
                valor = estado.numeroNota,
                onValorChange = onNotaChange,
            )
            MenuOpcoes(
                rotulo = stringResource(R.string.movimento_destino),
                opcoes = estado.locais.map { it.id to it.nome },
                selecionado = estado.localId,
                onSelecionar = onLocalChange,
            )
            estado.linhas.forEach { Linha(it, onLinhaChange) }
            estado.erro?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
            Button(
                onClick = onConfirmar,
                enabled = estado.pedido != null && !estado.concluido,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.recebimento_confirmar))
            }
        }
    }
}

@Composable
private fun Linha(linha: LinhaRecebimento, onChange: (LinhaRecebimento) -> Unit) {
    CartaoApp(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(linha.nome, style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoComRotulo(
                    rotulo = stringResource(R.string.recebimento_quantidade),
                    valor = linha.quantidade,
                    onValorChange = { onChange(linha.copy(quantidade = it)) },
                    modifier = Modifier.weight(1f),
                    teclado = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                CampoComRotulo(
                    rotulo = stringResource(R.string.pedido_custo),
                    valor = linha.custo,
                    onValorChange = { onChange(linha.copy(custo = it)) },
                    modifier = Modifier.weight(1f),
                    teclado = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.recebimento_atualizar_custo), Modifier.weight(1f))
                Switch(
                    checked = linha.atualizarCusto,
                    onCheckedChange = { onChange(linha.copy(escolhaAtualizar = it)) },
                )
            }
        }
    }
}
