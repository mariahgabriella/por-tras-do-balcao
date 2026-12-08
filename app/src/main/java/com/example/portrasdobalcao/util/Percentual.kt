package com.example.portrasdobalcao.util

import java.text.NumberFormat

/*
 * O que faz: mostra porcentagens com uma casa decimal.
 * Por que existe: custo e relatórios mostram variação e margem.
 * O que quebra se sumir: as porcentagens não aparecem.
 */
fun formatarPercentual(valor: Double): String =
    NumberFormat.getPercentInstance().apply { maximumFractionDigits = 1 }.format(valor / 100)

// Com o sinal na frente, para mostrar se subiu.
fun formatarVariacao(valor: Double): String =
    if (valor > 0) "+${formatarPercentual(valor)}" else formatarPercentual(valor)

// Número com no máximo duas casas, no formato do aparelho.
fun formatarDecimal(valor: Double): String =
    NumberFormat.getNumberInstance().apply { maximumFractionDigits = 2 }.format(valor)
