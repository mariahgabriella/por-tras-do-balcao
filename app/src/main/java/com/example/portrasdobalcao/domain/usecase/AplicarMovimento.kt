package com.example.portrasdobalcao.domain.usecase

import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.Movimento
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.model.TipoMovimento
import com.example.portrasdobalcao.domain.repository.MovimentoRepository
import kotlin.math.abs

// O que a tela quer fazer, antes de validar.
data class PedidoMovimento(
    val produto: Produto,
    val tipo: TipoMovimento,
    // Sempre positiva, menos no ajuste, onde o sinal diz se soma ou subtrai.
    val quantidade: Int,
    val localId: String,
    // Verdadeiro quando o produto agrupa variações e por isso não tem estoque.
    val ehPai: Boolean = false,
    val custoUnitarioCentavos: Long? = null,
    val lote: String? = null,
    val validade: Long? = null,
    // Só na transferência.
    val localDestinoId: String? = null,
    val inventarioId: String? = null,
    // Preenchido no recebimento de uma compra.
    val pedidoId: String? = null,
    val precoUnitarioCentavos: Long? = null,
    val vendaId: String? = null,
)

/*
 * O que faz: valida e aplica uma mudança de estoque.
 * Por que existe: é a única porta de entrada para mudar quantidades.
 * O que quebra se sumir: o estoque pode ficar negativo ou sem histórico.
 */
class AplicarMovimento(private val repositorio: MovimentoRepository) {

    // Valida e grava um movimento.
    suspend operator fun invoke(lojaId: String, autor: Autor, pedido: PedidoMovimento): Resultado<Unit> =
        when (val preparado = preparar(pedido)) {
            is Resultado.Sucesso -> repositorio.aplicar(lojaId, autor, listOf(preparado.valor))
            is Resultado.Falha -> preparado
        }

    // Só valida e monta o movimento; usado por quem grava vários de uma vez.
    fun preparar(pedido: PedidoMovimento): Resultado<Movimento> {
        val ajuste = pedido.tipo == TipoMovimento.AJUSTE
        val quantidadeValida = if (ajuste) pedido.quantidade != 0 else pedido.quantidade > 0
        if (!quantidadeValida) return recusar(R.string.quantidade_invalida)
        if (!pedido.produto.ativo) return recusar(R.string.movimento_produto_arquivado)
        if (pedido.ehPai) return recusar(R.string.movimento_produto_pai)

        val delta = when (pedido.tipo) {
            TipoMovimento.ENTRADA, TipoMovimento.AJUSTE -> pedido.quantidade
            TipoMovimento.SAIDA, TipoMovimento.VENDA, TipoMovimento.TRANSFERENCIA -> -pedido.quantidade
        }
        val destino = pedido.localDestinoId
        if (pedido.tipo == TipoMovimento.TRANSFERENCIA && (destino == null || destino == pedido.localId)) {
            return recusar(R.string.movimento_destino_invalido)
        }
        // O saldo é o último valor observado; o servidor confere de novo o total.
        val saldo = pedido.produto.estoquePorLocal[pedido.localId] ?: 0
        if (saldo + delta < 0) return recusar(R.string.erro_estoque_insuficiente)

        // A transferência tira de um local e põe no outro: o total não muda.
        val transferencia = pedido.tipo == TipoMovimento.TRANSFERENCIA && destino != null
        val deltas = if (transferencia) {
            mapOf(pedido.localId to delta, destino!! to -delta)
        } else {
            mapOf(pedido.localId to delta)
        }

        return Resultado.Sucesso(
            Movimento(
                produtoId = pedido.produto.id,
                produtoNome = pedido.produto.nome,
                tipo = pedido.tipo,
                deltasPorLocal = deltas,
                quantidade = abs(delta),
                localOrigemId = pedido.localId.takeIf { delta < 0 },
                localDestinoId = if (transferencia) destino else pedido.localId.takeIf { delta > 0 },
                custoUnitarioCentavos = pedido.custoUnitarioCentavos,
                lote = pedido.lote,
                validade = pedido.validade,
                inventarioId = pedido.inventarioId,
                pedidoId = pedido.pedidoId,
                precoUnitarioCentavos = pedido.precoUnitarioCentavos,
                vendaId = pedido.vendaId,
            )
        )
    }

    private fun recusar(mensagem: Int) = Resultado.Falha(ErroApp.Validacao(mensagem))
}
