package com.example.portrasdobalcao.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

// Só cinco tamanhos no app inteiro: 28, 22, 18, 16 e 14 sp.
private fun estilo(tamanho: TextUnit, linha: TextUnit, peso: FontWeight) = TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = peso,
    fontSize = tamanho,
    lineHeight = linha,
    letterSpacing = 0.sp,
)

private val Grande = 28.sp
private val Titulo = 22.sp
private val Subtitulo = 18.sp
private val Corpo = 16.sp
private val Pequeno = 14.sp

val Typography = Typography(
    displayLarge = estilo(Grande, 36.sp, FontWeight.Bold),
    displayMedium = estilo(Grande, 36.sp, FontWeight.Bold),
    displaySmall = estilo(Grande, 36.sp, FontWeight.Bold),
    headlineLarge = estilo(Grande, 36.sp, FontWeight.Bold),
    headlineMedium = estilo(Grande, 36.sp, FontWeight.Bold),
    headlineSmall = estilo(Titulo, 28.sp, FontWeight.Bold),
    titleLarge = estilo(Titulo, 28.sp, FontWeight.SemiBold),
    titleMedium = estilo(Subtitulo, 24.sp, FontWeight.Medium),
    titleSmall = estilo(Corpo, 24.sp, FontWeight.Medium),
    bodyLarge = estilo(Corpo, 24.sp, FontWeight.Normal),
    bodyMedium = estilo(Pequeno, 20.sp, FontWeight.Normal),
    bodySmall = estilo(Pequeno, 20.sp, FontWeight.Normal),
    labelLarge = estilo(Pequeno, 20.sp, FontWeight.Medium),
    labelMedium = estilo(Pequeno, 20.sp, FontWeight.Medium),
    labelSmall = estilo(Pequeno, 20.sp, FontWeight.Medium),
)
