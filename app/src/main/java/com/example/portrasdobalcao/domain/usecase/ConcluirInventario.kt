package com.example.portrasdobalcao.domain.usecase

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.Inventario
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.model.TipoMovimento
import com.example.portrasdobalcao.domain.repository.InventarioRepository

// Produto cuja contagem não bate com o sistema.
data class Divergencia(val produto: Produto, val saldo: Int, val contado: Int)

data class RevisaoInventario(
    val divergencias: List<Divergencia>,
    // Produtos do local sem contagem: ficam como estão.
    val naoContados: List<Produto>,
)

// Compara a contagem com o saldo atual do sistema.
fun revisarInventario(inventario: Inventario, produtos: List<Produto>): RevisaoInventario {
    val divergencias = produtos.mapNotNull { produto ->
        val contado = inventario.contagens[produto.id] ?: return@mapNotNull null
        val saldo = produto.estoquePorLocal[inventario.localId] ?: 0
        if (contado == saldo) null else Divergencia(produto, saldo, contado)
    }
    val naoContados = produtos.filter {
        inventario.localId in it.estoquePorLocal && it.id !in inventario.contagens
    }
    return RevisaoInventario(divergencias, naoContados)
}

/*
 * O que faz: gera um ajuste por produto divergente e fecha o inventário.
 * Por que existe: a contagem só vira estoque quando é confirmada.
 * O que quebra se sumir: o inventário nunca corrige o saldo.
 */
class ConcluirInventario(
    private val aplicarMovimento: AplicarMovimento,
    private val repositorio: InventarioRepository,
) {
    operator fun invoke(
        lojaId: String,
        autor: Autor,
        inventario: Inventario,
        divergencias: List<Divergencia>,
    ): Resultado<Unit> {
        val movimentos = divergencias.map { d ->
            val pedido = PedidoMovimento(
                produto = d.produto,
                tipo = TipoMovimento.AJUSTE,
                quantidade = d.contado - d.saldo,
                localId = inventario.localId,
                inventarioId = inventario.id,
            )
            // Se um ajuste for recusado, nada é gravado.
            when (val preparado = aplicarMovimento.preparar(pedido)) {
                is Resultado.Sucesso -> preparado.valor
                is Resultado.Falha -> return preparado
            }
        }
        repositorio.concluir(lojaId, autor, inventario.id, movimentos)
        return Resultado.Sucesso(Unit)
    }
}
