package com.example.portrasdobalcao.domain.usecase

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.ID_LOCAL_PADRAO
import com.example.portrasdobalcao.domain.model.LinhaImportada
import com.example.portrasdobalcao.domain.model.ModoImportacao
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.model.ProdutoAtualizadoImportado
import com.example.portrasdobalcao.domain.model.ProdutoNovoImportado
import com.example.portrasdobalcao.domain.model.ResumoImportacao
import com.example.portrasdobalcao.domain.model.TipoMovimento
import com.example.portrasdobalcao.domain.model.Unidade
import com.example.portrasdobalcao.domain.repository.CategoriaRepository
import com.example.portrasdobalcao.domain.repository.ProdutoRepository
import com.example.portrasdobalcao.util.normalizar
import kotlinx.coroutines.flow.first

// Cada produto novo gera duas escritas (produto e histórico); 150 fica bem abaixo do limite de 500 por lote.
const val PRODUTOS_POR_LOTE_CSV = 150

/*
 * O que faz: grava as linhas válidas: cria os produtos novos e, se pedido, atualiza os existentes.
 * Por que existe: é a regra de correspondência da importação.
 * O que quebra se sumir: a prévia não vira produtos.
 */
class ImportarCsv(
    private val produtos: ProdutoRepository,
    private val categorias: CategoriaRepository,
    private val aplicarMovimento: AplicarMovimento,
) {
    suspend operator fun invoke(
        lojaId: String,
        autor: Autor,
        linhas: List<LinhaImportada>,
        modo: ModoImportacao,
    ): ResumoImportacao {
        val ativos = produtos.observarAtivos(lojaId).first()
        val porCodigo = ativos.filter { it.codigoBarras.isNotEmpty() }.associateBy { it.codigoBarras }
        val porSku = ativos.filter { it.sku.isNotEmpty() }.associateBy { normalizar(it.sku) }
        // O código de barras vale antes do SKU.
        val pares = linhas.map { it to (porCodigo[it.codigoBarras] ?: porSku[normalizar(it.sku)]) }
        val aGravar = pares.filter { (_, atual) -> atual == null || modo == ModoImportacao.NOVOS_E_ATUALIZAR }
        val idsDeCategoria = criarCategorias(lojaId, aGravar.map { it.first.categoria })

        val novos = mutableListOf<ProdutoNovoImportado>()
        val atualizados = mutableListOf<ProdutoAtualizadoImportado>()
        aGravar.forEach { (linha, atual) ->
            val categoriaId = idsDeCategoria[normalizar(linha.categoria)]
            if (atual == null) {
                novos += novo(lojaId, linha, categoriaId.orEmpty())
            } else {
                val produto = atualizar(atual, linha, categoriaId)
                atualizados += ProdutoAtualizadoImportado(
                    produto,
                    produto.precoCustoCentavos != atual.precoCustoCentavos,
                )
            }
        }
        novos.chunked(PRODUTOS_POR_LOTE_CSV)
            .forEach { produtos.gravarImportados(lojaId, autor, it, emptyList()) }
        atualizados.chunked(PRODUTOS_POR_LOTE_CSV)
            .forEach { produtos.gravarImportados(lojaId, autor, emptyList(), it) }
        return ResumoImportacao(novos.size, atualizados.size)
    }

    // Cria uma vez cada categoria que falta e devolve nome normalizado -> id.
    private suspend fun criarCategorias(lojaId: String, nomes: List<String>): Map<String, String> {
        val ids = categorias.observar(lojaId).first()
            .associate { it.nomeNormalizado to it.id }
            .toMutableMap()
        nomes.filter { it.isNotEmpty() }.distinctBy(::normalizar).forEach { nome ->
            if (normalizar(nome) !in ids) ids[normalizar(nome)] = categorias.criar(lojaId, nome)
        }
        return ids
    }

    private fun novo(lojaId: String, linha: LinhaImportada, categoriaId: String): ProdutoNovoImportado {
        val produto = Produto(
            id = produtos.novoId(lojaId),
            nome = linha.nome,
            sku = linha.sku,
            codigoBarras = linha.codigoBarras,
            categoriaId = categoriaId,
            unidade = linha.unidade ?: Unidade.UN,
            precoCustoCentavos = linha.precoCustoCentavos,
            precoVendaCentavos = linha.precoVendaCentavos,
            quantidadeMinima = linha.quantidadeMinima ?: 0,
        )
        // A quantidade vira uma entrada, para o histórico bater com o estoque.
        val entrada = aplicarMovimento.preparar(
            PedidoMovimento(
                produto = produto,
                tipo = TipoMovimento.ENTRADA,
                quantidade = linha.quantidade,
                localId = ID_LOCAL_PADRAO,
                custoUnitarioCentavos = linha.precoCustoCentavos,
            )
        )
        // Quantidade zero é recusada e fica sem entrada.
        return ProdutoNovoImportado(produto, (entrada as? Resultado.Sucesso)?.valor)
    }

    // O que veio vazio no arquivo continua como estava.
    private fun atualizar(atual: Produto, linha: LinhaImportada, categoriaId: String?) = atual.copy(
        nome = linha.nome,
        categoriaId = categoriaId ?: atual.categoriaId,
        unidade = linha.unidade ?: atual.unidade,
        precoCustoCentavos = linha.precoCustoCentavos,
        precoVendaCentavos = linha.precoVendaCentavos ?: atual.precoVendaCentavos,
        quantidadeMinima = linha.quantidadeMinima ?: atual.quantidadeMinima,
    )
}
