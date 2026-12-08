package com.example.portrasdobalcao.domain.model

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.domain.usecase.ResultadoCategoria
import com.example.portrasdobalcao.domain.usecase.ResumoVendas

/*
 * O que faz: junta o que cada PDF precisa mostrar.
 * Por que existe: quem gera o arquivo não busca dados no banco.
 * O que quebra se sumir: os PDFs ficam sem conteúdo.
 */
data class DadosPdfRelatorio(
    val loja: String,
    val periodo: Periodo,
    val investidoCentavos: Long,
    val resumo: ResumoVendas,
    // Nome da categoria (vazio = sem categoria) e os números dela.
    val categorias: List<Pair<String, ResultadoCategoria>>,
    val produtos: List<Produto>,
)
