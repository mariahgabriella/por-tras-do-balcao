package com.example.portrasdobalcao.domain.model

/*
 * O que faz: modelos usados na importação da v1.0.
 * Por que existe: separa o que foi lido do aparelho do que será gravado na nuvem.
 * O que quebra se sumir: a importação deixa de compilar.
 */

// Um produto como a v1.0 guardava, já junto com o estoque.
data class ProdutoLegado(
    val id: Long,
    val nome: String,
    val categoria: String,
    val precoCusto: Double,
    val quantidade: Int,
    val quantidadeMinima: Int,
)

// Nome e categoria da loja que a v1.0 cadastrou.
data class LojaLegada(val nome: String, val categoria: String)

// Um produto pronto para a nuvem: id fixo, categoria por id e custo em centavos.
data class ProdutoImportado(
    val id: String,
    val nome: String,
    val categoriaId: String,
    val precoCustoCentavos: Long,
    val quantidade: Int,
    val quantidadeMinima: Int,
)
