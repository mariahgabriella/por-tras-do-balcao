package com.example.portrasdobalcao.domain.usecase

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.domain.model.Periodo
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.model.RegistroMovimento
import com.example.portrasdobalcao.domain.model.TipoMovimento
import com.example.portrasdobalcao.domain.model.Venda
import java.util.Calendar
import java.util.TimeZone

/*
 * O que faz: calcula todos os números dos relatórios a partir de listas.
 * Por que existe: toda conta do app passa por aqui, sem Firebase e sem Android.
 * O que quebra se sumir: o Relatório e as telas de análise ficam sem números.
 */

private const val MILIS_POR_DIA = 24L * 60 * 60 * 1000

// Lucro bruto e margem de um conjunto de vendas.
data class ResumoVendas(
    val receitaCentavos: Long,
    val custoCentavos: Long,
) {
    val lucroCentavos: Long get() = receitaCentavos - custoCentavos

    // Em porcentagem; vazia quando não houve receita.
    val margem: Double?
        get() = if (receitaCentavos == 0L) null else lucroCentavos * 100.0 / receitaCentavos
}

data class ResultadoCategoria(
    val categoriaId: String,
    val investidoCentavos: Long,
    val receitaCentavos: Long,
    val lucroCentavos: Long,
)

data class ReceitaDoDia(val dia: Long, val receitaCentavos: Long)

enum class ClasseAbc { A, B, C }

data class LinhaAbc(
    val produtoId: String,
    val nome: String,
    val receitaCentavos: Long,
    // Receita acumulada até este produto, em porcentagem.
    val acumulado: Double,
    val classe: ClasseAbc,
)

data class LinhaGiro(
    val produto: Produto,
    val vendido: Int,
    val estoqueMedio: Double,
    // Vazio quando não houve estoque no período.
    val giro: Double?,
)

// Só entram produtos ativos que não agrupam variações.
private fun comEstoque(produtos: List<Produto>) = semAgrupadores(produtos.filter { it.ativo })

fun totalInvestido(produtos: List<Produto>): Long =
    comEstoque(produtos).sumOf { it.valorInvestidoCentavos }

fun resumirVendas(vendas: List<Venda>) = ResumoVendas(
    receitaCentavos = vendas.sumOf { it.totalCentavos },
    custoCentavos = vendas.sumOf { it.custoTotalCentavos },
)

// Lucro de uma unidade; nulo sem preço de venda.
fun lucroUnitario(produto: Produto): Long? =
    produto.precoVendaCentavos?.let { it - produto.precoCustoCentavos }

// Margem de uma unidade em porcentagem; nula sem preço de venda ou com preço zero.
fun margemUnitaria(produto: Produto): Double? {
    val venda = produto.precoVendaCentavos?.takeIf { it > 0 } ?: return null
    return (venda - produto.precoCustoCentavos) * 100.0 / venda
}

// Investido, receita e lucro de cada categoria. Produtos arquivados contam na receita.
fun relatorioPorCategoria(produtos: List<Produto>, vendas: List<Venda>): List<ResultadoCategoria> {
    val categoriaDe = produtos.associate { it.id to it.categoriaId }
    val investido = comEstoque(produtos)
        .groupBy { it.categoriaId }
        .mapValues { (_, itens) -> itens.sumOf { it.valorInvestidoCentavos } }
    val vendidos = vendas.flatMap { it.itens }.groupBy { categoriaDe[it.produtoId].orEmpty() }
    return (investido.keys + vendidos.keys).map { categoria ->
        val itens = vendidos[categoria].orEmpty()
        val receita = itens.sumOf { it.totalCentavos }
        ResultadoCategoria(
            categoriaId = categoria,
            investidoCentavos = investido[categoria] ?: 0,
            receitaCentavos = receita,
            lucroCentavos = receita - itens.sumOf { it.custoTotalCentavos },
        )
    }.sortedByDescending { it.investidoCentavos }
}

