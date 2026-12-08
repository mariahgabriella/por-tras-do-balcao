package com.example.portrasdobalcao.data.firebase

import androidx.annotation.StringRes
import com.example.portrasdobalcao.domain.ErroApp
import com.google.firebase.firestore.WriteBatch
import kotlinx.coroutines.flow.MutableSharedFlow

/*
 * O que faz: envia um lote de escritas sem esperar o servidor.
 * Por que existe: sem internet a Task só termina quando a conexão volta; esperar travaria a tela.
 * O que quebra se sumir: os repositórios ficam sem forma de gravar offline.
 */

// Grava no cache na hora. Se o servidor recusar depois, o erro vai para o canal global.
// Com "mensagemFalha", a pessoa vê um texto próprio da operação em vez do erro genérico.
fun WriteBatch.enviar(erros: MutableSharedFlow<ErroApp>, @StringRes mensagemFalha: Int? = null) {
    commit().addOnFailureListener {
        erros.tryEmit(mensagemFalha?.let { texto -> ErroApp.Validacao(texto) } ?: MapeadorErro.de(it))
    }
}
