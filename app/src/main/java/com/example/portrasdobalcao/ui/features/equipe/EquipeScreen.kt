package com.example.portrasdobalcao.ui.features.equipe

import androidx.compose.foundation.layout.Arrangement
import com.example.portrasdobalcao.ui.theme.Espaco
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.Membro
import com.example.portrasdobalcao.domain.model.Papel
import com.example.portrasdobalcao.ui.components.compartilharTexto
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.BotaoPrimario
import com.example.portrasdobalcao.ui.components.BotaoTexto
import com.example.portrasdobalcao.ui.components.DialogoConfirmacao
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.ui.components.SeletorSegmentado
import com.example.portrasdobalcao.ui.components.TituloSecao
import com.example.portrasdobalcao.ui.components.rotulo

/*
 * O que faz: mostra os membros da loja e o gerador de convites.
 * Por que existe: é onde o dono administra a equipe.
 * O que quebra se sumir: a rota Equipe fica sem tela.
 */
@Composable
fun EquipeScreen(
    estado: EquipeUiState,
    onVoltar: () -> Unit,
    onMudarPapel: (Membro, Papel) -> Unit,
    onPedirRemocao: (Membro) -> Unit,
    onConfirmarRemocao: () -> Unit,
    onCancelarRemocao: () -> Unit,
    onPapelDoConviteChange: (Papel) -> Unit,
    onGerarConvite: () -> Unit,
    onApagarConvite: () -> Unit,
    onTentarDeNovo: () -> Unit,
    onAvisoConsumido: () -> Unit,
) {
    val avisos = remember { SnackbarHostState() }
    val contexto = LocalContext.current
    // Trocar o papel muda o que a pessoa enxerga; o aviso confirma a troca.
    LaunchedEffect(estado.papelMudado) {
        val (nome, papel) = estado.papelMudado ?: return@LaunchedEffect
        avisos.showSnackbar(contexto.getString(R.string.equipe_papel_mudado, nome, contexto.getString(papel.rotulo)))
        onAvisoConsumido()
    }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(avisos) },
        topBar = { BarraTopo(titulo = stringResource(R.string.equipe_titulo), onVoltar = onVoltar) },
    ) { padding ->
        if (estado.carregando || estado.erro) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                if (estado.carregando) {
                    CircularProgressIndicator()
                } else {
                    Text(stringResource(R.string.comum_erro_carregar))
                }
            }
            return@Scaffold
        }
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(Espaco.Medio),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Convite(estado, onPapelDoConviteChange, onGerarConvite, onApagarConvite) }
            item { TituloSecao(stringResource(R.string.equipe_membros)) }
            items(estado.membros, key = { it.uid }) { membro ->
                CartaoMembro(membro, onMudarPapel, onPedirRemocao)
            }
        }
    }

    estado.removendo?.let { membro ->
        DialogoConfirmacao(
            titulo = stringResource(R.string.equipe_remover_titulo),
            texto = stringResource(R.string.equipe_remover_texto, membro.nome),
            rotuloConfirmar = stringResource(R.string.equipe_remover),
            onConfirmar = onConfirmarRemocao,
            onCancelar = onCancelarRemocao,
            perigo = true,
        )
    }
}

// Escolha do papel, botão de gerar e o código com a ação de copiar.
@Composable
private fun Convite(
    estado: EquipeUiState,
    onPapelChange: (Papel) -> Unit,
    onGerar: () -> Unit,
    onApagar: () -> Unit,
) {
    val areaDeTransferencia = LocalClipboardManager.current
    val contexto = LocalContext.current
    // Apagar o convite faz o código parar de valer, então pede confirmação.
    var apagando by rememberSaveable { mutableStateOf(false) }
    if (apagando) {
        DialogoConfirmacao(
            titulo = stringResource(R.string.equipe_apagar_titulo),
            texto = stringResource(R.string.equipe_apagar_texto),
            rotuloConfirmar = stringResource(R.string.equipe_apagar_convite),
            onConfirmar = { apagando = false; onApagar() },
            onCancelar = { apagando = false },
            perigo = true,
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(Espaco.Pequeno)) {
        TituloSecao(stringResource(R.string.equipe_convite))
        SeletorSegmentado(
            opcoes = listOf(Papel.FUNCIONARIO, Papel.GERENTE).map { it to stringResource(it.rotulo) },
            selecionado = estado.papelDoConvite,
            onSelecionar = onPapelChange,
        )
        BotaoPrimario(stringResource(R.string.equipe_gerar_convite), onGerar, Modifier.fillMaxWidth())
        estado.codigo?.let { codigo ->
            CartaoApp(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(Espaco.Medio)) {
                    Text(codigo, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                    Text(stringResource(R.string.equipe_validade))
                    BotaoTexto(stringResource(R.string.equipe_copiar), { areaDeTransferencia.setText(AnnotatedString(codigo)) })
                    val mensagem = stringResource(R.string.compartilhar_convite, codigo)
                    BotaoTexto(stringResource(R.string.comum_compartilhar), { compartilharTexto(contexto, mensagem) })
                    BotaoTexto(stringResource(R.string.equipe_apagar_convite), { apagando = true }, perigo = true)
                }
            }
        }
    }
}

// Um membro: o dono só aparece; os outros podem mudar de papel ou sair.
@Composable
private fun CartaoMembro(
    membro: Membro,
    onMudarPapel: (Membro, Papel) -> Unit,
    onRemover: (Membro) -> Unit,
) {
    CartaoApp(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(Espaco.Medio), verticalArrangement = Arrangement.spacedBy(Espaco.Minimo)) {
            Text(membro.nome, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(membro.email, style = MaterialTheme.typography.bodySmall)
            if (membro.papel == Papel.DONO) {
                Text(stringResource(membro.papel.rotulo))
            } else {
                SeletorSegmentado(
                    opcoes = listOf(Papel.FUNCIONARIO, Papel.GERENTE).map { it to stringResource(it.rotulo) },
                    selecionado = membro.papel,
                    onSelecionar = { onMudarPapel(membro, it) },
                )
                BotaoTexto(stringResource(R.string.equipe_remover), { onRemover(membro) }, perigo = true)
            }
        }
    }
}
