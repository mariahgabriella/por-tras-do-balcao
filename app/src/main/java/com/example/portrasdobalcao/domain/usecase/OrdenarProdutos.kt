package com.example.portrasdobalcao.domain.usecase

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.util.normalizar

/*
 * O que faz: ordena a lista de produtos pelo critério escolhido.
 * Por que existe: a ordem é regra do catálogo, não da tela.
 * O que quebra se sumir: a lista perde as opções de ordenação.
 */
enum class OrdemProdutos { NOME, QUANTIDADE, VALOR_INVESTIDO, ATUALIZACAO }

// Nome e quantidade do menor para o maior; valor e data do maior para o menor.
fun ordenarProdutos(grupos: List<GrupoProduto>, ordem: OrdemProdutos): List<GrupoProduto> {
    val porNome = compareBy<GrupoProduto> { normalizar(it.produto.nome) }
    val criterio = when (ordem) {
        OrdemProdutos.NOME -> porNome
        OrdemProdutos.QUANTIDADE -> compareBy<GrupoProduto> { it.quantidade }.then(porNome)
        OrdemProdutos.VALOR_INVESTIDO ->
            compareByDescending<GrupoProduto> { it.valorInvestidoCentavos }.then(porNome)
        OrdemProdutos.ATUALIZACAO -> compareByDescending<GrupoProduto> { it.atualizadoEm }.then(porNome)
    }
    return grupos.sortedWith(criterio)
}
