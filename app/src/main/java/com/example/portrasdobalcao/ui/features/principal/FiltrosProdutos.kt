package com.example.portrasdobalcao.ui.features.principal

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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

// Texto de cada ordenação.
private fun rotuloDa(ordem: OrdemProdutos) = when (ordem) {
    OrdemProdutos.NOME -> R.string.ordem_nome
    OrdemProdutos.QUANTIDADE -> R.string.ordem_quantidade
    OrdemProdutos.VALOR_INVESTIDO -> R.string.ordem_valor
    OrdemProdutos.ATUALIZACAO -> R.string.ordem_atualizacao
}

// Linha com a ordenação, os dois filtros e as categorias; rola para o lado.
@Composable
fun FiltrosProdutos(
    filtros: Filtros,
    categorias: List<Categoria>,
    podeVerCusto: Boolean,
    onMudar: (Filtros) -> Unit,
) {
    var menuAberto by rememberSaveable { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box {
            AssistChip(
                onClick = { menuAberto = true },
                leadingIcon = { Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = null) },
                label = { Text(stringResource(rotuloDa(filtros.ordem))) },
            )
            DropdownMenu(expanded = menuAberto, onDismissRequest = { menuAberto = false }) {
                // Ordenar por valor investido revelaria o custo.
                OrdemProdutos.entries
                    .filter { podeVerCusto || it != OrdemProdutos.VALOR_INVESTIDO }
                    .forEach { ordem ->
                        DropdownMenuItem(
                            text = { Text(stringResource(rotuloDa(ordem))) },
                            onClick = {
                                menuAberto = false
                                onMudar(filtros.copy(ordem = ordem))
                            },
                        )
                    }
            }
        }
        FilterChip(
            selected = filtros.soEstoqueBaixo,
            onClick = { onMudar(filtros.copy(soEstoqueBaixo = !filtros.soEstoqueBaixo)) },
            label = { Text(stringResource(R.string.comum_estoque_baixo)) },
        )
        FilterChip(
            selected = filtros.mostrarArquivados,
            onClick = { onMudar(filtros.copy(mostrarArquivados = !filtros.mostrarArquivados)) },
            label = { Text(stringResource(R.string.filtro_arquivados)) },
        )
        categorias.forEach { categoria ->
            val marcada = filtros.categoriaId == categoria.id
            FilterChip(
                selected = marcada,
                // Tocar de novo na categoria marcada tira o filtro.
                onClick = { onMudar(filtros.copy(categoriaId = categoria.id.takeUnless { marcada })) },
                label = { Text(categoria.nome) },
            )
        }
    }
}
