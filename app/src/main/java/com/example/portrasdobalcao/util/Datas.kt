package com.example.portrasdobalcao.util

import java.text.DateFormat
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

// Data e hora de um acontecimento, no fuso do aparelho.
fun formatarDataHora(millis: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(millis))
