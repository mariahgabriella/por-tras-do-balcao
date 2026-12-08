package com.example.portrasdobalcao.data.firebase

import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.Movimento
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.WriteBatch
import java.util.Date

/*
 * O que faz: coloca em um lote a mudança de quantidade e o registro dela.
 * Por que existe: é o único código do app que altera quantidadeTotal e estoquePorLocal.
 * O que quebra se sumir: nenhum movimento, venda ou recebimento é gravado.
 */

// Duas escritas por movimento. O increment funciona offline e não perde atualizações.
fun WriteBatch.adicionarMovimento(loja: DocumentReference, autor: Autor, movimento: Movimento) {
    val produto = loja.collection("produtos").document(movimento.produtoId)
    val atualizacao = mutableMapOf<String, Any>(
        "quantidadeTotal" to FieldValue.increment(movimento.delta.toLong()),
        "atualizadoEm" to FieldValue.serverTimestamp(),
        "atualizadoPor" to autor.uid,
    )
    movimento.deltasPorLocal.forEach { (localId, delta) ->
        atualizacao["estoquePorLocal.$localId"] = FieldValue.increment(delta.toLong())
    }
    update(produto, atualizacao)
    registrarMovimento(loja, autor, movimento)
}

// Só o registro do histórico, sem mexer no produto. Usado quando o produto nasce já com a quantidade.
fun WriteBatch.registrarMovimento(loja: DocumentReference, autor: Autor, movimento: Movimento) {
    set(loja.collection("movimentacoes").document(), movimento.paraDocumento(autor))
}

// Campos do documento em "movimentacoes".
private fun Movimento.paraDocumento(autor: Autor): Map<String, Any?> = mapOf(
    "produtoId" to produtoId,
    "produtoNome" to produtoNome,
    "tipo" to tipo.name,
    "delta" to delta,
    "quantidade" to quantidade,
    "localOrigemId" to localOrigemId,
    "localDestinoId" to localDestinoId,
    "custoUnitarioCentavos" to custoUnitarioCentavos,
    "precoUnitarioCentavos" to precoUnitarioCentavos,
    "lote" to lote,
    "validade" to validade?.let { Timestamp(Date(it)) },
    "vendaId" to vendaId,
    "pedidoId" to pedidoId,
    "inventarioId" to inventarioId,
    "uid" to autor.uid,
    "usuarioNome" to autor.nome,
    "criadoEm" to FieldValue.serverTimestamp(),
)
