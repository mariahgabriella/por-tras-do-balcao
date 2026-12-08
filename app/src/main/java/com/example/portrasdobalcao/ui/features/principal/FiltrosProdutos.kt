package com.example.portrasdobalcao.ui.features.principal

import androidx.compose.foundation.layout.Arrangement
import com.example.portrasdobalcao.ui.theme.Espaco
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.Categoria
import com.example.portrasdobalcao.domain.usecase.OrdemProdutos
import com.example.portrasdobalcao.ui.components.ChipApp

// Texto de cada ordenação.
private fun rotuloDa(ordem: OrdemProdutos) = when (ordem) {
    OrdemProdutos.NOME -> R.string.ordem_nome
    OrdemProdutos.QUANTIDADE -> R.string.ordem_quantidade
    OrdemProdutos.VALOR_INVESTIDO -> R.string.ordem_valor
    OrdemProdutos.ATUALIZACAO -> R.string.ordem_atualizacao
}

// Três controles: "Ordenar" (com a categoria dentro do menu), "Acabando" e "Ocultos".
// Quebram de linha em tela estreita, em vez de ficarem cortados.
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FiltrosProdutos(
    filtros: Filtros,
    categorias: List<Categoria>,
    podeVerCusto: Boolean,
    onMudar: (Filtros) -> Unit,
) {
    var menuAberto by rememberSaveable { mutableStateOf(false) }
    val categoriaEscolhida = categorias.firstOrNull { it.id == filtros.categoriaId }
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Espaco.Pequeno),
    ) {
        Box {
            // Marcado quando há categoria escolhida; o nome dela aparece no chip.
            ChipApp(
                rotulo = listOfNotNull(
                    stringResource(rotuloDa(filtros.ordem)),
                    categoriaEscolhida?.nome,
                ).joinToString(" · "),
                selecionado = categoriaEscolhida != null,
                onClick = { menuAberto = true },
                icone = Icons.AutoMirrored.Filled.Sort,
            )
            DropdownMenu(expanded = menuAberto, onDismissRequest = { menuAberto = false }) {
                // Ordenar por valor investido revelaria o custo.
                OrdemProdutos.entries
                    .filter { podeVerCusto || it != OrdemProdutos.VALOR_INVESTIDO }
                    .forEach { ordem ->
                        ItemDoMenu(stringResource(rotuloDa(ordem)), ordem == filtros.ordem) {
                            menuAberto = false
                            onMudar(filtros.copy(ordem = ordem))
                        }
                    }
                if (categorias.isNotEmpty()) {
                    HorizontalDivider()
                    Text(
                        stringResource(R.string.filtro_categoria_titulo),
                        Modifier.padding(horizontal = Espaco.Medio, vertical = Espaco.Pequeno),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    ItemDoMenu(stringResource(R.string.filtro_todas_categorias), filtros.categoriaId == null) {
                        menuAberto = false
                        onMudar(filtros.copy(categoriaId = null))
                    }
                    categorias.forEach { categoria ->
                        ItemDoMenu(categoria.nome, categoria.id == filtros.categoriaId) {
                            menuAberto = false
                            onMudar(filtros.copy(categoriaId = categoria.id))
                        }
                    }
                }
            }
        }
        ChipApp(
            rotulo = stringResource(R.string.comum_estoque_baixo),
            selecionado = filtros.soEstoqueBaixo,
            onClick = { onMudar(filtros.copy(soEstoqueBaixo = !filtros.soEstoqueBaixo)) },
        )
        ChipApp(
            rotulo = stringResource(R.string.filtro_arquivados),
            selecionado = filtros.mostrarArquivados,
            onClick = { onMudar(filtros.copy(mostrarArquivados = !filtros.mostrarArquivados)) },
        )
    }
}

// Uma opção do menu; a escolhida leva um "certo", para não depender só da cor.
@Composable
private fun ItemDoMenu(texto: String, marcado: Boolean, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(texto) },
        onClick = onClick,
        trailingIcon = if (marcado) {
            { Icon(Icons.Default.Check, contentDescription = null) }
        } else {
            null
        },
    )
}
