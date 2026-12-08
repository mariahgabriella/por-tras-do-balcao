package com.example.portrasdobalcao.data.firebase

import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/*
 * O que faz: transforma uma consulta ou um documento do Firestore em Flow.
 * Por que existe: a tela se atualiza sozinha, inclusive com o cache quando não há internet.
 * O que quebra se sumir: nenhum repositório do Firestore consegue observar dados.
 */

// Escuta uma consulta e para de escutar quando ninguém mais observa (senão a leitura vaza).
fun Query.comoFlow(): Flow<QuerySnapshot> = callbackFlow {
    val registro = addSnapshotListener { snap, erro ->
        if (erro != null) {
            close(erro)
            return@addSnapshotListener
        }
        if (snap != null) trySend(snap)
    }
    awaitClose { registro.remove() }
}

// A mesma coisa, para um documento só.
fun DocumentReference.comoFlow(): Flow<DocumentSnapshot> = callbackFlow {
    val registro = addSnapshotListener { snap, erro ->
        if (erro != null) {
            close(erro)
            return@addSnapshotListener
        }
        if (snap != null) trySend(snap)
    }
    awaitClose { registro.remove() }
}
