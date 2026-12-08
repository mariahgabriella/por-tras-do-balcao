package com.example.portrasdobalcao.ui.features.inventario

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.usecase.RevisaoInventario
import com.example.portrasdobalcao.ui.components.BotaoTexto

// Mostra o que vai mudar e o que ficou sem contar, antes de confirmar.
@Composable
fun DialogoRevisao(revisao: RevisaoInventario, onConfirmar: () -> Unit, onFechar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onFechar,
        title = { Text(stringResource(R.string.inventario_revisao)) },
        text = {
            LazyColumn(Modifier.heightIn(max = 400.dp)) {
                item { Subtitulo(R.string.inventario_divergencias) }
                if (revisao.divergencias.isEmpty()) {
                    item { Text(stringResource(R.string.inventario_sem_divergencias)) }
                }
                items(revisao.divergencias) { d ->
                    Text(
                        stringResource(
                            R.string.inventario_linha_divergencia,
                            d.produto.nome,
                            d.saldo,
                            d.contado,
                        )
                    )
                }
                if (revisao.naoContados.isNotEmpty()) {
                    item { Subtitulo(R.string.inventario_nao_contados) }
                    items(revisao.naoContados) { Text(it.nome) }
                }
            }
        },
        // Botões com verbo: concluir a conferência, ou voltar a contar.
        confirmButton = { BotaoTexto(stringResource(R.string.inventario_concluir), onConfirmar) },
        dismissButton = { BotaoTexto(stringResource(R.string.comum_voltar), onFechar) },
    )
}

@Composable
private fun Subtitulo(texto: Int) {
    Text(stringResource(texto), style = MaterialTheme.typography.titleSmall)
}
