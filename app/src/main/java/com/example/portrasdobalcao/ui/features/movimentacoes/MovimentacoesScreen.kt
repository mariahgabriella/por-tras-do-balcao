package com.example.portrasdobalcao.ui.features.movimentacoes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.portrasdobalcao.ui.components.FiltroPeriodo
import com.example.portrasdobalcao.ui.components.MenuOpcoes
import com.example.portrasdobalcao.ui.mensagemRes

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
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item { Filtros(estado, onFiltrosChange) }
            items(estado.itens, key = { it.id }) { LinhaMovimento(it, estado.locais, estado.notas[it.pedidoId]) }
            item {
                when {
                    estado.carregando -> CircularProgressIndicator()
                    estado.erro != null -> Column {
                        Text(stringResource(estado.erro.mensagemRes()))
                        OutlinedButton(onClick = onCarregarMais) {
                            Text(stringResource(R.string.comum_tentar_de_novo))
                        }
                    }
                    estado.temMais -> OutlinedButton(onClick = onCarregarMais, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.historico_carregar_mais))
                    }
                    estado.itens.isEmpty() -> Text(stringResource(R.string.historico_vazio))
                }
            }
        }
    }
}

@Composable
private fun Filtros(
    estado: MovimentacoesUiState,
    onChange: (String?, TipoMovimento?, EscolhaPeriodo) -> Unit,
) {
    val todosProdutos: String? = null
    val todosTipos: TipoMovimento? = null
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        MenuOpcoes(
            rotulo = stringResource(R.string.historico_produto),
            opcoes = listOf(todosProdutos to stringResource(R.string.historico_todos)) +
                estado.produtos.map { it.id as String? to it.nome },
            selecionado = estado.produtoId,
            onSelecionar = { onChange(it, estado.tipo, estado.periodo) },
        )
        MenuOpcoes(
            rotulo = stringResource(R.string.historico_tipo),
            opcoes = listOf(todosTipos to stringResource(R.string.historico_todos)) +
                TipoMovimento.entries.map { it as TipoMovimento? to stringResource(it.rotulo) },
            selecionado = estado.tipo,
            onSelecionar = { onChange(estado.produtoId, it, estado.periodo) },
        )
        FiltroPeriodo(estado.periodo, onChange = { onChange(estado.produtoId, estado.tipo, it) })
    }
}
