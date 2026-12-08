package com.example.portrasdobalcao.data.firebase

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.Inventario
import com.example.portrasdobalcao.domain.model.Movimento
import com.example.portrasdobalcao.domain.repository.InventarioRepository
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.map

private const val ABERTO = "ABERTO"
private const val CONCLUIDO = "CONCLUIDO"
private const val PRODUTOS_POR_LOTE = 200

/*
 * O que faz: lê e grava inventários no Firestore.
 * Por que existe: implementa o repositório de inventários.
 * O que quebra se sumir: a contagem não sobrevive a fechar o app.
 */
class FirestoreInventarioRepository(
    private val firestore: FirebaseFirestore,
    private val erros: MutableSharedFlow<ErroApp>,
) : InventarioRepository {

    private fun inventarios(lojaId: String) =
        firestore.collection("lojas").document(lojaId).collection("inventarios")

    override fun observarTodos(lojaId: String): Flow<List<Inventario>> =
        inventarios(lojaId)
            .orderBy("iniciadoEm", Query.Direction.DESCENDING)
            .comoFlow()
            .map { consulta -> consulta.documents.mapNotNull { it.paraInventario() } }

    override fun observar(lojaId: String, id: String): Flow<Inventario?> =
        inventarios(lojaId).document(id).comoFlow().map { it.paraInventario() }

    override fun criar(lojaId: String, localId: String): String {
        val referencia = inventarios(lojaId).document()
        firestore.batch()
            .set(
                referencia,
                mapOf(
                    "localId" to localId,
                    "status" to ABERTO,
                    "contagens" to emptyMap<String, Int>(),
                    "iniciadoEm" to FieldValue.serverTimestamp(),
                    "concluidoEm" to null,
                ),
            )
            .enviar(erros)
        return referencia.id
    }

    // Um campo por produto, para dois aparelhos não apagarem a contagem um do outro.
    override fun salvarContagens(lojaId: String, id: String, alteracoes: Map<String, Int?>) {
        if (alteracoes.isEmpty()) return
        val campos = alteracoes.entries.associate { (produtoId, quantidade) ->
            "contagens.$produtoId" to (quantidade ?: FieldValue.delete())
        }
        firestore.batch().update(inventarios(lojaId).document(id), campos).enviar(erros)
    }

    // Cada produto são duas escritas: 200 por lote fica abaixo do limite de 500.
    override fun concluir(lojaId: String, autor: Autor, id: String, ajustes: List<Movimento>) {
        val loja = firestore.collection("lojas").document(lojaId)
        val grupos = ajustes.chunked(PRODUTOS_POR_LOTE).ifEmpty { listOf(emptyList()) }
        grupos.forEachIndexed { indice, grupo ->
            val lote = firestore.batch()
            grupo.forEach { lote.adicionarMovimento(loja, autor, it) }
            // O inventário só é fechado junto com os últimos ajustes.
            if (indice == grupos.lastIndex) {
                lote.update(
                    inventarios(lojaId).document(id),
                    mapOf("status" to CONCLUIDO, "concluidoEm" to FieldValue.serverTimestamp()),
                )
            }
            lote.enviar(erros)
        }
    }

    private fun DocumentSnapshot.paraInventario(): Inventario? {
        if (!exists()) return null
        val estimativa = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
        val contagens = (get("contagens") as? Map<*, *>).orEmpty().entries.mapNotNull { (chave, valor) ->
            val quantidade = (valor as? Number)?.toInt() ?: return@mapNotNull null
            chave.toString() to quantidade
        }.toMap()
        return Inventario(
            id = id,
            localId = getString("localId").orEmpty(),
            aberto = getString("status") == ABERTO,
            contagens = contagens,
            iniciadoEm = getTimestamp("iniciadoEm", estimativa)?.toDate()?.time ?: 0,
        )
    }
}
