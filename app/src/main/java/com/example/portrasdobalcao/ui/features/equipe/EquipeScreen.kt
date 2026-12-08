package com.example.portrasdobalcao.ui.features.equipe

import com.example.portrasdobalcao.ui.components.EstadoCarregando
import com.example.portrasdobalcao.ui.components.EstadoErro
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.portrasdobalcao.ui.components.BotaoTexto
import com.example.portrasdobalcao.ui.components.DialogoConfirmacao
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.Membro
import com.example.portrasdobalcao.domain.model.Papel
import com.example.portrasdobalcao.ui.components.BarraTopo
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
) {
    var apagandoConvite by rememberSaveable { mutableStateOf(false) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraTopo(titulo = stringResource(R.string.equipe_titulo), onVoltar = onVoltar) },
    ) { padding ->
        if (estado.carregando || estado.erro) {
            val modificador = Modifier.padding(padding)
            if (estado.erro) {
                EstadoErro(stringResource(R.string.comum_erro_carregar), onTentarDeNovo, modificador)
            } else {
                EstadoCarregando(modificador)
            }
            return@Scaffold
        }
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Convite(estado, onPapelDoConviteChange, onGerarConvite, { apagandoConvite = true }) }
            item { TituloSecao(stringResource(R.string.equipe_membros)) }
            items(estado.membros, key = { it.uid }) { membro ->
                CartaoMembro(membro, onMudarPapel, onPedirRemocao)
            }
        }
    }

    if (apagandoConvite) {
        DialogoConfirmacao(
            titulo = stringResource(R.string.equipe_apagar_titulo),
            texto = stringResource(R.string.equipe_apagar_texto),
            rotuloConfirmar = stringResource(R.string.equipe_apagar_convite),
            onConfirmar = { apagandoConvite = false; onApagarConvite() },
            onCancelar = { apagandoConvite = false },
            perigo = true,
        )
    }

    estado.removendo?.let { membro ->
        AlertDialog(
            onDismissRequest = onCancelarRemocao,
            title = { Text(stringResource(R.string.equipe_remover_titulo)) },
            text = { Text(stringResource(R.string.equipe_remover_texto, membro.nome)) },
            confirmButton = {
                TextButton(onClick = onConfirmarRemocao) { Text(stringResource(R.string.equipe_remover)) }
            },
            dismissButton = { TextButton(onClick = onCancelarRemocao) { Text(stringResource(R.string.comum_cancelar)) } },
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
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TituloSecao(stringResource(R.string.equipe_convite))
        SeletorSegmentado(
            opcoes = listOf(Papel.FUNCIONARIO, Papel.GERENTE).map { it to stringResource(it.rotulo) },
            selecionado = estado.papelDoConvite,
            onSelecionar = onPapelChange,
        )
        Button(onClick = onGerar, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.equipe_gerar_convite))
        }
        estado.codigo?.let { codigo ->
            CartaoApp(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(codigo, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                    Text(stringResource(R.string.equipe_validade))
                    TextButton(onClick = { areaDeTransferencia.setText(AnnotatedString(codigo)) }) {
                        Text(stringResource(R.string.equipe_copiar))
                    }
                    TextButton(onClick = onApagar) { Text(stringResource(R.string.equipe_apagar_convite)) }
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
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
                // Passar a propriedade é o que deixa o dono atual sair da loja depois.
                var passando by rememberSaveable { mutableStateOf(false) }
                if (passando) {
                    DialogoConfirmacao(
                        titulo = stringResource(R.string.equipe_dono_titulo),
                        texto = stringResource(R.string.equipe_dono_texto, membro.nome),
                        rotuloConfirmar = stringResource(R.string.equipe_dono),
                        onConfirmar = { passando = false; onMudarPapel(membro, Papel.DONO) },
                        onCancelar = { passando = false },
                    )
                }
                BotaoTexto(stringResource(R.string.equipe_dono), { passando = true })
                BotaoTexto(stringResource(R.string.equipe_remover), { onRemover(membro) }, perigo = true)
            }
        }
    }
}
