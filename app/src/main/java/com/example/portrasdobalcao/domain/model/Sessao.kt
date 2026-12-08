package com.example.portrasdobalcao.domain.model

/*
 * O que faz: descreve quem está usando o app e em que situação.
 * Por que existe: a navegação e as telas decidem o que mostrar a partir daqui.
 * O que quebra se sumir: o app não sabe se deve mostrar login, criação de loja ou a loja.
 */
data class UsuarioAuth(
    val uid: String,
    val nome: String,
    val email: String,
    val fotoUrl: String?,
)

sealed interface EstadoSessao {
    data object Carregando : EstadoSessao
    data object Deslogado : EstadoSessao
    // Não deu para ler a sessão (rede ou servidor). Diferente de SemLoja: a pessoa pode ter loja.
    data class Erro(val uid: String) : EstadoSessao
    data class SemLoja(val uid: String) : EstadoSessao
    data class ComLoja(val uid: String, val lojaId: String, val papel: Papel) : EstadoSessao
}
