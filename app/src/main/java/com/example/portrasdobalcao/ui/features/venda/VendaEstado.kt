package com.example.portrasdobalcao.ui.features.venda

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.annotation.StringRes
import com.example.portrasdobalcao.domain.model.ID_LOCAL_PADRAO
import com.example.portrasdobalcao.domain.model.Local
import com.example.portrasdobalcao.domain.model.Papel
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.podeGerirCatalogo
import com.example.portrasdobalcao.util.parseCentavos

/*
 * O que faz: guarda o carrinho e o que a tela de venda mostra.
 * Por que existe: o carrinho fica no ViewModel e sobrevive à troca de aba.
 * O que quebra se sumir: a tela Vender não tem o que desenhar.
 */

// Um item do carrinho, como está digitado.
data class LinhaCarrinho(
    val produto: Produto,
    val quantidade: String,
    // Vazio quando o produto não tem preço de venda.
    val preco: String,
) {
    val totalCentavos: Long get() = (quantidade.toIntOrNull() ?: 0) * (parseCentavos(preco) ?: 0)
}

data class VendaUiState(
    val papel: Papel = Papel.FUNCIONARIO,
    val busca: String = "",
    // Resultado da busca para adicionar.
    val encontrados: List<Produto> = emptyList(),
    val linhas: List<LinhaCarrinho> = emptyList(),
    // Produtos que mais saíram nas vendas recentes, para vender com um toque.
    val maisVendidos: List<Produto> = emptyList(),
    val locais: List<Local> = emptyList(),
    val localId: String = ID_LOCAL_PADRAO,
    val carregando: Boolean = true,
    // A sessão ou a leitura falhou; a tela oferece "Tentar de novo".
    val erroCarregar: Boolean = false,
    @StringRes val erro: Int? = null,
    @StringRes val mensagem: Int? = null,
) {
    // Só gestor muda o preço na hora da venda.
    val podeEditarPreco: Boolean get() = papel.podeGerirCatalogo()

    val totalCentavos: Long get() = linhas.sumOf { it.totalCentavos }
}
