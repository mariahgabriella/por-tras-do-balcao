package com.kaigang.balcao.domain.usecase

import androidx.compose.material.icons.automirrored.outlined.List
import com.kaigang.balcao.domain.model.Produto
import com.kaigang.balcao.util.normalizar

/*
 * O que faz: procura produtos por trecho do nome, do SKU ou do código de barras.
 * Por que existe: o Firestore não busca por trecho; a lista já está no aparelho.
 * O que quebra se sumir: a busca para de funcionar.
 */

// Diz se o produto combina com o texto buscado. Texto vazio combina com tudo.
fun Produto.combinaCom(busca: String): Boolean {
    val termo = normalizar(busca)
    if (termo.isEmpty()) return true
    return listOf(nome, sku, codigoBarras).any { normalizar(it).contains(termo) }
}

fun filtrarProdutos(produtos: List<Produto>, busca: String): List<Produto> =
    produtos.filter { it.combinaCom(busca) }
