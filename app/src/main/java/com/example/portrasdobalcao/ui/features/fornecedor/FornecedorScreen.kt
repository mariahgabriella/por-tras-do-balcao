package com.example.portrasdobalcao.ui.features.fornecedor

import androidx.compose.foundation.layout.Arrangement
import com.example.portrasdobalcao.ui.theme.Espaco
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import com.example.portrasdobalcao.ui.components.BotaoFlutuante
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.ui.components.EstadoTela

@Composable
fun FornecedorScreen(
    fornecedores: List<Fornecedor>,
    onAdicionar: () -> Unit
) {
    Scaffold(
        floatingActionButton = {
            BotaoFlutuante(onClick = { onAbrir(null) }) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.fornecedor_novo))
            }
        }
    ) { padding ->
        EstadoTela(
            estado = estado.tela,
            textoVazio = stringResource(R.string.fornecedores_vazio),
            modifier = Modifier.padding(padding),
            onTentarDeNovo = onTentarDeNovo,
        ) { lista ->
            LazyColumn(
                Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(start = Espaco.Medio, top = Espaco.Medio, end = Espaco.Medio, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(Espaco.Pequeno),
            ) {
                items(lista, key = { it.id }) { fornecedor ->
                    CartaoApp(Modifier.fillMaxWidth(), onClick = { onAbrir(fornecedor) }) {
                        Column(Modifier.padding(Espaco.Medio)) {
                            Text(fornecedor.nome, style = MaterialTheme.typography.titleMedium)
                            // Sem telefone cadastrado, a linha some em vez de ficar vazia.
                            if (fornecedor.telefone.isNotBlank()) Text(fornecedor.telefone)
                        }
                    }
                }
            }
        }
    }
}
