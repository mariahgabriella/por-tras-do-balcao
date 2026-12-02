package com.example.portrasdobalcao.data.firebase

import com.example.portrasdobalcao.domain.ErroApp
import com.google.firebase.firestore.FirebaseFirestoreException

/*
 * O que faz: converte uma exceção do Firestore em um ErroApp.
 * Por que existe: o resto do app não precisa conhecer os códigos do Firebase.
 * O que quebra se sumir: os repositórios não conseguem informar por que falharam.
 */
object MapeadorErro {
    // Traduz os códigos que o app sabe explicar; o resto vira "desconhecido".
    fun de(e: Throwable): ErroApp = when ((e as? FirebaseFirestoreException)?.code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED -> ErroApp.SemPermissao
        FirebaseFirestoreException.Code.UNAVAILABLE -> ErroApp.SemConexao
        FirebaseFirestoreException.Code.NOT_FOUND -> ErroApp.NaoEncontrado
        else -> ErroApp.Desconhecido
    }
}
