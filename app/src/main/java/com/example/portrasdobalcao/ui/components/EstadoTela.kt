package com.example.portrasdobalcao.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.ui.UiState
import com.example.portrasdobalcao.ui.mensagemRes

/*
 * O que faz: desenha carregando, vazio e erro; no sucesso, chama o conteúdo da tela.
 * Por que existe: todas as listas novas tratam os 4 estados do mesmo jeito.
 * O que quebra se sumir: cada tela precisaria repetir os mesmos quatro casos.
 */
@Composable
fun <T> EstadoTela(
    estado: UiState<T>,
    textoVazio: String,
    modifier: Modifier = Modifier,
    onTentarDeNovo: () -> Unit = {},
    conteudo: @Composable (T) -> Unit,
) {
    when (estado) {
        is UiState.Sucesso -> conteudo(estado.itens)
        else -> Column(
            modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            when (estado) {
                is UiState.Erro -> {
                    Text(stringResource(estado.erro.mensagemRes()), textAlign = TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onTentarDeNovo) { Text(stringResource(R.string.comum_tentar_de_novo)) }
                }
                UiState.Vazio -> Text(
                    textoVazio,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                else -> CircularProgressIndicator()
            }
        }
    }
}
