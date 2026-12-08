package com.example.portrasdobalcao.domain.repository

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.domain.model.Local
import kotlinx.coroutines.flow.Flow

/*
 * O que faz: descreve como o app lê e grava os locais de estoque.
 * Por que existe: telas e regras não conhecem o Firestore.
 * O que quebra se sumir: não há locais para movimentar.
 */
interface LocalRepository {
    // O local padrão vem primeiro; os outros em ordem alfabética.
    fun observar(lojaId: String): Flow<List<Local>>

    fun criar(lojaId: String, nome: String)

    fun renomear(lojaId: String, id: String, nome: String)

    fun remover(lojaId: String, id: String)
}
