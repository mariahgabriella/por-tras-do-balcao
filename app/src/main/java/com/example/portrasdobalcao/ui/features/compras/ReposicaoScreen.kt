package com.example.portrasdobalcao.ui.features.compras

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.usecase.GrupoReposicao
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.CampoComRotulo
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.ui.components.EstadoTela

/*
 * O que faz: lista o que repor, por fornecedor, com quantidade editável.
 * Por que existe: é a tela de reposição sugerida.
 * O que quebra se sumir: a rota de reposição fica sem tela.
 */
@Composable
fun ReposicaoScreen(
    estado: ReposicaoUiState,
    onVoltar: () -> Unit,
    onQuantidadeChange: (String, String) -> Unit,
    onGerar: (GrupoReposicao) -> Unit,
    onTentarDeNovo: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraTopo(titulo = stringResource(R.string.reposicao_titulo), onVoltar = onVoltar) },
    ) { padding ->
        EstadoTela(
            estado = estado.tela,
            textoVazio = stringResource(R.string.reposicao_vazio),
            modifier = Modifier.padding(padding),
            onTentarDeNovo = onTentarDeNovo,
        ) { grupos ->
            LazyColumn(
                Modifier.padding(padding).fillMaxSize().imePadding(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(grupos, key = { it.fornecedor?.id.orEmpty() }) { grupo ->
                    Grupo(grupo, estado.digitado, onQuantidadeChange, onGerar)
                }
            }
        }
    }
}

@Composable
private fun Grupo(
    grupo: GrupoReposicao,
    digitado: Map<String, String>,
    onQuantidadeChange: (String, String) -> Unit,
    onGerar: (GrupoReposicao) -> Unit,
) {
    CartaoApp(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                grupo.fornecedor?.nome ?: stringResource(R.string.reposicao_sem_fornecedor),
                style = MaterialTheme.typography.titleMedium,
            )
            grupo.sugestoes.forEach { sugestao ->
                val produto = sugestao.produto
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(produto.nome)
                        Text(
                            stringResource(
                                R.string.reposicao_saldo,
                                produto.quantidadeTotal,
                                produto.quantidadeMinima,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    CampoComRotulo(
                        rotulo = stringResource(R.string.reposicao_pedir),
                        valor = digitado[produto.id] ?: sugestao.quantidade.toString(),
                        onValorChange = { onQuantidadeChange(produto.id, it) },
                        modifier = Modifier.width(112.dp),
                        teclado = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                }
            }
            // Pedido precisa de fornecedor.
            if (grupo.fornecedor != null) {
                Button(onClick = { onGerar(grupo) }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.reposicao_gerar))
                }
            }
        }
    }
}
