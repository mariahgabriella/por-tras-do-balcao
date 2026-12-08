package com.example.portrasdobalcao.domain.usecase

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.domain.model.Produto

/*
 * O que faz: junta cada produto às suas variações.
 * Por que existe: o produto pai só agrupa; os números dele são a soma das variações.
 * O que quebra se sumir: a lista mostra variações soltas e os totais podem contar em dobro.
 */
data class GrupoProduto(
    val produto: Produto,
    val variacoes: List<Produto> = emptyList(),
) {
    val ehPai: Boolean get() = variacoes.isNotEmpty()

    val quantidade: Int
        get() = if (ehPai) variacoes.sumOf { it.quantidadeTotal } else produto.quantidadeTotal

    val valorInvestidoCentavos: Long
        get() = if (ehPai) variacoes.sumOf { it.valorInvestidoCentavos } else produto.valorInvestidoCentavos

    val estoqueBaixo: Boolean
        get() = if (ehPai) variacoes.any { it.estoqueBaixo } else produto.estoqueBaixo

    val atualizadoEm: Long
        get() = maxOf(produto.atualizadoEm, variacoes.maxOfOrNull { it.atualizadoEm } ?: 0)
}

// Variação cujo pai não está na lista aparece sozinha, para não sumir.
fun agruparVariacoes(produtos: List<Produto>): List<GrupoProduto> {
    val ids = produtos.map { it.id }.toSet()
    val (filhas, topo) = produtos.partition { it.produtoPaiId in ids }
    val porPai = filhas.groupBy { it.produtoPaiId }
    return topo.map { GrupoProduto(it, porPai[it.id].orEmpty()) }
}

// Produtos que têm estoque próprio: todos, menos os agrupadores. Relatórios usam esta lista.
fun semAgrupadores(produtos: List<Produto>): List<Produto> {
    val pais = produtos.mapNotNull { it.produtoPaiId }.toSet()
    return produtos.filterNot { it.id in pais }
}
