package com.example.portrasdobalcao.data.firebase

import com.example.portrasdobalcao.domain.model.Autor
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.WriteBatch

/*
 * O que faz: coloca em um lote um registro de mudança de custo.
 * Por que existe: edição de produto e recebimento gravam o mesmo histórico.
 * O que quebra se sumir: as mudanças de custo deixam de ser registradas.
 */
fun WriteBatch.adicionarHistoricoCusto(produto: DocumentReference, autor: Autor, custoCentavos: Long) {
    set(
        produto.collection("historicoCusto").document(),
        mapOf(
            "precoCustoCentavos" to custoCentavos,
            "uid" to autor.uid,
            "criadoEm" to FieldValue.serverTimestamp(),
        ),
    )
}
