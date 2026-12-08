package com.example.portrasdobalcao.util

import java.util.Calendar
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date
import java.util.TimeZone

/*
 * O que faz: mostra datas no formato do idioma do aparelho.
 * Por que existe: histórico, validade e pedidos mostram datas do mesmo jeito.
 * O que quebra se sumir: nenhuma data aparece.
 */

// Data sem hora. O seletor de data devolve meia-noite em UTC, então a leitura também é em UTC.
fun formatarData(millis: Long): String =
    DateFormat.getDateInstance(DateFormat.SHORT)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
        .format(Date(millis))

// Dia e mês na ordem do idioma do aparelho; usado no eixo dos gráficos.
fun formatarDia(millis: Long): String {
    val padrao = android.text.format.DateFormat.getBestDateTimePattern(Locale.getDefault(), "ddMM")
    return SimpleDateFormat(padrao, Locale.getDefault()).format(Date(millis))
}

// Data e hora de um acontecimento, no fuso do aparelho.
fun formatarDataHora(millis: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(millis))

// Só a hora de um acontecimento, no fuso do aparelho; o dia vem no cabeçalho do grupo.
fun formatarHora(millis: Long): String =
    DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(millis))

// Meia-noite do dia do acontecimento, no fuso do aparelho; serve de chave para agrupar por dia.
fun inicioDoDia(millis: Long): Long =
    java.util.Calendar.getInstance().apply {
        timeInMillis = millis
        set(java.util.Calendar.HOUR_OF_DAY, 0)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
    }.timeInMillis

// Data sem hora de um acontecimento, no fuso do aparelho.
fun formatarDataLocal(millis: Long): String =
    DateFormat.getDateInstance(DateFormat.SHORT).format(Date(millis))
