package com.example.portrasdobalcao.data.repository

import kotlinx.coroutines.flow.map

import androidx.room.withTransaction
import com.example.portrasdobalcao.data.AppDatabase
import com.example.portrasdobalcao.model.Estoque
import com.example.portrasdobalcao.model.Produto
import com.example.portrasdobalcao.model.ProdutoItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/*
 * O que faz: lê o estoque da v1.0 no Room.
 * Por que existe: a aba Relatório ainda não foi trocada.
 * O que quebra se sumir: essa aba deixa de compilar.
 */
class ProdutoRepository(private val db: AppDatabase) {
    private val produtoDao = db.produtoDao()
    private val estoqueDao = db.estoqueDao()

    fun observarItens(): Flow<List<ProdutoItem>> =
        combine(produtoDao.observarTodos(), estoqueDao.listarTodos()) { produtos, estoques ->
            val porProduto = estoques.associateBy { it.produtoId }
            produtos.map { p ->
                val e = porProduto[p.id]
                ProdutoItem(
                    id = p.id,
                    nome = p.nome,
                    categoria = p.categoria,
                    quantidade = e?.quantidade ?: 0,
                    quantidadeMinima = e?.quantidadeMinima ?: 0,
                    precoCusto = p.precoCusto,
                )
            }
        }
}
