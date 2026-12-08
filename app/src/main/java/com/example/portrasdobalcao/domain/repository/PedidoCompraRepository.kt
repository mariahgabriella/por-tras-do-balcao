package com.example.portrasdobalcao.domain.repository

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.Movimento
import com.example.portrasdobalcao.domain.model.PedidoCompra
import com.example.portrasdobalcao.domain.model.StatusPedido
import kotlinx.coroutines.flow.Flow

/*
 * O que faz: descreve como o app lê e grava pedidos de compra.
 * Por que existe: telas e regras não conhecem o Firestore.
 * O que quebra se sumir: os pedidos não são salvos.
 */
interface PedidoCompraRepository {
    // Mais recentes primeiro.
    fun observarTodos(lojaId: String): Flow<List<PedidoCompra>>

    // Id vazio cria um novo. Devolve o id.
    fun salvar(lojaId: String, pedido: PedidoCompra): String

    fun mudarStatus(lojaId: String, id: String, status: StatusPedido)

    // Entradas, custos novos e fechamento do pedido em um único lote.
    fun receber(
        lojaId: String,
        autor: Autor,
        id: String,
        numeroNota: String,
        entradas: List<Movimento>,
        novosCustos: Map<String, Long>,
    )
}
