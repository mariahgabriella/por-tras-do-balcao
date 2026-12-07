package com.example.portrasdobalcao.domain.model

// O que o widget mostra: quantos produtos estão baixos e alguns nomes.
data class ResumoEstoqueBaixo(val quantidade: Int, val primeirosNomes: List<String>)
