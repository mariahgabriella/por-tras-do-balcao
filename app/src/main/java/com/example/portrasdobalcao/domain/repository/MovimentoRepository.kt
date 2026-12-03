package com.example.portrasdobalcao.domain.repository

import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.FiltroMovimentos
import com.example.portrasdobalcao.domain.model.Movimento
import com.example.portrasdobalcao.domain.model.PaginaMovimentos

/*
 * O que faz: descreve a gravação de movimentos de estoque.
 * Por que existe: o domínio valida; a camada de dados grava.
 * O que quebra se sumir: o AplicarMovimento não tem onde gravar.
 */
interface MovimentoRepository {
    // Grava a nova quantidade e o histórico na mesma escrita, sem esperar o servidor.
    suspend fun aplicar(lojaId: String, autor: Autor, movimentos: List<Movimento>): Resultado<Unit>

    // Mais recentes primeiro, 50 por página.
    suspend fun buscarPagina(lojaId: String, filtro: FiltroMovimentos, depoisDe: Any?): Resultado<PaginaMovimentos>
}
