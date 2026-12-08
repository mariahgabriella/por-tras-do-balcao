package com.example.portrasdobalcao.ui.features.analise

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.ui.res.pluralStringResource
import com.example.portrasdobalcao.ui.components.rotulo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.portrasdobalcao.AppContainer
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.ui.UiState
import com.example.portrasdobalcao.util.fabrica
import com.example.portrasdobalcao.util.formatarCentavos
import com.example.portrasdobalcao.util.formatarDecimal
import com.example.portrasdobalcao.util.formatarPercentual

/*
 * O que faz: liga cada ViewModel de análise à tela comum e formata as linhas.
 * Por que existe: os textos dependem do Android e não ficam no domínio.
 * O que quebra se sumir: as rotas de análise não abrem.
 */

// Transforma o sucesso em linhas e trata lista vazia.
@Composable
private fun <T> UiState<List<T>>.emLinhas(linha: @Composable (T) -> LinhaAnalise): UiState<List<LinhaAnalise>> =
    when (this) {
        is UiState.Sucesso ->
            if (itens.isEmpty()) UiState.Vazio else UiState.Sucesso(itens.map { linha(it) })
        is UiState.Erro -> this
        UiState.Vazio -> UiState.Vazio
        UiState.Carregando -> UiState.Carregando
    }

@Composable
fun RotaCurvaAbc(container: AppContainer, onVoltar: () -> Unit) {
    val vm: CurvaAbcViewModel = viewModel(
        factory = fabrica { CurvaAbcViewModel(container.sessaoRepository, container.vendaRepository) }
    )
    val estado by vm.estado.collectAsStateWithLifecycle()
    val periodo by vm.periodo.collectAsStateWithLifecycle()
    AnaliseScreen(
        titulo = stringResource(R.string.abc_titulo),
        explicacao = stringResource(R.string.abc_explicacao),
        estado = estado.emLinhas {
            LinhaAnalise(
                id = it.produtoId,
                titulo = it.nome,
                detalhe = stringResource(
                    R.string.abc_detalhe,
                    formatarCentavos(it.receitaCentavos),
                    formatarPercentual(it.acumulado),
                ),
                destaque = stringResource(R.string.abc_classe, it.classe.name),
            )
        },
        onVoltar = onVoltar,
        onTentarDeNovo = vm::tentarDeNovo,
        periodo = periodo,
        onPeriodoChange = { vm.periodo.value = it },
    )
}

@Composable
fun RotaGiro(container: AppContainer, onVoltar: () -> Unit) {
    val vm: GiroViewModel = viewModel(
        factory = fabrica {
            GiroViewModel(
                container.sessaoRepository,
                container.catalogoRepository,
                container.movimentoRepository,
            )
        }
    )
    val estado by vm.estado.collectAsStateWithLifecycle()
    val periodo by vm.periodo.collectAsStateWithLifecycle()
    AnaliseScreen(
        titulo = stringResource(R.string.giro_titulo),
        explicacao = stringResource(R.string.giro_explicacao),
        estado = estado.emLinhas {
            LinhaAnalise(
                id = it.produto.id,
                titulo = it.produto.nome,
                // Sem estoque no período não há giro, então não há percentual para dizer.
                detalhe = it.giro?.let { giro -> stringResource(R.string.giro_percentual, formatarPercentual(giro * 100)) }
                    ?: stringResource(R.string.giro_sem_estoque),
                destaque = stringResource(R.string.giro_detalhe, it.vendido, formatarDecimal(it.estoqueMedio)),
            )
        },
        onVoltar = onVoltar,
        onTentarDeNovo = vm::tentarDeNovo,
        periodo = periodo,
        onPeriodoChange = { vm.periodo.value = it },
    )
}

@Composable
fun RotaParados(container: AppContainer, onVoltar: () -> Unit) {
    val vm: ParadosViewModel = viewModel(
        factory = fabrica {
            ParadosViewModel(
                container.sessaoRepository,
                container.lojaRepository,
                container.catalogoRepository,
                container.movimentoRepository,
            )
        }
    )
    val estado by vm.estado.collectAsStateWithLifecycle()
    val dias by vm.dias.collectAsStateWithLifecycle()
    AnaliseScreen(
        titulo = stringResource(R.string.parados_titulo),
        explicacao = pluralStringResource(R.plurals.parados_explicacao, dias, dias),
        estado = estado.emLinhas {
            LinhaAnalise(
                id = it.id,
                titulo = it.nome,
                detalhe = "${it.quantidadeTotal} ${stringResource(it.unidade.rotulo)}",
                destaque = formatarCentavos(it.valorInvestidoCentavos),
            )
        },
        onVoltar = onVoltar,
        onTentarDeNovo = vm::tentarDeNovo,
    )
}
