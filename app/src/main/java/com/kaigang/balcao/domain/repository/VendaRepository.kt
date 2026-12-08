package com.kaigang.balcao.domain.repository

import androidx.compose.material.icons.automirrored.outlined.List
import com.kaigang.balcao.domain.model.Autor
import com.kaigang.balcao.domain.model.Movimento
import com.kaigang.balcao.domain.model.Periodo
import com.kaigang.balcao.domain.model.Venda
import kotlinx.coroutines.flow.Flow

/*
 * O que faz: descreve como o app grava e lê vendas.
 * Por que existe: telas e regras não conhecem o Firestore.
 * O que quebra se sumir: nenhuma venda é salva.
 */
interface VendaRepository {
    // O id é criado antes, para as movimentações apontarem para a venda.
    fun novoId(lojaId: String): String

    // A venda e todos os movimentos vão em um único lote.
    fun finalizar(lojaId: String, autor: Autor, venda: Venda, movimentos: List<Movimento>)

    // Mais recentes primeiro.
    fun observarRecentes(lojaId: String, limite: Int): Flow<List<Venda>>

    fun observarDoPeriodo(lojaId: String, periodo: Periodo): Flow<List<Venda>>
}
