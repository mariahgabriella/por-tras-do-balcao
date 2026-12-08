package com.example.portrasdobalcao.util

import com.example.portrasdobalcao.R
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

/*
 * O que faz: formata e lê valores em dinheiro guardados em centavos.
 * Por que existe: dinheiro em Double acumula erro de arredondamento.
 * O que quebra se sumir: nenhum preço aparece nem é lido.
 */

// Mostra centavos em reais: 1250 vira "R$ 12,50".
fun formatarCentavos(c: Long): String =
    NumberFormat.getCurrencyInstance(Locale("pt", "BR")).format(BigDecimal.valueOf(c, 2))

// Lê um texto digitado e devolve centavos, ou null se não for um valor válido.
// Com vírgula, ela é o decimal ("1.234,56"). Só com pontos: se todos os grupos depois do
// primeiro têm 3 dígitos, são milhares ("1.000" = 1000); senão o último ponto é decimal ("12.50").
fun parseCentavos(texto: String): Long? {
    val limpo = texto.replace("R$", "").filterNot { it.isWhitespace() }
    if (limpo.none { it in '0'..'9' }) return null
    if (limpo.any { it !in '0'..'9' && it != ',' && it != '.' }) return null

    val soPontos = ',' !in limpo
    val grupos = limpo.split('.')
    val milhares = soPontos && grupos.size > 1 && grupos.drop(1).all { it.length == 3 }
    val separador = if (milhares) -1 else limpo.indexOfLast { it == ',' || it == '.' }
    val inteiro = (if (separador < 0) limpo else limpo.substring(0, separador)).filter { it in '0'..'9' }
    val decimal = if (separador < 0) "" else limpo.substring(separador + 1)
    if (decimal.length > 2 || decimal.any { it !in '0'..'9' }) return null

    return (inteiro + decimal.padEnd(2, '0')).toLongOrNull()
}

// Texto para um campo editável: 1250 vira "12,50".
fun centavosParaTexto(c: Long): String = BigDecimal.valueOf(c, 2).toPlainString().replace('.', ',')
