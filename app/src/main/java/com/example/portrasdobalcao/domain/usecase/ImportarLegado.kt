package com.example.portrasdobalcao.domain.usecase

import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.ProdutoImportado
import com.example.portrasdobalcao.domain.model.ProdutoLegado
import com.example.portrasdobalcao.domain.repository.ImportacaoRepository
import com.example.portrasdobalcao.domain.repository.LegadoRepository
import com.example.portrasdobalcao.util.normalizar
import java.math.BigDecimal
import java.math.RoundingMode

// Cada produto gera duas escritas; 200 fica abaixo do limite de 500 por lote.
private const val PRODUTOS_POR_LOTE = 200

/*
 * O que faz: copia os produtos ativos da v1.0 para a loja na nuvem.
 * Por que existe: quem já usava o app não pode perder o cadastro.
 * O que quebra se sumir: os dados antigos ficam presos no aparelho.
 */
class ImportarLegado(
    private val legado: LegadoRepository,
    private val destino: ImportacaoRepository,
) {
    // Quantos produtos a v1.0 tem para importar; 0 se não há banco ou já foi feito.
    suspend fun quantidadeDisponivel(): Int {
        if (!legado.podeImportar()) return 0
        return (legado.listarProdutos() as? Resultado.Sucesso)?.valor?.size ?: 0
    }

    // Diz se a loja ainda não tem produto nenhum. Se a leitura falhar, não oferece.
    suspend fun lojaVazia(lojaId: String): Boolean =
        (destino.idsDeProdutos(lojaId) as? Resultado.Sucesso)?.valor?.isEmpty() == true

    // Devolve quantos produtos foram importados. Rodar de novo não duplica.
    suspend operator fun invoke(lojaId: String, autor: Autor): Resultado<Int> {
        val antigos = when (val r = legado.listarProdutos()) {
            is Resultado.Sucesso -> r.valor
            is Resultado.Falha -> return r
        }
        val existentes = when (val r = destino.idsDeProdutos(lojaId)) {
            is Resultado.Sucesso -> r.valor
            is Resultado.Falha -> return r
        }
        val categorias = when (val r = destino.categorias(lojaId)) {
            is Resultado.Sucesso -> r.valor
            is Resultado.Falha -> return r
        }

        val novos = antigos.filterNot { idNaNuvem(it) in existentes }
        // "Papelaria" e "papelaria" viram uma categoria só.
        val faltando = novos.map { it.categoria.trim() }
            .distinctBy(::normalizar)
            .filter { it.isNotEmpty() && normalizar(it) !in categorias }
        val todas = categorias + destino.criarCategorias(lojaId, faltando)

        novos.map { converter(it, todas[normalizar(it.categoria)].orEmpty()) }
            .chunked(PRODUTOS_POR_LOTE)
            .forEach { destino.gravarProdutos(lojaId, autor, it) }
        legado.marcarImportacaoConcluida()
        return Resultado.Sucesso(novos.size)
    }

    // Id fixo: importar duas vezes cai no mesmo documento.
    private fun idNaNuvem(produto: ProdutoLegado) = "legado-${produto.id}"

    // Converte o custo para centavos e mantém o resto.
    private fun converter(produto: ProdutoLegado, categoriaId: String) = ProdutoImportado(
        id = idNaNuvem(produto),
        nome = produto.nome,
        categoriaId = categoriaId,
        precoCustoCentavos = BigDecimal(produto.precoCusto)
            .setScale(2, RoundingMode.HALF_UP)
            .movePointRight(2)
            .toLong(),
        quantidade = produto.quantidade,
        quantidadeMinima = produto.quantidadeMinima,
    )
}
