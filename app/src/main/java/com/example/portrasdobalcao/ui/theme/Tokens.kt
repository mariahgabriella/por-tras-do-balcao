// O que faz: guarda os espaços, raios, elevações e as cores de status do app.
// Por que existe: tela nenhuma deve ter número ou cor solta; tudo vem daqui.
// O que quebra se sumir: os componentes e as telas deixam de compilar.

package com.example.portrasdobalcao.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ── espaços (grade de 8 dp) ──
object Espaco {
    // Só dentro de selos pequenos.
    val Minimo: Dp = 4.dp
    val Pequeno: Dp = 8.dp
    val Medio: Dp = 16.dp
    val Grande: Dp = 24.dp
    val MuitoGrande: Dp = 32.dp
    // Alvo de toque mínimo.
    val AlvoDeToque: Dp = 48.dp
}

// ── raios ──
object Raio {
    val Pequeno: Dp = 8.dp
    val Medio: Dp = 16.dp
}

// ── elevação ──
object Elevacao {
    val Nenhuma: Dp = 0.dp
    val Alta: Dp = 2.dp
}

// Um par de cores para um status: fundo e o texto que combina com ele.
@Immutable
class CorDeStatus(val cor: Color, val container: Color, val sobreContainer: Color)

// As três cores com significado do app.
@Immutable
class CoresDeStatus(val sucesso: CorDeStatus, val atencao: CorDeStatus, val perigo: CorDeStatus)

internal val StatusClaro = CoresDeStatus(
    sucesso = CorDeStatus(SucessoClaro, SucessoContainerClaro, SobreSucessoContainerClaro),
    atencao = CorDeStatus(AtencaoClaro, AtencaoContainerClaro, SobreAtencaoContainerClaro),
    perigo = CorDeStatus(PerigoClaro, PerigoContainerClaro, SobrePerigoContainerClaro),
)

internal val StatusEscuro = CoresDeStatus(
    sucesso = CorDeStatus(SucessoEscuro, SucessoContainerEscuro, SobreSucessoContainerEscuro),
    atencao = CorDeStatus(AtencaoEscuro, AtencaoContainerEscuro, SobreAtencaoContainerEscuro),
    perigo = CorDeStatus(PerigoEscuro, PerigoContainerEscuro, SobrePerigoContainerEscuro),
)

internal val LocalCoresDeStatus = staticCompositionLocalOf { StatusClaro }

// Atalho: MaterialTheme.status.atencao
val MaterialTheme.status: CoresDeStatus
    @Composable @ReadOnlyComposable get() = LocalCoresDeStatus.current

// Entrega as cores de status para o tema.
@Composable
internal fun ProvedorDeStatus(escuro: Boolean, conteudo: @Composable () -> Unit) {
    CompositionLocalProvider(LocalCoresDeStatus provides if (escuro) StatusEscuro else StatusClaro, conteudo)
}
