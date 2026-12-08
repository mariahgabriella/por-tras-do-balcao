package com.example.portrasdobalcao.domain.usecase

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.PedidoCompra
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.model.StatusPedido
import com.example.portrasdobalcao.domain.model.TipoMovimento
import com.example.portrasdobalcao.domain.repository.PedidoCompraRepository

// O que chegou de um item.
data class ItemRecebido(
    val produtoId: String,
    // Zero quando o item não veio.
    val quantidade: Int,
    val custoUnitarioCentavos: Long,
    val atualizarCusto: Boolean,
)

data class Recebimento(
    val numeroNota: String,
    val localId: String,
    val itens: List<ItemRecebido>,
)

/*
 * O que faz: transforma o recebimento em entradas, custos novos e o fechamento do pedido.
 * Por que existe: tudo precisa ser gravado junto.
 * O que quebra se sumir: a mercadoria comprada não entra no estoque.
 */
class ReceberPedido(
    private val aplicarMovimento: AplicarMovimento,
    private val repositorio: PedidoCompraRepository,
) {
    operator fun invoke(
        lojaId: String,
        autor: Autor,
        pedido: PedidoCompra,
        recebimento: Recebimento,
        produtos: List<Produto>,
    ): Resultado<Unit> {
        if (!pedido.status.podeMudarPara(StatusPedido.RECEBIDO)) return recusar(R.string.recebimento_erro_status)
        val chegaram = recebimento.itens.filter { it.quantidade > 0 }
        if (chegaram.isEmpty()) return recusar(R.string.recebimento_erro_vazio)

        val porId = produtos.associateBy { it.id }
        val custos = mutableMapOf<String, Long>()
        val entradas = chegaram.map { item ->
            // Produto arquivado não está na lista: a pessoa zera o item para continuar.
            val produto = porId[item.produtoId] ?: return recusar(R.string.movimento_produto_arquivado)
            if (item.atualizarCusto && item.custoUnitarioCentavos != produto.precoCustoCentavos) {
                custos[produto.id] = item.custoUnitarioCentavos
            }
            val entrada = PedidoMovimento(
                produto = produto,
                tipo = TipoMovimento.ENTRADA,
                quantidade = item.quantidade,
                localId = recebimento.localId,
                custoUnitarioCentavos = item.custoUnitarioCentavos,
                pedidoId = pedido.id,
            )
            when (val preparado = aplicarMovimento.preparar(entrada)) {
                is Resultado.Sucesso -> preparado.valor
                is Resultado.Falha -> return preparado
            }
        }
        repositorio.receber(lojaId, autor, pedido.id, recebimento.numeroNota.trim(), entradas, custos)
        return Resultado.Sucesso(Unit)
    }

    private fun recusar(mensagem: Int) = Resultado.Falha(ErroApp.Validacao(mensagem))
}
