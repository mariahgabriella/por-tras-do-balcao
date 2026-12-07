package com.example.portrasdobalcao.domain

import androidx.annotation.StringRes

/*
 * O que faz: representa o resultado de uma operação (deu certo ou falhou) e os erros que o app conhece.
 * Por que existe: evita try/catch espalhado pela tela; quem chama é obrigado a tratar a falha.
 * O que quebra se sumir: os repositórios e o UiState deixam de compilar.
 */
sealed interface Resultado<out T> {
    data class Sucesso<T>(val valor: T) : Resultado<T>
    data class Falha(val erro: ErroApp) : Resultado<Nothing>
}

sealed interface ErroApp {
    data object SemPermissao : ErroApp
    data object SemConexao : ErroApp
    data object NaoEncontrado : ErroApp
    data class Validacao(@StringRes val mensagem: Int) : ErroApp
    data object Desconhecido : ErroApp

    // O usuário fechou a janela do Google: não é um erro para mostrar.
    data object Cancelado : ErroApp
}
