package com.example.portrasdobalcao.util

import java.text.Normalizer

/*
 * O que faz: deixa um texto em minúsculas, sem acento e sem espaços nas pontas.
 * Por que existe: busca, ordenação e nomes únicos precisam comparar do mesmo jeito.
 * O que quebra se sumir: a busca passa a diferenciar "Café" de "cafe".
 */
private val marcasDeAcento = Regex("\\p{Mn}+")

// Usado em toda comparação de texto do app.
fun normalizar(s: String): String =
    Normalizer.normalize(s, Normalizer.Form.NFD)
        .replace(marcasDeAcento, "")
        .lowercase()
        .trim()
