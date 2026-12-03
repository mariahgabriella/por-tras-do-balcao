package com.example.portrasdobalcao.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// Esquema escuro da marca: fundo ameixa, texto creme e destaques amarelos.
internal val DarkColorScheme = darkColorScheme(
    primary = BalcaoYellow,
    onPrimary = BalcaoPlum,
    primaryContainer = BalcaoDarkSurface,
    onPrimaryContainer = BalcaoCream,
    secondary = BalcaoCream,
    onSecondary = BalcaoPlum,
    secondaryContainer = BalcaoDarkSurface,
    onSecondaryContainer = BalcaoCream,
    tertiary = BalcaoYellow,
    onTertiary = BalcaoPlum,
    tertiaryContainer = BalcaoDarkSurface,
    onTertiaryContainer = BalcaoYellow,
    background = BalcaoPlum,
    onBackground = BalcaoCream,
    surface = BalcaoPlum,
    onSurface = BalcaoCream,
    surfaceVariant = BalcaoDarkSurface,
    onSurfaceVariant = BalcaoDarkMutedText,
    outline = BalcaoDarkBorder,
    outlineVariant = BalcaoDarkOutline,
    error = PerigoEscuro,
    onError = Color(0xFF690005),
    errorContainer = PerigoContainerEscuro,
    onErrorContainer = SobrePerigoContainerEscuro,
    surfaceContainerLowest = BalcaoPlum,
    surfaceContainerLow = BalcaoPlum,
    surfaceContainer = BalcaoDarkSurface,
    surfaceContainerHigh = BalcaoDarkSurface,
    surfaceContainerHighest = BalcaoDarkSurfaceHigh,
)

// Esquema claro da marca: fundo creme, texto ameixa e destaques amarelos.
internal val LightColorScheme = lightColorScheme(
    primary = BalcaoPlum,
    onPrimary = BalcaoCream,
    primaryContainer = BalcaoYellow,
    onPrimaryContainer = BalcaoPlum,
    secondary = BalcaoYellow,
    onSecondary = BalcaoPlum,
    secondaryContainer = BalcaoLightSurface,
    onSecondaryContainer = BalcaoPlum,
    tertiary = BalcaoYellow,
    onTertiary = BalcaoPlum,
    tertiaryContainer = BalcaoYellow,
    onTertiaryContainer = BalcaoPlum,
    background = BalcaoCream,
    onBackground = BalcaoPlum,
    surface = BalcaoCream,
    onSurface = BalcaoPlum,
    surfaceVariant = BalcaoLightSurface,
    onSurfaceVariant = BalcaoMutedText,
    outline = BalcaoLightBorder,
    outlineVariant = BalcaoLightOutline,
    error = PerigoClaro,
    onError = Color.White,
    errorContainer = PerigoContainerClaro,
    onErrorContainer = SobrePerigoContainerClaro,
    surfaceContainerLowest = BalcaoCream,
    surfaceContainerLow = BalcaoCream,
    surfaceContainer = BalcaoLightSurface,
    surfaceContainerHigh = BalcaoLightSurface,
    surfaceContainerHighest = BalcaoLightSurfaceHigh,
)

// Tema do app. dynamicColor fica desligado por padrão para que as cores do papel de parede
// não substituam a identidade visual. Ele só deve ser ligado em testes ou comparações.
@Composable
fun PorTrasDoBalcaoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    ProvedorDeStatus(escuro = darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
