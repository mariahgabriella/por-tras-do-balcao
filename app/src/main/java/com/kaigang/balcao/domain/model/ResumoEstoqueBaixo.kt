package com.kaigang.balcao.domain.model
import androidx.compose.material.icons.automirrored.outlined.List

// O que o widget mostra: quantos produtos estão baixos e alguns nomes.
data class ResumoEstoqueBaixo(val quantidade: Int, val primeirosNomes: List<String>)
