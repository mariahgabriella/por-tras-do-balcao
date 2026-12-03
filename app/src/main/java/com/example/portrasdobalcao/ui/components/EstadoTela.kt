package com.example.portrasdobalcao.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.ui.UiState
import com.example.portrasdobalcao.ui.mensagemRes
import com.example.portrasdobalcao.ui.theme.Espaco

/*
 * O que faz: desenha carregando, vazio e erro; no sucesso, chama o conteúdo da tela.
 * Por que existe: todas as listas tratam os 4 estados do mesmo jeito.
 * O que quebra se sumir: cada tela precisaria repetir os mesmos quatro casos.
 */
@Composable
fun <T> EstadoTela(
    estado: UiState<T>,
    textoVazio: String,
    modifier: Modifier = Modifier,
    onTentarDeNovo: () -> Unit = {},
    // Botão do estado vazio, como "Cadastrar primeiro produto".
    rotuloAcaoVazio: String? = null,
    onAcaoVazio: () -> Unit = {},
    conteudo: @Composable (T) -> Unit,
) {
    when (estado) {
        is UiState.Sucesso -> conteudo(estado.itens)
        is UiState.Erro -> EstadoErro(stringResource(estado.erro.mensagemRes()), onTentarDeNovo, modifier)
        UiState.Vazio -> EstadoVazio(textoVazio, modifier, rotuloAcaoVazio, onAcaoVazio)
        UiState.Carregando -> EstadoCarregando(modifier)
    }
}

// Coluna centralizada que os três estados usam.
@Composable
private fun Centralizado(modifier: Modifier, conteudo: @Composable () -> Unit) {
    Column(
        modifier.fillMaxSize().padding(Espaco.Grande),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) { conteudo() }
}

// A tela está esperando os dados.
@Composable
fun EstadoCarregando(modifier: Modifier = Modifier) {
    val descricao = stringResource(R.string.comum_carregando)
    Centralizado(modifier) {
        CircularProgressIndicator(Modifier.semantics { contentDescription = descricao })
    }
}

// Não há nada para mostrar ainda; explica e, se houver, oferece o primeiro passo.
@Composable
fun EstadoVazio(
    texto: String,
    modifier: Modifier = Modifier,
    rotuloAcao: String? = null,
    onAcao: () -> Unit = {},
) {
    Centralizado(modifier) {
        Text(texto, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (rotuloAcao != null) {
            Spacer(Modifier.height(Espaco.Medio))
            BotaoPrimario(rotuloAcao, onAcao)
        }
    }
}

// Deu erro; diz o que houve e deixa tentar de novo.
@Composable
fun EstadoErro(mensagem: String, onTentarDeNovo: () -> Unit, modifier: Modifier = Modifier) {
    Centralizado(modifier) {
        Text(mensagem, textAlign = TextAlign.Center)
        Spacer(Modifier.height(Espaco.Medio))
        BotaoPrimario(stringResource(R.string.comum_tentar_de_novo), onTentarDeNovo)
    }
}
