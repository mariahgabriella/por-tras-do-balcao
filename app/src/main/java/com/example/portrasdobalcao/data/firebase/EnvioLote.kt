package com.example.portrasdobalcao.data.firebase

import com.example.portrasdobalcao.domain.ErroApp
import com.google.firebase.firestore.WriteBatch
import kotlinx.coroutines.flow.MutableSharedFlow

/*
 * O que faz: envia um lote de escritas sem esperar o servidor.
 * Por que existe: sem internet a Task só termina quando a conexão volta; esperar travaria a tela.
 * O que quebra se sumir: os repositórios ficam sem forma de gravar offline.
 */

// Grava no cache na hora. Se o servidor recusar depois, o erro vai para o canal global.
fun WriteBatch.enviar(erros: MutableSharedFlow<ErroApp>) {
    commit().addOnFailureListener { erros.tryEmit(MapeadorErro.de(it)) }
}
