package com.example.portrasdobalcao.domain.usecase

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.util.normalizar
import com.example.portrasdobalcao.util.parseCentavos

enum class CampoProduto { NOME, SKU, CODIGO, CATEGORIA, CUSTO, VENDA, MINIMA, QUANTIDADE }

// O que o formulário quer salvar, ainda em texto.
data class CadastroProduto(
    val id: String?,
    val nome: String,
    val sku: String,
    val codigoBarras: String,
    val categoriaId: String,
    val custo: String,
    val venda: String,
    val minima: String,
    // Só vale para produto novo.
    val quantidadeInicial: String?,
)

/*
 * O que faz: confere os campos de um produto e diz qual mensagem mostrar em cada um.
 * Por que existe: a regra fica fora da tela e vale em qualquer lugar que cadastre produto.
 * O que quebra se sumir: produtos inválidos ou repetidos podem ser salvos.
 */
fun validarProduto(cadastro: CadastroProduto, ativos: List<Produto>): Map<CampoProduto, Int> {
    val erros = mutableMapOf<CampoProduto, Int>()
    val outros = ativos.filter { it.id != cadastro.id }

    if (cadastro.nome.isBlank()) erros[CampoProduto.NOME] = R.string.comum_campo_vazio
    if (cadastro.categoriaId.isBlank()) erros[CampoProduto.CATEGORIA] = R.string.comum_campo_vazio

    val custo = parseCentavos(cadastro.custo)
    if (cadastro.custo.isBlank()) {
        erros[CampoProduto.CUSTO] = R.string.comum_campo_vazio
    } else if (custo == null || custo < 0) {
        erros[CampoProduto.CUSTO] = R.string.produto_erro_custo
    }
    // Preço de venda pode ficar vazio.
    if (cadastro.venda.isNotBlank() && parseCentavos(cadastro.venda) == null) {
        erros[CampoProduto.VENDA] = R.string.produto_erro_preco
    }

    erroDeInteiro(cadastro.minima)?.let { erros[CampoProduto.MINIMA] = it }
    cadastro.quantidadeInicial?.let { texto ->
        erroDeInteiro(texto)?.let { erros[CampoProduto.QUANTIDADE] = it }
    }

    // SKU e código de barras não podem se repetir entre os produtos ativos.
    if (repetido(cadastro.sku, outros.map { it.sku })) {
        erros[CampoProduto.SKU] = R.string.produto_erro_sku_repetido
    }
    if (repetido(cadastro.codigoBarras, outros.map { it.codigoBarras })) {
        erros[CampoProduto.CODIGO] = R.string.produto_erro_codigo_repetido
    }
    return erros
}

// Diz se o SKU ou o código de barras do produto já está em outro produto ativo.
// Usada ao mostrar de novo um produto oculto, que não passa pelo formulário.
fun repeteSkuOuCodigo(produto: Produto, ativos: List<Produto>): Boolean {
    val outros = ativos.filter { it.id != produto.id }
    return repetido(produto.sku, outros.map { it.sku }) || repetido(produto.codigoBarras, outros.map { it.codigoBarras })
}

// Obrigatório e inteiro, 0 ou maior.
private fun erroDeInteiro(texto: String): Int? {
    if (texto.isBlank()) return R.string.comum_campo_vazio
    val valor = texto.toIntOrNull()
    return if (valor == null || valor < 0) R.string.produto_erro_quantidade else null
}

private fun repetido(valor: String, existentes: List<String>): Boolean {
    val limpo = normalizar(valor)
    return limpo.isNotEmpty() && existentes.any { normalizar(it) == limpo }
}