// Um valor por dia do período, inclusive os dias sem venda.
fun receitaPorDia(
    vendas: List<Venda>,
    periodo: Periodo,
    agora: Long = System.currentTimeMillis(),
    fuso: TimeZone = TimeZone.getDefault(),
): List<ReceitaDoDia> {
    fun inicioDoDia(millis: Long): Calendar = Calendar.getInstance(fuso).apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    val porDia = vendas
        .groupBy { inicioDoDia(it.criadoEm).timeInMillis }
        .mapValues { (_, doDia) -> doDia.sumOf { it.totalCentavos } }
    // Sem início ou fim escolhido, usa a primeira venda e o momento atual.
    val primeiro = periodo.inicio ?: porDia.keys.minOrNull() ?: return emptyList()
    val fim = periodo.fim ?: (agora + 1)
    val dia = inicioDoDia(primeiro)
    val dias = mutableListOf<ReceitaDoDia>()
    while (dia.timeInMillis < fim) {
        dias += ReceitaDoDia(dia.timeInMillis, porDia[dia.timeInMillis] ?: 0)
        dia.add(Calendar.DAY_OF_MONTH, 1)
    }
    return dias
}

// A até 80% da receita acumulada, B até 95%, C o resto.
fun curvaAbc(vendas: List<Venda>): List<LinhaAbc> {
    val porProduto = vendas.flatMap { it.itens }
        .groupBy { it.produtoId }
        .map { (id, itens) -> Triple(id, itens.last().nome, itens.sumOf { it.totalCentavos }) }
        .filter { it.third > 0 }
        .sortedByDescending { it.third }
    val total = porProduto.sumOf { it.third }
    var acumulado = 0L
    return porProduto.map { (id, nome, receita) ->
        acumulado += receita
        // Comparação com inteiros, para 80% exatos não caírem na classe errada.
        val classe = when {
            acumulado * 100 <= total * 80 -> ClasseAbc.A
            acumulado * 100 <= total * 95 -> ClasseAbc.B
            else -> ClasseAbc.C
        }
        LinhaAbc(id, nome, receita, acumulado * 100.0 / total, classe)
    }
}

// Vendido no período dividido pelo estoque médio. "movimentos" vai do início do período até agora.
fun calcularGiro(
    produtos: List<Produto>,
    movimentos: List<RegistroMovimento>,
    periodo: Periodo,
): List<LinhaGiro> {
    val porProduto = movimentos.groupBy { it.produtoId }
    return comEstoque(produtos).map { produto ->
        val desdeOInicio = porProduto[produto.id].orEmpty()
        val (noPeriodo, depois) = desdeOInicio.partition { periodo.fim == null || it.criadoEm < periodo.fim }
        // Volta no tempo a partir do saldo de hoje.
        val saldoFim = produto.quantidadeTotal - depois.sumOf { it.delta }
        val saldoInicio = saldoFim - noPeriodo.sumOf { it.delta }
        val vendido = -noPeriodo.filter { it.tipo == TipoMovimento.VENDA }.sumOf { it.delta }
        val medio = (saldoInicio + saldoFim) / 2.0
        LinhaGiro(produto, vendido, medio, if (medio > 0) vendido / medio else null)
    }.sortedByDescending { it.giro ?: -1.0 }
}

// Começo da janela usada para saber quem está parado.
fun inicioDaJanelaParada(diasParado: Int, agora: Long): Long = agora - diasParado * MILIS_POR_DIA

// Com saldo, criado há mais de "diasParado" dias e sem saída nem venda nesse intervalo.
fun produtosParados(
    produtos: List<Produto>,
    movimentos: List<RegistroMovimento>,
    diasParado: Int,
    agora: Long = System.currentTimeMillis(),
): List<Produto> {
    val limite = inicioDaJanelaParada(diasParado, agora)
    val comSaida = movimentos
        .filter { it.criadoEm >= limite }
        .filter { it.tipo == TipoMovimento.SAIDA || it.tipo == TipoMovimento.VENDA }
        .map { it.produtoId }
        .toSet()
    return comEstoque(produtos)
        .filter { it.quantidadeTotal > 0 && it.criadoEm < limite && it.id !in comSaida }
        .sortedByDescending { it.valorInvestidoCentavos }
}
