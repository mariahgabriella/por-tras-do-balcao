package com.example.portrasdobalcao.domain.model

/*
 * O que faz: representa uma categoria de produtos.
 * Por que existe: categoria é um cadastro, não um texto solto no produto.
 * O que quebra se sumir: não há como agrupar produtos.
 */
data class Categoria(
    val id: String,
    val nome: String,
    // Minúsculo, sem acento e sem espaços nas pontas; usado para não repetir nomes.
    val nomeNormalizado: String,
)
