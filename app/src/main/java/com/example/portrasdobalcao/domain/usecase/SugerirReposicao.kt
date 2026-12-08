package com.example.portrasdobalcao.domain.usecase

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.domain.model.Fornecedor
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.util.normalizar

// Um produto a repor e quanto falta para sair do estoque baixo.
data class SugestaoReposicao(val produto: Produto, val quantidade: Int)

// Fornecedor nulo é o grupo "Sem fornecedor".
data class GrupoReposicao(val fornecedor: Fornecedor?, val sugestoes: List<SugestaoReposicao>)

/*
 * O que faz: lista os produtos em estoque baixo, agrupados pelo primeiro fornecedor.
 * Por que existe: é a ponte entre o aviso de estoque baixo e o pedido de compra.
 * O que quebra se sumir: a lista de reposição fica vazia.
 */
fun sugerirReposicao(produtos: List<Produto>, fornecedores: List<Fornecedor>): List<GrupoReposicao> {
    val ativos = fornecedores.filter { it.ativo }.associateBy { it.id }
    return semAgrupadores(produtos)
        .filter { it.ativo && it.estoqueBaixo }
        .sortedBy { normalizar(it.nome) }
        // Fornecedor arquivado é pulado.
        .groupBy { produto -> produto.fornecedorIds.firstNotNullOfOrNull { ativos[it] } }
        .map { (fornecedor, itens) ->
            // Uma unidade acima do mínimo.
            val sugestoes = itens.map { SugestaoReposicao(it, it.quantidadeMinima - it.quantidadeTotal + 1) }
            GrupoReposicao(fornecedor, sugestoes)
        }
        .sortedWith(compareBy({ it.fornecedor == null }, { normalizar(it.fornecedor?.nome.orEmpty()) }))
}
