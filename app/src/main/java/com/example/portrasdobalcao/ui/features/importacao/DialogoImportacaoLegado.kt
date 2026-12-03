package com.example.portrasdobalcao.ui.features.importacao

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.example.portrasdobalcao.R

/*
 * O que faz: mostra a pergunta, o andamento e o fim da importação.
 * Por que existe: é migração dos dados antigos, não um tutorial.
 * O que quebra se sumir: o usuário não consegue confirmar a importação.
 */
@Composable
fun DialogoImportacaoLegado(
    dialogo: DialogoImportacao,
    onImportar: () -> Unit,
    onFechar: () -> Unit,
) {
    if (dialogo == DialogoImportacao.Fechado) return
    val importando = dialogo == DialogoImportacao.Importando

    AlertDialog(
        onDismissRequest = { if (!importando) onFechar() },
        title = { Text(stringResource(R.string.importacao_titulo)) },
        text = {
            when (dialogo) {
                is DialogoImportacao.Perguntar ->
                    Text(
                        pluralStringResource(R.plurals.importacao_pergunta, dialogo.quantidade, dialogo.quantidade)
                    )
                is DialogoImportacao.Concluida ->
                    Text(
                        pluralStringResource(R.plurals.importacao_concluida, dialogo.quantidade, dialogo.quantidade)
                    )
                DialogoImportacao.Falhou -> Text(stringResource(R.string.importacao_erro))
                DialogoImportacao.Importando -> CircularProgressIndicator()
                DialogoImportacao.Fechado -> Unit
            }
        },
        confirmButton = {
            when (dialogo) {
                is DialogoImportacao.Perguntar, DialogoImportacao.Falhou ->
                    TextButton(onClick = onImportar) { Text(stringResource(R.string.importacao_importar)) }
                is DialogoImportacao.Concluida ->
                    TextButton(onClick = onFechar) { Text(stringResource(R.string.comum_ok)) }
                else -> Unit
            }
        },
        dismissButton = {
            if (dialogo is DialogoImportacao.Perguntar || dialogo == DialogoImportacao.Falhou) {
                TextButton(onClick = onFechar) { Text(stringResource(R.string.importacao_agora_nao)) }
            }
        },
    )
}
