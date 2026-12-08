package com.example.portrasdobalcao.domain.model
import androidx.compose.material.icons.automirrored.outlined.List

/*
 * O que faz: representa um produto da loja. Dinheiro sempre em centavos.
 * Por que existe: é o modelo que telas, regras e banco compartilham.
 * O que quebra se sumir: o catálogo inteiro deixa de compilar.
 */
data class Produto(
    val id: String,
    val nome: String,
    val sku: String = "",
    val codigoBarras: String = "",
    val categoriaId: String = "",
    val unidade: Unidade = Unidade.UN,
    val precoCustoCentavos: Long = 0,
    val precoVendaCentavos: Long? = null,
    val quantidadeMinima: Int = 0,
    val quantidadeTotal: Int = 0,
    val estoquePorLocal: Map<String, Int> = emptyMap(),
    val fornecedorIds: List<String> = emptyList(),
    val fotoPath: String? = null,
    val fotoUrl: String? = null,
    // Preenchido só nas variações: aponta para o produto que as agrupa.
    val produtoPaiId: String? = null,
    val atributos: Map<String, String> = emptyMap(),
    val ativo: Boolean = true,
    // Momento da última alteração, em milissegundos.
    val atualizadoEm: Long = 0,
    val criadoEm: Long = 0,
) {
    // Estoque baixo só existe quando há um mínimo configurado.
    val estoqueBaixo: Boolean
        get() = quantidadeMinima > 0 && quantidadeTotal <= quantidadeMinima

    val valorInvestidoCentavos: Long
        get() = precoCustoCentavos * quantidadeTotal
}
