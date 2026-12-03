package com.example.portrasdobalcao.domain.usecase

import com.example.portrasdobalcao.domain.model.EscolhaPeriodo
import com.example.portrasdobalcao.domain.model.OpcaoPeriodo
import com.example.portrasdobalcao.domain.model.Periodo
import java.util.Calendar
import java.util.TimeZone

/*
 * O que faz: transforma a opção escolhida em início e fim, no fuso do aparelho.
 * Por que existe: "hoje" e "mês atual" dependem de onde a loja está.
 * O que quebra se sumir: os filtros de data mostram o dia errado.
 */
fun calcularPeriodo(
    escolha: EscolhaPeriodo,
    agora: Long = System.currentTimeMillis(),
    fuso: TimeZone = TimeZone.getDefault(),
): Periodo {
    // Meia-noite de um dia, somando ou tirando dias.
    fun inicioDoDia(base: Calendar, somar: Int = 0): Long = (base.clone() as Calendar).apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        add(Calendar.DAY_OF_MONTH, somar)
    }.timeInMillis

    // O calendário devolve o dia em UTC; aqui ele vira o mesmo dia no fuso local.
    fun diaEscolhido(utc: Long): Calendar {
        val emUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utc }
        return Calendar.getInstance(fuso).apply {
            clear()
            set(emUtc.get(Calendar.YEAR), emUtc.get(Calendar.MONTH), emUtc.get(Calendar.DAY_OF_MONTH))
        }
    }

    val hoje = Calendar.getInstance(fuso).apply { timeInMillis = agora }
    val amanha = inicioDoDia(hoje, 1)
    return when (escolha.opcao) {
        OpcaoPeriodo.TUDO -> Periodo()
        OpcaoPeriodo.HOJE -> Periodo(inicioDoDia(hoje), amanha)
        // Conta o dia de hoje mais os anteriores.
        OpcaoPeriodo.SETE_DIAS -> Periodo(inicioDoDia(hoje, -6), amanha)
        OpcaoPeriodo.TRINTA_DIAS -> Periodo(inicioDoDia(hoje, -29), amanha)
        OpcaoPeriodo.MES_ATUAL -> {
            val primeiro = (hoje.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, 1) }
            Periodo(inicioDoDia(primeiro), amanha)
        }
        // A data final conta o dia inteiro.
        OpcaoPeriodo.PERSONALIZADO -> Periodo(
            inicio = escolha.de?.let { inicioDoDia(diaEscolhido(it)) },
            fim = escolha.ate?.let { inicioDoDia(diaEscolhido(it), 1) },
        )
    }
}
