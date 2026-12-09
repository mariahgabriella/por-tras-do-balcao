package com.kaigang.balcao.domain.repository

import androidx.compose.material.icons.automirrored.outlined.List
import com.kaigang.balcao.domain.model.Autor
import com.kaigang.balcao.domain.model.Movimento
import com.kaigang.balcao.domain.model.PedidoCompra
import com.kaigang.balcao.domain.model.StatusPedido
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
