package com.example.portrasdobalcao.ui.features.movimentacoes

import androidx.compose.foundation.layout.Arrangement
import com.example.portrasdobalcao.ui.theme.Espaco
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.EscolhaPeriodo
import com.example.portrasdobalcao.domain.model.TipoMovimento
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.BotaoSecundario
import com.example.portrasdobalcao.ui.components.CabecalhoDoDia
import com.example.portrasdobalcao.ui.components.ChipApp
import com.example.portrasdobalcao.ui.components.FiltroPeriodo
import com.example.portrasdobalcao.ui.components.MenuOpcoes
import com.example.portrasdobalcao.ui.mensagemRes
import com.example.portrasdobalcao.util.inicioDoDia

/*
 * O que faz: mostra o histórico de movimentos com filtros e "Carregar mais".
 * Por que existe: é a tela Estoque → Histórico.
 * O que quebra se sumir: não há como consultar o que mudou no estoque.
 */
@Composable
fun MovimentacoesScreen(
    estado: MovimentacoesUiState,
    onVoltar: () -> Unit,
    onFiltrosChange: (String?, TipoMovimento?, EscolhaPeriodo) -> Unit,
    onCarregarMais: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraTopo(titulo = stringResource(R.string.historico_titulo), onVoltar = onVoltar) },
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(Espaco.Medio),
            verticalArrangement = Arrangement.spacedBy(Espaco.Pequeno),
        ) {
            item { Filtros(estado, onFiltrosChange) }
            // Um título por dia, e a linha mostra só a hora.
            estado.itens.groupBy { inicioDoDia(it.criadoEm) }.forEach { (dia, doDia) ->
                item(key = "dia-$dia") { CabecalhoDoDia(dia) }
                items(doDia, key = { it.id }) { LinhaMovimento(it, estado.locais, estado.notas[it.pedidoId]) }
            }
            item {
                when {
                    estado.carregando -> CircularProgressIndicator()
                    estado.erro != null -> Column(verticalArrangement = Arrangement.spacedBy(Espaco.Pequeno)) {
                        Text(stringResource(estado.erro.mensagemRes()))
                        BotaoSecundario(stringResource(R.string.comum_tentar_de_novo), onCarregarMais)
                    }
                    estado.temMais -> BotaoSecundario(
                        stringResource(R.string.historico_carregar_mais),
                        onCarregarMais,
                        Modifier.fillMaxWidth(),
                    )
                    estado.itens.isEmpty() -> Text(stringResource(R.string.historico_vazio))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Filtros(
    estado: MovimentacoesUiState,
    onChange: (String?, TipoMovimento?, EscolhaPeriodo) -> Unit,
) {
    val todosProdutos: String? = null
    val todosTipos: TipoMovimento? = null
    Column(verticalArrangement = Arrangement.spacedBy(Espaco.Pequeno)) {
        MenuOpcoes(
            rotulo = stringResource(R.string.historico_produto),
            opcoes = listOf(todosProdutos to stringResource(R.string.historico_todos)) +
                estado.produtos.map { it.id as String? to it.nome },
            selecionado = estado.produtoId,
            onSelecionar = { onChange(it, estado.tipo, estado.periodo) },
        )
        // O tipo é uma fileira de chips: um toque troca, sem abrir menu.
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Espaco.Pequeno)) {
            (listOf(todosTipos) + TipoMovimento.entries).forEach { tipo ->
                ChipApp(
                    rotulo = stringResource(tipo?.rotulo ?: R.string.historico_todos),
                    selecionado = estado.tipo == tipo,
                    onClick = { onChange(estado.produtoId, tipo, estado.periodo) },
                )
            }
        }
        FiltroPeriodo(estado.periodo, onChange = { onChange(estado.produtoId, estado.tipo, it) })
    }
}
