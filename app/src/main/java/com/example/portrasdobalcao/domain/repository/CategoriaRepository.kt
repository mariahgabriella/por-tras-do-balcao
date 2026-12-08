package com.example.portrasdobalcao.domain.repository

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.domain.model.Categoria
import kotlinx.coroutines.flow.Flow

/*
 * O que faz: descreve como o app lê e grava categorias.
 * Por que existe: telas e regras não conhecem o Firestore.
 * O que quebra se sumir: os produtos ficam sem nome de categoria.
 */
interface CategoriaRepository {
    // Categorias da loja em ordem alfabética.
    fun observar(lojaId: String): Flow<List<Categoria>>

    // Cria a categoria e devolve o id, sem esperar o servidor.
    suspend fun criar(lojaId: String, nome: String): String

    suspend fun renomear(lojaId: String, id: String, nome: String)

    suspend fun remover(lojaId: String, id: String)
}
