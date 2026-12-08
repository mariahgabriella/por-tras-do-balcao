package com.example.portrasdobalcao.ui.bloqueio

import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.compose.ui.text.style.TextAlign
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.ui.components.BotaoPrimario
import com.example.portrasdobalcao.ui.components.BotaoTexto
import com.example.portrasdobalcao.ui.components.rememberPedidoDeAutenticacao

/*
 * O que faz: cobre o app, pede a autenticação e deixa sair da conta.
 * Por que existe: o conteúdo da loja não pode aparecer antes de autenticar.
 * O que quebra se sumir: o app bloqueado não tem tela.
 */
@Composable
fun TelaBloqueio(onDesbloquear: () -> Unit, onSair: () -> Unit) {
    var falhou by rememberSaveable { mutableStateOf(false) }
    val autenticar = rememberPedidoDeAutenticacao(onErro = { falhou = true }) {
        falhou = false
        onDesbloquear()
    }
    // O pedido abre sozinho uma vez; depois de cancelar, só pelo botão.
    var jaPediu by rememberSaveable { mutableStateOf(false) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (!jaPediu) {
            jaPediu = true
            autenticar()
        }
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(Icons.Outlined.Lock, contentDescription = null)
        Text(
            stringResource(R.string.bloqueio_titulo),
            Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
        if (falhou) {
            Text(stringResource(R.string.bloqueio_erro), color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
        }
        BotaoPrimario(stringResource(R.string.bloqueio_desbloquear), autenticar)
        BotaoTexto(stringResource(R.string.perfil_sair), onSair)
    }
}
