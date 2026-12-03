// O que faz: define os 4 estados possíveis de uma tela de lista e traduz um erro em texto.
// Por que existe: evita tela em branco quando carregar() falha ou demora.
// O que quebra se sumir: a tela volta a decidir o estado com booleans soltos, sem checagem do compilador.

package com.example.portrasdobalcao.ui

import androidx.annotation.StringRes
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.model.ProdutoItem
import java.io.IOException

sealed interface UiState {
    data object Carregando : UiState
    data object Vazio : UiState
    data class Erro(val erro: ErroApp) : UiState
    data class Sucesso(val itens: List<ProdutoItem>) : UiState
}

// Transforma uma exceção de leitura em um erro que a tela sabe mostrar.
fun erroDeLeitura(e: Throwable): ErroApp =
    if (e is IOException) ErroApp.SemConexao else ErroApp.Desconhecido

// Escolhe o texto de cada erro. Fica em um lugar só para todas as telas falarem igual.
@StringRes
fun ErroApp.mensagemRes(): Int = when (this) {
    ErroApp.SemPermissao -> R.string.comum_erro_sem_permissao
    ErroApp.SemConexao -> R.string.comum_erro_sem_conexao
    ErroApp.NaoEncontrado -> R.string.comum_erro_nao_encontrado
    is ErroApp.Validacao -> mensagem
    ErroApp.Desconhecido, ErroApp.Cancelado -> R.string.comum_erro_carregar
}
