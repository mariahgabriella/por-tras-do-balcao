package com.example.portrasdobalcao.data.firebase

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.model.Local
import com.example.portrasdobalcao.domain.repository.LocalRepository
import com.example.portrasdobalcao.util.normalizar
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.map

/*
 * O que faz: lê e grava os locais no Firestore.
 * Por que existe: implementa o repositório de locais.
 * O que quebra se sumir: o estoque por local para de funcionar.
 */
class FirestoreLocalRepository(
    private val firestore: FirebaseFirestore,
    private val erros: MutableSharedFlow<ErroApp>,
) : LocalRepository {

    private fun locais(lojaId: String) = firestore.collection("lojas").document(lojaId).collection("locais")

    override fun observar(lojaId: String): Flow<List<Local>> =
        locais(lojaId).comoFlow().map { consulta ->
            consulta.documents
                .map { Local(it.id, it.getString("nome").orEmpty(), it.getBoolean("padrao") ?: false) }
                .sortedWith(compareByDescending<Local> { it.padrao }.thenBy { normalizar(it.nome) })
        }

    // O id é gerado pelo Firestore, então nunca tem ponto (ele entra em caminho de campo).
    override fun criar(lojaId: String, nome: String) {
        firestore.batch()
            .set(locais(lojaId).document(), mapOf("nome" to nome, "padrao" to false))
            .enviar(erros)
    }

    override fun renomear(lojaId: String, id: String, nome: String) {
        firestore.batch().update(locais(lojaId).document(id), "nome", nome).enviar(erros)
    }

    override fun remover(lojaId: String, id: String) {
        firestore.batch().delete(locais(lojaId).document(id)).enviar(erros)
    }
}
