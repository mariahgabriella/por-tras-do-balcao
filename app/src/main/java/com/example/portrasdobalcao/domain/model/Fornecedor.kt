package com.example.portrasdobalcao.domain.model

/*
 * O que faz: representa um fornecedor da loja.
 * Por que existe: produtos e pedidos de compra apontam para ele.
 * O que quebra se sumir: as compras deixam de compilar.
 */
data class Fornecedor(
    // Vazio enquanto não foi salvo.
    val id: String = "",
    val nome: String,
    // Só dígitos, com DDD.
    val telefone: String,
    val email: String = "",
    val documento: String = "",
    val ativo: Boolean = true,
)
