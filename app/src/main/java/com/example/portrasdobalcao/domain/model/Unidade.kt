package com.example.portrasdobalcao.domain.model

/*
 * O que faz: lista as unidades de medida de um produto.
 * Por que existe: a quantidade precisa dizer o que está sendo contado.
 * O que quebra se sumir: os produtos ficam sem unidade.
 */
enum class Unidade {
    UN, KG, G, L, ML, CX, PCT, M;

    companion object {
        // Lê o texto salvo no banco; o desconhecido vira unidade.
        fun de(texto: String?): Unidade = entries.firstOrNull { it.name == texto } ?: UN
    }
}
