package com.example.portrasdobalcao.data.firebase

import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.ItemPedido
import com.example.portrasdobalcao.domain.model.Movimento
import com.example.portrasdobalcao.domain.model.PedidoCompra
import com.example.portrasdobalcao.domain.model.StatusPedido
import com.example.portrasdobalcao.domain.repository.PedidoCompraRepository
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.map

/*
 * O que faz: lê e grava pedidos de compra no Firestore.
 * Por que existe: implementa o repositório de pedidos.
 * O que quebra se sumir: as compras não são salvas.
 */
class FirestorePedidoCompraRepository(
    private val firestore: FirebaseFirestore,
    private val erros: MutableSharedFlow<ErroApp>,
) : PedidoCompraRepository {

    private fun pedidos(lojaId: String) =
        firestore.collection("lojas").document(lojaId).collection("pedidosCompra")

    override fun observarTodos(lojaId: String): Flow<List<PedidoCompra>> =
        pedidos(lojaId)
            .orderBy("criadoEm", Query.Direction.DESCENDING)
            .comoFlow()
            .map { consulta -> consulta.documents.mapNotNull { it.paraPedido() } }

    override fun salvar(lojaId: String, pedido: PedidoCompra): String {
        val novo = pedido.id.isEmpty()
        val referencia = if (novo) pedidos(lojaId).document() else pedidos(lojaId).document(pedido.id)
        val campos = mutableMapOf<String, Any?>(
            "fornecedorId" to pedido.fornecedorId,
            "status" to pedido.status.name,
            "itens" to pedido.itens.map {
                mapOf(
                    "produtoId" to it.produtoId,
                    "nome" to it.nome,
                    "quantidade" to it.quantidade,
                    "custoUnitarioCentavos" to it.custoUnitarioCentavos,
                )
            },
        )
        val lote = firestore.batch()
        if (novo) {
            campos["numeroNota"] = ""
            campos["criadoEm"] = FieldValue.serverTimestamp()
            campos["recebidoEm"] = null
            lote.set(referencia, campos)
        } else {
            lote.update(referencia, campos)
        }
        lote.enviar(erros)
        return referencia.id
    }

    override fun mudarStatus(lojaId: String, id: String, status: StatusPedido) {
        firestore.batch().update(pedidos(lojaId).document(id), "status", status.name).enviar(erros)
    }

    // No máximo 4 escritas por item (movimento, saldo, custo e histórico de custo) mais 1 do pedido:
    // com 100 itens são 401, abaixo de 500.
    override fun receber(
        lojaId: String,
        autor: Autor,
        id: String,
        numeroNota: String,
        entradas: List<Movimento>,
        novosCustos: Map<String, Long>,
    ) {
        val loja = firestore.collection("lojas").document(lojaId)
        val lote = firestore.batch()
        entradas.forEach { lote.adicionarMovimento(loja, autor, it) }
        novosCustos.forEach { (produtoId, custo) ->
            val produto = loja.collection("produtos").document(produtoId)
            lote.update(
                produto,
                mapOf(
                    "precoCustoCentavos" to custo,
                    "atualizadoEm" to FieldValue.serverTimestamp(),
                    "atualizadoPor" to autor.uid,
                ),
            )
            lote.adicionarHistoricoCusto(produto, autor, custo)
        }
        lote.update(
            pedidos(lojaId).document(id),
            mapOf(
                "status" to StatusPedido.RECEBIDO.name,
                "numeroNota" to numeroNota,
                "recebidoEm" to FieldValue.serverTimestamp(),
            ),
        )
        lote.enviar(erros)
    }

    private fun DocumentSnapshot.paraPedido(): PedidoCompra? {
        val status = StatusPedido.entries.firstOrNull { it.name == getString("status") } ?: return null
        val itens = (get("itens") as? List<*>).orEmpty().mapNotNull { item ->
            val mapa = item as? Map<*, *> ?: return@mapNotNull null
            ItemPedido(
                produtoId = mapa["produtoId"] as? String ?: return@mapNotNull null,
                nome = mapa["nome"] as? String ?: "",
                quantidade = (mapa["quantidade"] as? Number)?.toInt() ?: 0,
                custoUnitarioCentavos = (mapa["custoUnitarioCentavos"] as? Number)?.toLong() ?: 0,
            )
        }
        val estimativa = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
        return PedidoCompra(
            id = id,
            fornecedorId = getString("fornecedorId").orEmpty(),
            status = status,
            itens = itens,
            numeroNota = getString("numeroNota").orEmpty(),
            criadoEm = getTimestamp("criadoEm", estimativa)?.toDate()?.time ?: 0,
        )
    }
}
