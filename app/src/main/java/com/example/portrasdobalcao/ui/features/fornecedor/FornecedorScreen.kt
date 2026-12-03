package com.example.portrasdobalcao.ui.features.fornecedor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.Fornecedor
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.ui.components.EstadoTela

/*
 * O que faz: lista os fornecedores ativos.
 * Por que existe: é a tela Perfil → Fornecedores.
 * O que quebra se sumir: a rota de fornecedores fica sem tela.
 */
@Composable
fun FornecedorScreen(
    estado: FornecedoresUiState,
    onVoltar: () -> Unit,
    onAbrir: (Fornecedor?) -> Unit,
    onTentarDeNovo: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraTopo(titulo = stringResource(R.string.fornecedores_titulo), onVoltar = onVoltar) },
        floatingActionButton = {
            FloatingActionButton(onClick = { onAbrir(null) }) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.fornecedor_novo))
            }
        },
    ) { padding ->
        EstadoTela(
            estado = estado.tela,
            textoVazio = stringResource(R.string.fornecedores_vazio),
            modifier = Modifier.padding(padding),
            onTentarDeNovo = onTentarDeNovo,
        ) { lista ->
            LazyColumn(
                Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(lista, key = { it.id }) { fornecedor ->
                    CartaoApp(Modifier.fillMaxWidth(), onClick = { onAbrir(fornecedor) }) {
                        Column(Modifier.padding(16.dp)) {
                            Text(fornecedor.nome, style = MaterialTheme.typography.titleMedium)
                            Text(fornecedor.telefone)
                        }
                    }
                }
            }
        }
    }
}
