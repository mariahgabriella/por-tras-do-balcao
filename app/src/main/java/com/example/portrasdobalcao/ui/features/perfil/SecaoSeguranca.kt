package com.example.portrasdobalcao.ui.features.perfil

import androidx.compose.foundation.layout.Column
import com.example.portrasdobalcao.ui.theme.Espaco
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.ui.components.LinhaInterruptor
import com.example.portrasdobalcao.ui.components.MenuOpcoes
import com.example.portrasdobalcao.ui.components.autenticacaoDisponivel
import com.example.portrasdobalcao.ui.components.rememberPedidoDeAutenticacao

// 0 é "imediato".
private val OPCOES_DE_MINUTOS = listOf(0, 1, 5, 15)

/*
 * O que faz: o interruptor do bloqueio do app e o tempo de espera.
 * Por que existe: ligar exige autenticar, para ninguém se trancar do lado de fora.
 * O que quebra se sumir: não há como ligar o bloqueio.
 */
@Composable
fun SecaoSeguranca(
    estado: AparelhoUiState,
    onBiometriaChange: (Boolean) -> Unit,
    onMinutosChange: (Int) -> Unit,
) {
    val disponivel = autenticacaoDisponivel()
    val confirmar = rememberPedidoDeAutenticacao { onBiometriaChange(true) }
    LinhaInterruptor(
        texto = stringResource(R.string.bloqueio_interruptor),
        ligado = estado.biometriaAtiva,
        // Sempre dá para desligar, mesmo que a senha do aparelho tenha sido removida.
        habilitado = disponivel || estado.biometriaAtiva,
        explicacao = if (disponivel) null else stringResource(R.string.bloqueio_indisponivel),
        onChange = { ligar -> if (ligar) confirmar() else onBiometriaChange(false) },
    )
    if (!estado.biometriaAtiva) return
    Column(Modifier.padding(horizontal = Espaco.Medio, vertical = Espaco.Pequeno)) {
        MenuOpcoes(
            rotulo = stringResource(R.string.bloqueio_tempo),
            opcoes = OPCOES_DE_MINUTOS.map { minutos ->
                minutos to if (minutos == 0) {
                    stringResource(R.string.bloqueio_imediato)
                } else {
                    pluralStringResource(R.plurals.bloqueio_minutos, minutos, minutos)
                }
            },
            selecionado = estado.bloqueioMinutos,
            onSelecionar = onMinutosChange,
        )
    }
}
