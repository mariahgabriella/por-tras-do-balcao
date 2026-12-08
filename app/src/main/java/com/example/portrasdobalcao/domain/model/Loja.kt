package com.example.portrasdobalcao.domain.model

/*
 * O que faz: modelos da loja e dos membros da equipe.
 * Por que existe: as telas não usam documentos do Firebase direto.
 * O que quebra se sumir: Perfil e Equipe deixam de compilar.
 */
data class Loja(
    val id: String,
    val nome: String,
    val categoria: String,
    val diasParado: Int,
)

data class Membro(
    val uid: String,
    val nome: String,
    val email: String,
    val papel: Papel,
)
