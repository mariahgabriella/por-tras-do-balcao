package com.kaigang.balcao.data.firebase

import androidx.compose.material.icons.automirrored.outlined.List
import com.kaigang.balcao.domain.ErroApp
import com.kaigang.balcao.domain.model.Categoria
import com.kaigang.balcao.domain.repository.CategoriaRepository
import com.kaigang.balcao.util.normalizar
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.map

/*
 * O que faz: lê e grava categorias no Firestore.
 * Por que existe: implementa o repositório de categorias.
 * O que quebra se sumir: não há como listar categorias.
 */
class FirestoreCategoriaRepository(
    private val firestore: FirebaseFirestore,
    private val erros: MutableSharedFlow<ErroApp>,
) : CategoriaRepository {

    private fun categorias(lojaId: String) =
        firestore.collection("lojas").document(lojaId).collection("categorias")

    override fun observar(lojaId: String): Flow<List<Categoria>> =
        categorias(lojaId).comoFlow().map { consulta ->
            consulta.documents.map { doc ->
                Categoria(
                    id = doc.id,
                    nome = doc.getString("nome").orEmpty(),
                    nomeNormalizado = doc.getString("nomeNormalizado").orEmpty(),
                )
            }.sortedBy { it.nomeNormalizado }
        }

    override suspend fun criar(lojaId: String, nome: String): String {
        val referencia = categorias(lojaId).document()
        firestore.batch()
            .set(referencia, mapOf("nome" to nome, "nomeNormalizado" to normalizar(nome)))
            .enviar(erros)
        return referencia.id
    }

    override suspend fun renomear(lojaId: String, id: String, nome: String) {
        firestore.batch()
            .update(categorias(lojaId).document(id), mapOf("nome" to nome, "nomeNormalizado" to normalizar(nome)))
            .enviar(erros)
    }

    override suspend fun remover(lojaId: String, id: String) {
        firestore.batch().delete(categorias(lojaId).document(id)).enviar(erros)
    }
}
