package com.example.portrasdobalcao.domain.model

/*
 * O que faz: representa uma contagem física de um local.
 * Por que existe: a contagem fica salva enquanto não é concluída.
 * O que quebra se sumir: o inventário deixa de compilar.
 */
data class Inventario(
    val id: String,
    val localId: String,
    // Falso depois de concluído: aí só dá para consultar.
    val aberto: Boolean,
    // Produto e quantidade contada.
    val contagens: Map<String, Int>,
    val iniciadoEm: Long,
)
