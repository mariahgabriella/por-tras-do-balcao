// O que faz: define os 4 estados possíveis da tela principal.
// Por que existe: evita tela em branco quando carregar() falha ou demora.
// O que quebra se sumir: a tela volta a decidir o estado com booleans soltos, sem checagem do compilador.

package com.example.portrasdobalcao.ui

import androidx.annotation.StringRes
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.ErroApp
import java.io.IOException

sealed interface UiState<out T> {
    data object Carregando : UiState<Nothing>
    data object Vazio : UiState<Nothing>
    data class Erro(val erro: ErroApp) : UiState<Nothing>
    data class Sucesso<T>(val itens: T) : UiState<T>
}
