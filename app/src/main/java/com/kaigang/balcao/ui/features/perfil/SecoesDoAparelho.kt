package com.kaigang.balcao.ui.features.perfil

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kaigang.balcao.AppContainer
import com.kaigang.balcao.R
import com.kaigang.balcao.ui.components.CartaoApp
import com.kaigang.balcao.ui.components.TituloSecao
import com.kaigang.balcao.util.fabrica

/*
 * O que faz: junta no Perfil as preferências deste aparelho.
 * Por que existe: a tela de Perfil não cresce a cada preferência nova.
 * O que quebra se sumir: aviso e bloqueio somem do Perfil.
 */
@Composable
fun SecoesDoAparelho(container: AppContainer) {
    val vm: AparelhoViewModel = viewModel(
        factory = fabrica {
            AparelhoViewModel(container.preferenciasRepository, container.controleDeBloqueio)
        }
    )
    val estado by vm.estado.collectAsStateWithLifecycle()
    Spacer(Modifier.height(20.dp))
    TituloSecao(stringResource(R.string.perfil_secao_avisos))
    CartaoApp(Modifier.fillMaxWidth()) {
        SecaoAvisos(estado.avisoLigado, vm::onAvisoChange)
    }
    Spacer(Modifier.height(20.dp))
    TituloSecao(stringResource(R.string.perfil_secao_seguranca))
    CartaoApp(Modifier.fillMaxWidth()) {
        SecaoSeguranca(estado, vm::onBiometriaChange, vm::onBloqueioMinutosChange)
    }
}
