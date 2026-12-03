package com.example.portrasdobalcao.model

/** Produto já juntado com seu Estoque, pronto para as telas. */
data class ProdutoItem(
    val id: Long,
    val nome: String,
    val categoria: String,
    val quantidade: Int,
    val quantidadeMinima: Int,
    val precoCusto: Double,
) {
    val estoqueBaixo: Boolean get() = quantidade <= quantidadeMinima
    val subtotal: Double get() = precoCusto * quantidade
}
