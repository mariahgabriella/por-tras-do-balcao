package com.example.portrasdobalcao.ui.features.importarcsv

import com.example.portrasdobalcao.ui.components.larguraDeFormulario
import com.example.portrasdobalcao.domain.model.ModoImportacao
import com.example.portrasdobalcao.ui.components.SeletorSegmentado
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.LeituraCsv
import com.example.portrasdobalcao.domain.model.MotivoErro
import com.example.portrasdobalcao.domain.model.ProblemaArquivo
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.EntregaDeArquivo

// Planilhas salvam CSV com tipos diferentes conforme o aparelho.
private val TIPOS_CSV = arrayOf(
    "text/csv",
    "text/comma-separated-values",
    "text/plain",
    "application/csv",
    "application/vnd.ms-excel",
)

@get:StringRes
private val MotivoErro.rotulo: Int
    get() = when (this) {
        MotivoErro.NOME_VAZIO -> R.string.csv_erro_nome
        MotivoErro.CUSTO_INVALIDO -> R.string.csv_erro_custo
        MotivoErro.PRECO_INVALIDO -> R.string.csv_erro_preco
        MotivoErro.UNIDADE_DESCONHECIDA -> R.string.csv_erro_unidade
        MotivoErro.QUANTIDADE_INVALIDA -> R.string.csv_erro_quantidade
        MotivoErro.MINIMO_INVALIDO -> R.string.csv_erro_minimo
        MotivoErro.CODIGO_REPETIDO -> R.string.csv_erro_codigo
    }

@get:StringRes
private val ProblemaArquivo.rotulo: Int
    get() = when (this) {
        ProblemaArquivo.ILEGIVEL -> R.string.csv_arquivo_ilegivel
        ProblemaArquivo.NAO_UTF8 -> R.string.csv_arquivo_utf8
        ProblemaArquivo.SEM_COLUNAS -> R.string.csv_arquivo_colunas
        ProblemaArquivo.GRANDE_DEMAIS -> R.string.csv_arquivo_grande
        ProblemaArquivo.VAZIO -> R.string.csv_arquivo_vazio
    }

// Contagem no singular ou no plural.
@Composable
private fun quantos(@PluralsRes texto: Int, numero: Int) = pluralStringResource(texto, numero, numero)

/*
 * O que faz: baixa o modelo, escolhe o arquivo e mostra a prévia.
 * Por que existe: é a tela Perfil → Importar produtos (CSV).
 * O que quebra se sumir: a rota de importação fica sem tela.
 */
@Composable
fun ImportarCsvScreen(
    estado: ImportarCsvUiState,
    onVoltar: () -> Unit,
    onEscolher: (String) -> Unit,
    onBaixarModelo: () -> Unit,
    onFecharModelo: () -> Unit,
    onModoChange: (ModoImportacao) -> Unit,
    onImportar: () -> Unit,
) {
    val seletor = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onEscolher(uri.toString())
    }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraTopo(titulo = stringResource(R.string.csv_titulo), onVoltar = onVoltar) },
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize().larguraDeFormulario(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item { Text(stringResource(R.string.csv_explicacao)) }
            item {
                OutlinedButton(onClick = onBaixarModelo, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.csv_baixar_modelo))
                }
            }
            item {
                Button(
                    onClick = { seletor.launch(TIPOS_CSV) },
                    enabled = !estado.lendo,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.csv_escolher))
                }
            }
            if (estado.lendo || estado.gravando) item { CircularProgressIndicator() }
            estado.resumo?.let {
                item {
                    val criados = pluralStringResource(R.plurals.csv_criados, it.criados, it.criados)
                    val atualizados =
                        pluralStringResource(R.plurals.csv_atualizados, it.atualizados, it.atualizados)
                    Text(stringResource(R.string.csv_concluido, criados, atualizados))
                }
            }
            if (estado.falhou) {
                item { Text(stringResource(R.string.csv_falhou), color = MaterialTheme.colorScheme.error) }
            }
            when (val leitura = estado.leitura) {
                null -> Unit
                is LeituraCsv.Recusado -> item {
                    Text(stringResource(leitura.problema.rotulo), color = MaterialTheme.colorScheme.error)
                }
                is LeituraCsv.Lido -> {
                    item {
                        Text(
                            stringResource(
                                R.string.csv_previa,
                                quantos(R.plurals.csv_linhas_validas, leitura.validas.size),
                                quantos(R.plurals.csv_linhas_com_erro, leitura.erros.size),
                            ),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    if (leitura.validas.isNotEmpty()) {
                        item {
                            SeletorSegmentado(
                                opcoes = listOf(
                                    ModoImportacao.SO_NOVOS to stringResource(R.string.csv_modo_novos),
                                    ModoImportacao.NOVOS_E_ATUALIZAR to stringResource(R.string.csv_modo_atualizar),
                                ),
                                selecionado = estado.modo,
                                onSelecionar = onModoChange,
                            )
                        }
                        item {
                            Button(
                                onClick = onImportar,
                                enabled = !estado.gravando,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(stringResource(R.string.csv_importar))
                            }
                        }
                    }
                    items(leitura.erros, key = { it.linha }) { erro ->
                        Text(
                            stringResource(R.string.csv_linha_erro, erro.linha, stringResource(erro.motivo.rotulo)),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
    EntregaDeArquivo(estado.modelo, onFecharModelo)
}
