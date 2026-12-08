package com.example.portrasdobalcao.ui.features.semloja

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.ui.components.larguraDeFormulario
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.ui.components.BotaoPrimario
import com.example.portrasdobalcao.ui.components.BotaoTexto
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.CampoComRotulo
import com.example.portrasdobalcao.ui.components.SeletorSegmentado

/*
 * O que faz: formulário para criar a loja ou digitar um código de convite.
 * Por que existe: todo usuário precisa pertencer a uma loja.
 * O que quebra se sumir: contas novas ficam paradas depois do login.
 */
@Composable
fun SemLojaScreen(
    estado: SemLojaUiState,
    onModoChange: (ModoSemLoja) -> Unit,
    onNomeChange: (String) -> Unit,
    onCategoriaChange: (String) -> Unit,
    onCodigoChange: (String) -> Unit,
    onCriar: (nomeLocalPadrao: String) -> Unit,
    onEntrarPorConvite: () -> Unit,
    onSair: () -> Unit,
) {
    val nomeLocalPadrao = stringResource(R.string.local_padrao_nome)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraTopo(titulo = stringResource(R.string.semloja_titulo)) },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .larguraDeFormulario()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            SeletorSegmentado(
                opcoes = listOf(
                    ModoSemLoja.CRIAR to stringResource(R.string.semloja_criar),
                    ModoSemLoja.CONVITE to stringResource(R.string.semloja_convite),
                ),
                selecionado = estado.modo,
                onSelecionar = onModoChange,
            )
            Spacer(Modifier.height(24.dp))

            when (estado.modo) {
                ModoSemLoja.CRIAR -> {
                    CampoComRotulo(
                        rotulo = stringResource(R.string.loja_nome),
                        valor = estado.nome,
                        onValorChange = onNomeChange,
                        isError = estado.erroNome != null,
                        mensagemErro = estado.erroNome?.let { stringResource(it) },
                    )
                    Spacer(Modifier.height(12.dp))
                    CampoComRotulo(
                        rotulo = stringResource(R.string.loja_categoria),
                        valor = estado.categoria,
                        onValorChange = onCategoriaChange,
                        placeholder = stringResource(R.string.loja_categoria_dica),
                        isError = estado.erroCategoria != null,
                        mensagemErro = estado.erroCategoria?.let { stringResource(it) },
                    )
                }

                ModoSemLoja.CONVITE -> CampoComRotulo(
                    rotulo = stringResource(R.string.semloja_codigo),
                    valor = estado.codigo,
                    onValorChange = onCodigoChange,
                    isError = estado.erroCodigo != null,
                    mensagemErro = estado.erroCodigo?.let { stringResource(it) },
                )
            }

            estado.erro?.let {
                Spacer(Modifier.height(12.dp))
                Text(stringResource(it), color = MaterialTheme.colorScheme.error)
            }
            Spacer(Modifier.height(24.dp))

            if (estado.enviando) {
                CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
            } else {
                val rotulo = if (estado.modo == ModoSemLoja.CRIAR) R.string.semloja_criar else R.string.semloja_entrar
                BotaoPrimario(
                    texto = stringResource(rotulo),
                    onClick = { if (estado.modo == ModoSemLoja.CRIAR) onCriar(nomeLocalPadrao) else onEntrarPorConvite() },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(12.dp))
            BotaoTexto(stringResource(R.string.semloja_sair), onSair, Modifier.align(Alignment.CenterHorizontally))
        }
    }
}
