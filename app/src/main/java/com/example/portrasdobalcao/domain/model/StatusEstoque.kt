package com.example.portrasdobalcao.domain.model

/*
 * O que faz: diz se a quantidade de um produto está em dia, acabando ou zerada.
 * Por que existe: o mesmo selo aparece em Produtos, Estoque e Vender, com a mesma regra.
 * O que quebra se sumir: os selos de status deixam de compilar.
 */
enum class StatusEstoque { EM_DIA, ACABANDO, ZERADO }

// Zerado vale mais que acabando. Sem aviso configurado (mínimo 0), só existe em dia ou zerado.
fun statusDoEstoque(quantidade: Int, minima: Int): StatusEstoque = when {
    quantidade <= 0 -> StatusEstoque.ZERADO
    minima > 0 && quantidade <= minima -> StatusEstoque.ACABANDO
    else -> StatusEstoque.EM_DIA
}

fun Produto.status(): StatusEstoque = statusDoEstoque(quantidadeTotal, quantidadeMinima)
