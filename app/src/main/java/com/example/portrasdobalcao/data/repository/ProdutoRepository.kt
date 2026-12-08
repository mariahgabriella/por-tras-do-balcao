package com.example.portrasdobalcao.data.repository

import com.example.portrasdobalcao.data.legado.AppDatabase
import com.example.portrasdobalcao.model.ProdutoItem
import com.example.portrasdobalcao.model.ResultadoOperacao
import com.example.portrasdobalcao.model.TipoMovimentacao
import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlin.coroutines.cancellation.CancellationException

/*
 * O que faz: lê e movimenta o estoque da v1.0 no Room.
 * Por que existe: as abas Estoque e Relatório ainda não foram trocadas.
 * O que quebra se sumir: essas duas abas deixam de compilar.
 */
class ProdutoRepository(private val db: AppDatabase) {
    private val produtoDao = db.produtoDao()
    private val estoqueDao = db.estoqueDao()

    // Junta cada produto ativo com o seu estoque.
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

    // Entrada soma, saída subtrai; a saída nunca deixa a quantidade negativa.
    suspend fun movimentar(produtoId: Long, tipo: TipoMovimentacao, quantidade: Int): ResultadoOperacao {
        if (quantidade <= 0) return ResultadoOperacao.QuantidadeInvalida
        return try {
            db.withTransaction<ResultadoOperacao> {
                val atual = estoqueDao.buscarPorProduto(produtoId)
                    ?: return@withTransaction ResultadoOperacao.Erro
                val novo = when (tipo) {
                    TipoMovimentacao.ENTRADA -> Math.addExact(atual.quantidade, quantidade)
                    TipoMovimentacao.SAIDA -> atual.quantidade - quantidade
                }
                if (novo < 0) {
                    ResultadoOperacao.EstoqueInsuficiente(atual.quantidade)
                } else {
                    estoqueDao.atualizar(atual.copy(quantidade = novo))
                    // mantém Produto.quantidadeEstoque igual ao Estoque
                    produtoDao.buscarPorId(produtoId)?.let { produtoDao.atualizar(it.copy(quantidadeEstoque = novo)) }
                    ResultadoOperacao.Sucesso
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ResultadoOperacao.Erro
        }
    }
}
