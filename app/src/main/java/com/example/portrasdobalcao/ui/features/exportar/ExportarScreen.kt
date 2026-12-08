package com.example.portrasdobalcao.ui.features.exportar

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.annotation.StringRes
import com.example.portrasdobalcao.ui.theme.Espaco
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.ui.components.larguraDeFormulario
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.EscolhaPeriodo
import com.example.portrasdobalcao.domain.model.OpcaoPeriodo
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.BotaoSecundario
import com.example.portrasdobalcao.ui.components.TituloSecao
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
            Modifier.padding(padding).fillMaxSize().larguraDeFormulario().verticalScroll(rememberScrollState()).padding(Espaco.Medio),
            verticalArrangement = Arrangement.spacedBy(Espaco.Pequeno),
        ) {
            Text(stringResource(R.string.exportar_explicacao), style = MaterialTheme.typography.bodyMedium)
            FiltroPeriodo(estado.periodo, onPeriodoChange, OpcaoPeriodo.entries - OpcaoPeriodo.TUDO)
            // Os seis arquivos em dois grupos, cada um com a frase do que contém.
            Grupo(R.string.exportar_grupo_planilhas, R.string.exportar_grupo_planilhas_ajuda, Exportacao.entries.filter { !it.ehPdf }, estado, onGerar)
            Grupo(R.string.exportar_grupo_pdf, R.string.exportar_grupo_pdf_ajuda, Exportacao.entries.filter { it.ehPdf }, estado, onGerar)
            if (estado.gerando) CircularProgressIndicator()
            estado.erro?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
        }
    }
    EntregaDeArquivo(estado.arquivo, onFecharArquivo)
}

private val Exportacao.ehPdf: Boolean
    get() = this == Exportacao.RELATORIO_PDF || this == Exportacao.PRODUTOS_PDF

// Um grupo de arquivos: título, o que ele serve e os botões.
@Composable
private fun Grupo(
    @StringRes titulo: Int,
    @StringRes ajuda: Int,
    tipos: List<Exportacao>,
    estado: ExportarUiState,
    onGerar: (Exportacao) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(Espaco.Pequeno)) {
        TituloSecao(stringResource(titulo))
        Text(stringResource(ajuda), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        tipos.forEach { tipo ->
            BotaoSecundario(
                texto = stringResource(tipo.rotulo),
                onClick = { onGerar(tipo) },
                enabled = !estado.gerando,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
