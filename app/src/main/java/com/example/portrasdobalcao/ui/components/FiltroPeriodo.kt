package com.example.portrasdobalcao.ui.components

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.EscolhaPeriodo
import com.example.portrasdobalcao.domain.model.OpcaoPeriodo

/*
 * O que faz: seletor de período, com as datas quando for personalizado.
 * Por que existe: histórico e relatórios usam o mesmo filtro.
 * O que quebra se sumir: não há como escolher o período.
 */
@Composable
fun FiltroPeriodo(
    escolha: EscolhaPeriodo,
    onChange: (EscolhaPeriodo) -> Unit,
    opcoes: List<OpcaoPeriodo> = OpcaoPeriodo.entries,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        MenuOpcoes(
            rotulo = stringResource(R.string.periodo_rotulo),
            opcoes = opcoes.map { it to stringResource(it.rotulo) },
            selecionado = escolha.opcao,
            onSelecionar = { onChange(escolha.copy(opcao = it)) },
        )
        if (escolha.opcao != OpcaoPeriodo.PERSONALIZADO) return@Column
        CampoData(stringResource(R.string.periodo_de), escolha.de) { onChange(escolha.copy(de = it)) }
        CampoData(stringResource(R.string.periodo_ate), escolha.ate) { onChange(escolha.copy(ate = it)) }
    }
}

private val OpcaoPeriodo.rotulo: Int
    get() = when (this) {
        OpcaoPeriodo.TUDO -> R.string.periodo_tudo
        OpcaoPeriodo.HOJE -> R.string.periodo_hoje
        OpcaoPeriodo.SETE_DIAS -> R.string.periodo_7_dias
        OpcaoPeriodo.TRINTA_DIAS -> R.string.periodo_30_dias
        OpcaoPeriodo.MES_ATUAL -> R.string.periodo_mes
        OpcaoPeriodo.PERSONALIZADO -> R.string.periodo_personalizado
    }
