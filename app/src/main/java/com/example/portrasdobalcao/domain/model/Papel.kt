package com.example.portrasdobalcao.domain.model

/*
 * O que faz: lista os papéis de um membro da loja.
 * Por que existe: as permissões do app e das regras do servidor dependem do papel.
 * O que quebra se sumir: ninguém sabe o que cada pessoa pode fazer.
 */
enum class Papel {
    DONO, GERENTE, FUNCIONARIO;

    companion object {
        // Lê o texto salvo no banco; devolve null se for desconhecido.
        fun de(texto: String?): Papel? = entries.firstOrNull { it.name == texto }
    }
}
