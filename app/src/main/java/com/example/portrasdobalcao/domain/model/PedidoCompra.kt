package com.example.portrasdobalcao.domain.model
import androidx.compose.material.icons.automirrored.outlined.List

/*
 * O que faz: representa um pedido de compra a um fornecedor.
 * Por que existe: liga a reposição à entrada da mercadoria.
 * O que quebra se sumir: as compras deixam de compilar.
 */

// 100 itens cabem em um único lote no recebimento.
const val ITENS_MAXIMOS_POR_PEDIDO = 100

enum class StatusPedido {
    RASCUNHO, ENVIADO, RECEBIDO, CANCELADO;

    // Recebido e cancelado são o fim da linha.
    fun podeMudarPara(novo: StatusPedido): Boolean = when (this) {
        RASCUNHO -> novo == ENVIADO || novo == CANCELADO
        ENVIADO -> novo == RECEBIDO || novo == CANCELADO
        RECEBIDO, CANCELADO -> false
    }
}

data class ItemPedido(
    val produtoId: String,
    val nome: String,
    val quantidade: Int,
    val custoUnitarioCentavos: Long,
)

data class PedidoCompra(
    // Vazio enquanto não foi salvo.
    val id: String = "",
    val fornecedorId: String,
    val status: StatusPedido = StatusPedido.RASCUNHO,
    val itens: List<ItemPedido> = emptyList(),
    val numeroNota: String = "",
    val criadoEm: Long = 0,
) {
    val totalCentavos: Long get() = itens.sumOf { it.quantidade * it.custoUnitarioCentavos }
}
