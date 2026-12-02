package com.example.portrasdobalcao.ui.features.exportar

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.EscolhaPeriodo
import com.example.portrasdobalcao.domain.model.OpcaoPeriodo
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.EntregaDeArquivo
import com.example.portrasdobalcao.ui.components.FiltroPeriodo

@get:StringRes
private val Exportacao.rotulo: Int
    get() = when (this) {
        Exportacao.PRODUTOS_CSV -> R.string.exportar_produtos
        Exportacao.MOVIMENTOS_CSV -> R.string.exportar_movimentos
        Exportacao.VENDAS_CSV -> R.string.exportar_vendas
        Exportacao.RELATORIO_CSV -> R.string.exportar_relatorio
        Exportacao.RELATORIO_PDF -> R.string.exportar_relatorio_pdf
        Exportacao.PRODUTOS_PDF -> R.string.exportar_produtos_pdf
    }

/*
 * O que faz: escolhe o período e o que exportar.
 * Por que existe: é a tela Relatório → Exportar.
 * O que quebra se sumir: a rota de exportação fica sem tela.
 */
@Composable
fun ExportarScreen(
    estado: ExportarUiState,
    onVoltar: () -> Unit,
    onPeriodoChange: (EscolhaPeriodo) -> Unit,
    onGerar: (Exportacao) -> Unit,
    onFecharArquivo: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraTopo(titulo = stringResource(R.string.exportar_titulo), onVoltar = onVoltar) },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FiltroPeriodo(estado.periodo, onPeriodoChange, OpcaoPeriodo.entries - OpcaoPeriodo.TUDO)
            Exportacao.entries.forEach { tipo ->
                OutlinedButton(
                    onClick = { onGerar(tipo) },
                    enabled = !estado.gerando,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(tipo.rotulo))
                }
            }
            if (estado.gerando) CircularProgressIndicator()
            estado.erro?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
        }
    }
    EntregaDeArquivo(estado.arquivo, onFecharArquivo)
}
