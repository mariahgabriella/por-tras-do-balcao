package com.kaigang.balcao.domain.repository

import androidx.compose.material.icons.automirrored.outlined.List
import com.kaigang.balcao.domain.model.FiltroMovimentos
import com.kaigang.balcao.domain.Resultado
import com.kaigang.balcao.domain.model.Autor
import com.kaigang.balcao.domain.model.Movimento
import com.kaigang.balcao.domain.model.PaginaMovimentos
import com.kaigang.balcao.domain.model.RegistroMovimento
import com.kaigang.balcao.domain.model.TipoMovimento
import kotlinx.coroutines.flow.Flow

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

    // Movimentos a partir de uma data. Sem tipos informados, vêm todos.
    fun observarDesde(
        lojaId: String,
        inicio: Long,
        tipos: List<TipoMovimento> = emptyList(),
    ): Flow<List<RegistroMovimento>>
}
