package com.example.portrasdobalcao.data.arquivos

import androidx.compose.material.icons.automirrored.outlined.List
import java.util.TimeZone
import com.example.portrasdobalcao.domain.model.Local
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.model.RegistroMovimento
import com.example.portrasdobalcao.domain.model.Venda
import com.example.portrasdobalcao.domain.usecase.ResumoVendas
import com.example.portrasdobalcao.util.centavosParaTexto
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Nomes das colunas de produtos. A importação lê os mesmos nomes.
object ColunaProduto {
    const val SKU = "sku"
    const val CODIGO = "codigo_barras"
    const val NOME = "nome"
    const val CATEGORIA = "categoria"
    const val UNIDADE = "unidade"
    const val CUSTO = "custo"
    const val VENDA = "preco_venda"
    const val QUANTIDADE = "quantidade"
    const val MINIMO = "minimo"

    val todas = listOf(SKU, CODIGO, NOME, CATEGORIA, UNIDADE, CUSTO, VENDA, QUANTIDADE, MINIMO)
}

/*
 * O que faz: transforma produtos, movimentos, vendas e o relatório em CSV.
 * Por que existe: o dono leva os dados para uma planilha.
 * O que quebra se sumir: a exportação em CSV deixa de existir.
 */
object CsvExportador {

    private fun dataHora(millis: Long) =
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.ROOT).format(Date(millis))

    private fun data(millis: Long) = SimpleDateFormat("dd/MM/yyyy", Locale.ROOT)
        // A validade foi escolhida no calendário, em UTC.
        .apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }
        .format(Date(millis))

    fun produtos(produtos: List<Produto>, categorias: Map<String, String>): String = montarCsv(
        ColunaProduto.todas,
        produtos.map { p ->
            listOf(
                textoSeguro(p.sku),
                textoSeguro(p.codigoBarras),
                textoSeguro(p.nome),
                textoSeguro(categorias[p.categoriaId].orEmpty()),
                p.unidade.name,
                centavosParaTexto(p.precoCustoCentavos),
                p.precoVendaCentavos?.let(::centavosParaTexto).orEmpty(),
                p.quantidadeTotal.toString(),
                p.quantidadeMinima.toString(),
            )
        },
    )

    fun movimentos(movimentos: List<RegistroMovimento>, locais: List<Local>): String {
        val nomes = locais.associate { it.id to it.nome }
        fun local(id: String?) = textoSeguro(nomes[id].orEmpty())
        return montarCsv(
            listOf(
                "data_hora", "produto", "tipo", "variacao", "quantidade",
                "origem", "destino", "lote", "validade", "usuario",
            ),
            movimentos.map { m ->
                listOf(
                    dataHora(m.criadoEm),
                    textoSeguro(m.produtoNome),
                    m.tipo.name,
                    // Número com sinal, não é texto digitado.
                    m.delta.toString(),
                    m.quantidade.toString(),
                    local(m.localOrigemId),
                    local(m.localDestinoId),
                    textoSeguro(m.lote.orEmpty()),
                    m.validade?.let(::data).orEmpty(),
                    textoSeguro(m.usuarioNome),
                )
            },
        )
    }

    // Uma linha por item vendido.
    fun vendas(vendas: List<Venda>, vendedores: Map<String, String>): String = montarCsv(
        listOf("data_hora", "venda", "produto", "quantidade", "preco_unitario", "custo_unitario", "total", "vendedor"),
        vendas.flatMap { venda ->
            venda.itens.map { item ->
                listOf(
                    dataHora(venda.criadoEm),
                    venda.id,
                    textoSeguro(item.nome),
                    item.quantidade.toString(),
                    centavosParaTexto(item.precoUnitarioCentavos),
                    centavosParaTexto(item.custoUnitarioCentavos),
                    centavosParaTexto(item.totalCentavos),
                    textoSeguro(vendedores[venda.uid].orEmpty()),
                )
            }
        },
    )

    fun relatorio(investidoCentavos: Long, resumo: ResumoVendas): String = montarCsv(
        listOf("indicador", "valor"),
        listOf(
            listOf("total_investido", centavosParaTexto(investidoCentavos)),
            listOf("receita", centavosParaTexto(resumo.receitaCentavos)),
            listOf("custo_das_vendas", centavosParaTexto(resumo.custoCentavos)),
            listOf("lucro_bruto", centavosParaTexto(resumo.lucroCentavos)),
            listOf("margem_percentual", resumo.margem?.let { String.format(Locale.ROOT, "%.1f", it) }
                ?.replace('.', ',').orEmpty()),
        ),
    )
}
