package com.example.portrasdobalcao.ui.features.semloja

import com.example.portrasdobalcao.ui.components.BotaoTexto
import androidx.compose.foundation.layout.Column
import com.example.portrasdobalcao.ui.theme.Espaco
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.ui.components.larguraDeFormulario
import com.example.portrasdobalcao.R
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
                .padding(Espaco.Medio),
        ) {
            SeletorSegmentado(
                opcoes = listOf(
                    ModoSemLoja.CRIAR to stringResource(R.string.semloja_criar),
                    ModoSemLoja.CONVITE to stringResource(R.string.semloja_convite),
                ),
                selecionado = estado.modo,
                onSelecionar = onModoChange,
            )
            Spacer(Modifier.height(Espaco.Grande))

            when (estado.modo) {
                ModoSemLoja.CRIAR -> {
                    CampoComRotulo(
                        rotulo = stringResource(R.string.loja_nome),
                        valor = estado.nome,
                        onValorChange = onNomeChange,
                    )
                    Spacer(Modifier.height(12.dp))
                    CampoComRotulo(
                        rotulo = stringResource(R.string.loja_categoria),
                        valor = estado.categoria,
                        onValorChange = onCategoriaChange,
                        placeholder = stringResource(R.string.loja_categoria_dica),
                    )
                }

                ModoSemLoja.CONVITE -> CampoComRotulo(
                    rotulo = stringResource(R.string.semloja_codigo),
                    valor = estado.codigo,
                    onValorChange = onCodigoChange,
                )
            }

            estado.erro?.let {
                Spacer(Modifier.height(12.dp))
                Text(stringResource(it), color = MaterialTheme.colorScheme.error)
            }
            Spacer(Modifier.height(Espaco.Grande))

            if (estado.enviando) {
                CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
            } else {
                Button(
                    onClick = {
                        if (estado.modo == ModoSemLoja.CRIAR) onCriar(nomeLocalPadrao) else onEntrarPorConvite()
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    val rotulo = if (estado.modo == ModoSemLoja.CRIAR) R.string.semloja_criar else R.string.semloja_entrar
                    Text(stringResource(rotulo), fontWeight = FontWeight.Bold)
                }
            }
            // Quem entrou com a conta errada precisa conseguir voltar.
            BotaoTexto(stringResource(R.string.semloja_sair), onSair, Modifier.fillMaxWidth())
        }
    }
}
