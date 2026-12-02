package com.example.portrasdobalcao.data.firebase

import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.Movimento
import com.example.portrasdobalcao.domain.repository.MovimentoRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableSharedFlow

/*
 * O que faz: grava movimentos no Firestore.
 * Por que existe: implementa o repositório usado pelo AplicarMovimento.
 * O que quebra se sumir: o estoque não muda.
 */
class FirestoreMovimentoRepository(
    private val firestore: FirebaseFirestore,
    private val erros: MutableSharedFlow<ErroApp>,
) : MovimentoRepository {

    private fun loja(lojaId: String) = firestore.collection("lojas").document(lojaId)

    override suspend fun aplicar(lojaId: String, autor: Autor, movimentos: List<Movimento>): Resultado<Unit> {
        val lote = firestore.batch()
        movimentos.forEach { lote.adicionarMovimento(loja(lojaId), autor, it) }
        lote.enviar(erros)
        return Resultado.Sucesso(Unit)
    }
}
