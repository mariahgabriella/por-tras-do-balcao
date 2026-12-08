package com.example.portrasdobalcao.domain.repository

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.ProdutoImportado

/*
 * O que faz: descreve onde os dados importados são lidos e gravados na nuvem.
 * Por que existe: o domínio importa sem conhecer o Firebase.
 * O que quebra se sumir: a importação deixa de compilar.
 */
interface ImportacaoRepository {
    // Ids dos produtos que a loja já tem, para não importar duas vezes.
    suspend fun idsDeProdutos(lojaId: String): Resultado<Set<String>>

    // Categorias da loja: nome normalizado -> id.
    suspend fun categorias(lojaId: String): Resultado<Map<String, String>>

    // Cria as categorias e devolve nome normalizado -> id. Não espera o servidor.
    fun criarCategorias(lojaId: String, nomes: List<String>): Map<String, String>

    // Grava um lote de produtos com o movimento do saldo inicial. Não espera o servidor.
    fun gravarProdutos(lojaId: String, autor: Autor, produtos: List<ProdutoImportado>)
}
