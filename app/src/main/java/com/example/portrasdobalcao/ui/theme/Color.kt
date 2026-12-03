package com.example.portrasdobalcao.ui.theme

import androidx.compose.ui.graphics.Color

// ════ ◆ CORES DA MARCA — ameixa, amarelo e creme ════
val BalcaoPlum = Color(0xFF412234)
val BalcaoYellow = Color(0xFFF0C808)
val BalcaoCream = Color(0xFFFFF1D0)

// ════ ◆ SUPERFÍCIES — sempre opacas, para nada aparecer através do card ════
// Amarelo a 14% sobre o creme, já misturado.
val BalcaoLightSurface = Color(0xFFFDEBB4)
val BalcaoLightSurfaceHigh = Color(0xFFFADFA0)
// Creme a 10% sobre a ameixa, já misturado.
val BalcaoDarkSurface = Color(0xFF543744)
val BalcaoDarkSurfaceHigh = Color(0xFF5E4050)

// ════ ◆ TEXTO SECUNDÁRIO E BORDAS — contraste calculado ════
val BalcaoMutedText = BalcaoPlum.copy(alpha = 0.78f)
val BalcaoDarkMutedText = BalcaoCream.copy(alpha = 0.78f)
// Divisor decorativo.
val BalcaoLightOutline = BalcaoPlum.copy(alpha = 0.18f)
val BalcaoDarkOutline = BalcaoCream.copy(alpha = 0.22f)
// Borda de card e de campo: 3:1 ou mais contra o fundo e contra o card.
val BalcaoLightBorder = Color(0xFF8C7A7A)
val BalcaoDarkBorder = Color(0xFFC8BBA6)

// ════ ◆ CORES COM SIGNIFICADO — só para status, nunca sozinhas ════
// Sucesso: verde.
val SucessoClaro = Color(0xFF1B6B2F)
val SucessoContainerClaro = Color(0xFFD5EFD6)
val SobreSucessoContainerClaro = Color(0xFF0F4A1E)
val SucessoEscuro = Color(0xFF8FDB9B)
val SucessoContainerEscuro = Color(0xFF1E5B2C)
val SobreSucessoContainerEscuro = Color(0xFFD5EFD6)

// Atenção: laranja queimado.
val AtencaoClaro = Color(0xFF8A4B00)
val AtencaoContainerClaro = Color(0xFFFFD99A)
val SobreAtencaoContainerClaro = Color(0xFF5C3300)
val AtencaoEscuro = Color(0xFFFFC857)
val AtencaoContainerEscuro = Color(0xFF6B4300)
val SobreAtencaoContainerEscuro = Color(0xFFFFE9B8)

// Perigo: vermelho.
val PerigoClaro = Color(0xFFB3261E)
val PerigoContainerClaro = Color(0xFFFFD9D4)
val SobrePerigoContainerClaro = Color(0xFF5C0F0A)
val PerigoEscuro = Color(0xFFFFB4AB)
val PerigoContainerEscuro = Color(0xFF93000A)
val SobrePerigoContainerEscuro = Color(0xFFFFDAD6)
