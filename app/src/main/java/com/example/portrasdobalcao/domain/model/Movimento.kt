package com.example.portrasdobalcao.domain.model

/*
 * O que faz: descreve uma mudança de quantidade já validada.
 * Por que existe: toda mudança de estoque vira um registro de histórico.
 * O que quebra se sumir: não há como movimentar estoque.
 */
enum class TipoMovimento { ENTRADA, SAIDA, AJUSTE, TRANSFERENCIA, VENDA }

data class Movimento(
    val produtoId: String,
    val produtoNome: String,
    val tipo: TipoMovimento,
    // Efeito em cada local: positivo entra, negativo sai.
    val deltasPorLocal: Map<String, Int>,
    // Valor absoluto movido (útil na transferência, cujo efeito total é zero).
    val quantidade: Int,
    val localOrigemId: String? = null,
    val localDestinoId: String? = null,
    val custoUnitarioCentavos: Long? = null,
    val precoUnitarioCentavos: Long? = null,
    val lote: String? = null,
    // Data de validade em milissegundos; só é registrada.
    val validade: Long? = null,
    val vendaId: String? = null,
    val pedidoId: String? = null,
    val inventarioId: String? = null,
) {
    // Efeito sobre a quantidade total do produto.
    val delta: Int get() = deltasPorLocal.values.sum()
}
