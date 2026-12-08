package com.example.portrasdobalcao.domain.repository

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.Inventario
import com.example.portrasdobalcao.domain.model.Movimento
import kotlinx.coroutines.flow.Flow

/*
 * O que faz: descreve como o app lê e grava inventários.
 * Por que existe: telas e regras não conhecem o Firestore.
 * O que quebra se sumir: o inventário não é salvo.
 */
interface InventarioRepository {
    // Mais recentes primeiro.
    fun observarTodos(lojaId: String): Flow<List<Inventario>>

    fun observar(lojaId: String, id: String): Flow<Inventario?>

    // Devolve o id do inventário aberto.
    fun criar(lojaId: String, localId: String): String

    // Grava só os produtos alterados; valor nulo apaga a contagem.
    fun salvarContagens(lojaId: String, id: String, alteracoes: Map<String, Int?>)

    // Grava os ajustes e marca como concluído.
    fun concluir(lojaId: String, autor: Autor, id: String, ajustes: List<Movimento>)
}
