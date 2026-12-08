package com.example.portrasdobalcao.domain.model
import androidx.compose.material.icons.automirrored.outlined.List

/*
 * O que faz: representa uma venda registrada. Dinheiro em centavos.
 * Por que existe: preço e custo ficam congelados no momento da venda.
 * O que quebra se sumir: vendas e relatórios deixam de compilar.
 */

// 100 itens cabem em um único lote (2 escritas por item mais a venda).
const val ITENS_MAXIMOS_POR_VENDA = 100

data class ItemVenda(
    val produtoId: String,
    val nome: String,
    val quantidade: Int,
    val precoUnitarioCentavos: Long,
    val custoUnitarioCentavos: Long,
) {
    val totalCentavos: Long get() = precoUnitarioCentavos * quantidade
    val custoTotalCentavos: Long get() = custoUnitarioCentavos * quantidade
}

data class Venda(
    // Vazio enquanto não foi gravada.
    val id: String = "",
    val itens: List<ItemVenda>,
    val totalCentavos: Long = itens.sumOf { it.totalCentavos },
    val custoTotalCentavos: Long = itens.sumOf { it.custoTotalCentavos },
    val uid: String = "",
    val criadoEm: Long = 0,
)
