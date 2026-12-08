// O que faz: desenha os diálogos do Perfil: sair da conta, sair da loja, excluir a conta e editar os dados da loja.
// Por que existe: o PerfilScreen.kt passava de 300 linhas; os diálogos ficam aqui, a tela fica só com o corpo.
// O que quebra se sumir: o Perfil deixa de mostrar qualquer confirmação ou o formulário da loja.

package com.example.portrasdobalcao.ui.features.perfil

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.ui.components.BotaoTexto
import com.example.portrasdobalcao.ui.components.CampoComRotulo
import com.example.portrasdobalcao.ui.components.DialogoConfirmacao
import com.example.portrasdobalcao.ui.components.rotulo

// Mostra o diálogo que o estado pede; sem diálogo, não desenha nada.
@Composable
internal fun DialogosDoPerfil(
    estado: PerfilUiState,
    onConfirmarSair: () -> Unit,
    onConfirmarSairDaLoja: () -> Unit,
    onConfirmarExcluirConta: () -> Unit,
    onFecharDialogo: () -> Unit,
    onEditNomeLojaChange: (String) -> Unit,
    onEditCategoriaChange: (String) -> Unit,
    onEditDiasParadoChange: (String) -> Unit,
    onSalvarDados: () -> Unit,
) {
    when (estado.dialogo) {
        DialogoPerfil.NENHUM -> Unit

        DialogoPerfil.SAIR -> DialogoConfirmacao(
            titulo = stringResource(R.string.perfil_sair_titulo),
            texto = stringResource(R.string.perfil_sair_texto),
            rotuloConfirmar = stringResource(R.string.perfil_sair),
            onConfirmar = onConfirmarSair,
            onCancelar = onFecharDialogo,
            perigo = true,
        )

        DialogoPerfil.SAIR_DA_LOJA -> DialogoConfirmacao(
            titulo = stringResource(R.string.perfil_sair_loja_titulo),
            texto = stringResource(R.string.perfil_sair_loja_texto),
            rotuloConfirmar = stringResource(R.string.perfil_sair_loja),
            onConfirmar = onConfirmarSairDaLoja,
            onCancelar = onFecharDialogo,
            perigo = true,
        )

        DialogoPerfil.EXCLUIR_CONTA -> DialogoConfirmacao(
            titulo = stringResource(R.string.perfil_excluir_titulo),
            texto = stringResource(R.string.perfil_excluir_texto),
            rotuloConfirmar = stringResource(R.string.perfil_excluir_conta),
            onConfirmar = onConfirmarExcluirConta,
            onCancelar = onFecharDialogo,
            perigo = true,
        )

        DialogoPerfil.EDITAR_DADOS -> AlertDialog(
            onDismissRequest = onFecharDialogo,
            title = { Text(stringResource(R.string.perfil_editar_titulo)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    CampoComRotulo(
                        rotulo = stringResource(R.string.loja_nome),
                        valor = estado.editNomeLoja,
                        onValorChange = onEditNomeLojaChange,
                        isError = estado.nomeLojaVazio,
                        mensagemErro = if (estado.nomeLojaVazio) stringResource(R.string.comum_campo_vazio) else null,
                    )
                    Spacer(Modifier.height(12.dp))
                    CampoComRotulo(
                        rotulo = stringResource(R.string.loja_categoria),
                        valor = estado.editCategoria,
                        onValorChange = onEditCategoriaChange,
                        isError = estado.categoriaVazia,
                        mensagemErro = if (estado.categoriaVazia) stringResource(R.string.comum_campo_vazio) else null,
                    )
                    Spacer(Modifier.height(12.dp))
                    CampoComRotulo(
                        rotulo = stringResource(R.string.perfil_dias_parado),
                        valor = estado.editDiasParado,
                        onValorChange = onEditDiasParadoChange,
                        isError = estado.diasParadoInvalido,
                        mensagemErro = if (estado.diasParadoInvalido) {
                            stringResource(R.string.perfil_dias_parado_erro)
                        } else {
                            null
                        },
                        teclado = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                }
            },
            confirmButton = { BotaoTexto(stringResource(R.string.comum_salvar), onSalvarDados) },
            dismissButton = { BotaoTexto(stringResource(R.string.comum_cancelar), onFecharDialogo) },
        )
    }
}
