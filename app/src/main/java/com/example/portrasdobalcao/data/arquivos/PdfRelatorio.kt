package com.example.portrasdobalcao.data.arquivos

import androidx.compose.material.icons.automirrored.outlined.List
import android.content.Context
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.DadosPdfRelatorio
import com.example.portrasdobalcao.domain.model.PedidoCompra
import com.example.portrasdobalcao.domain.model.Periodo
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.util.formatarCentavos
import com.example.portrasdobalcao.util.formatarDataLocal
import com.example.portrasdobalcao.util.formatarPercentual
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/*
 * O que faz: monta os PDFs do app com o PdfDocument do Android.
 * Por que existe: o dono imprime ou manda o relatório sem biblioteca extra.
 * O que quebra se sumir: não há exportação em PDF.
 */
class PdfRelatorio(private val context: Context) {

    private fun texto(id: Int, vararg valores: Any) = context.getString(id, *valores)

    // Título, loja e data de geração, iguais nos três PDFs.
    private fun documento(titulo: String, loja: String) = PdfEscritor().apply {
        titulo(titulo)
        texto(loja)
        texto(texto(R.string.pdf_gerado_em, formatarDataLocal(System.currentTimeMillis())))
    }

    suspend fun relatorio(dados: DadosPdfRelatorio): ByteArray = withContext(Dispatchers.Default) {
        val pdf = documento(texto(R.string.pdf_relatorio_titulo), dados.loja)
        pdf.texto(periodo(dados.periodo))
        pdf.espaco()
        val resumo = dados.resumo
        listOf(
            R.string.relatorio_total_investido to formatarCentavos(dados.investidoCentavos),
            R.string.relatorio_receita to formatarCentavos(resumo.receitaCentavos),
            R.string.relatorio_custo_vendas to formatarCentavos(resumo.custoCentavos),
            R.string.relatorio_lucro to formatarCentavos(resumo.lucroCentavos),
            R.string.relatorio_margem to (resumo.margem?.let(::formatarPercentual) ?: "—"),
        ).forEach { (rotulo, valor) -> pdf.texto("${texto(rotulo)}: $valor") }

        pdf.subtitulo(texto(R.string.relatorio_por_categoria))
        pdf.tabela(
            listOf(
                texto(R.string.pdf_categoria),
                texto(R.string.pdf_investido),
                texto(R.string.relatorio_receita),
                texto(R.string.relatorio_lucro),
            ),
            dados.categorias.map { (nome, r) ->
                listOf(
                    nome.ifEmpty { texto(R.string.relatorio_sem_categoria) },
                    formatarCentavos(r.investidoCentavos),
                    formatarCentavos(r.receitaCentavos),
                    formatarCentavos(r.lucroCentavos),
                )
            },
        )

        pdf.subtitulo(texto(R.string.relatorio_por_valor))
        pdf.tabela(
            listOf(texto(R.string.pdf_produto), texto(R.string.pdf_quantidade), texto(R.string.pdf_investido)),
            dados.produtos.map {
                listOf(it.nome, "${it.quantidadeTotal} ${it.unidade.name}", formatarCentavos(it.valorInvestidoCentavos))
            },
        )
        pdf.finalizar()
    }

    // Estoque atual. Sem custo, porque a lista pode ser repassada.
    suspend fun listaDeProdutos(
        loja: String,
        produtos: List<Produto>,
        categorias: Map<String, String>,
    ): ByteArray = withContext(Dispatchers.Default) {
        val pdf = documento(texto(R.string.pdf_produtos_titulo), loja)
        pdf.espaco()
        pdf.tabela(
            listOf(
                texto(R.string.pdf_produto),
                texto(R.string.pdf_sku),
                texto(R.string.pdf_categoria),
                texto(R.string.pdf_quantidade),
            ),
            produtos.map {
                listOf(
                    it.nome,
                    it.sku,
                    categorias[it.categoriaId].orEmpty(),
                    "${it.quantidadeTotal} ${it.unidade.name}",
                )
            },
        )
        pdf.finalizar()
    }

    suspend fun pedido(loja: String, fornecedor: String, pedido: PedidoCompra): ByteArray =
        withContext(Dispatchers.Default) {
            val pdf = documento(texto(R.string.pedido_titulo), loja)
            pdf.texto(texto(R.string.pdf_fornecedor, fornecedor))
            pdf.espaco()
            pdf.tabela(
                listOf(
                    texto(R.string.pdf_produto),
                    texto(R.string.pdf_quantidade),
                    texto(R.string.pedido_custo),
                    texto(R.string.pdf_subtotal),
                ),
                pedido.itens.map {
                    listOf(
                        it.nome,
                        it.quantidade.toString(),
                        formatarCentavos(it.custoUnitarioCentavos),
                        formatarCentavos(it.quantidade * it.custoUnitarioCentavos),
                    )
                },
            )
            pdf.espaco()
            pdf.texto(texto(R.string.pedido_total, formatarCentavos(pedido.totalCentavos)))
            pdf.finalizar()
        }

    // O fim do período é exclusivo; sem fim, vale até agora.
    private fun periodo(periodo: Periodo): String {
        val fim = periodo.fim?.minus(1) ?: System.currentTimeMillis()
        val inicio = periodo.inicio ?: return texto(R.string.pdf_ate, formatarDataLocal(fim))
        return texto(R.string.pdf_periodo, formatarDataLocal(inicio), formatarDataLocal(fim))
    }
}
