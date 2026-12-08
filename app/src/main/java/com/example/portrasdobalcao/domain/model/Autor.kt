package com.example.portrasdobalcao.domain.model

/*
 * O que faz: identifica quem está fazendo uma alteração.
 * Por que existe: produtos e movimentações registram quem mexeu.
 * O que quebra se sumir: o histórico fica sem usuário.
 */
data class Autor(val uid: String, val nome: String)
