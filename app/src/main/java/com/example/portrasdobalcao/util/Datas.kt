package com.example.portrasdobalcao.util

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

// Data sem hora de um acontecimento, no fuso do aparelho.
fun formatarDataLocal(millis: Long): String =
    DateFormat.getDateInstance(DateFormat.SHORT).format(Date(millis))

// Data e hora de um acontecimento, no fuso do aparelho.
fun formatarDataHora(millis: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(millis))
