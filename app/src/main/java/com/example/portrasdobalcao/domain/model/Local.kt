package com.example.portrasdobalcao.domain.model

/*
 * O que faz: guarda o id fixo do local de estoque que toda loja tem.
 * Por que existe: criação da loja, importação e movimentos usam o mesmo local padrão.
 * O que quebra se sumir: o estoque inicial fica sem lugar para ser gravado.
 */
const val ID_LOCAL_PADRAO = "padrao"

data class Local(
    val id: String,
    val nome: String,
    val padrao: Boolean,
)
