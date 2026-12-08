package com.example.portrasdobalcao.data.firebase

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.model.Fornecedor
import com.example.portrasdobalcao.domain.repository.FornecedorRepository
import com.example.portrasdobalcao.util.normalizar
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.map

/*
 * O que faz: lê e grava fornecedores no Firestore.
 * Por que existe: implementa o repositório de fornecedores.
 * O que quebra se sumir: o cadastro não é salvo.
 */
class FirestoreFornecedorRepository(
    private val firestore: FirebaseFirestore,
    private val erros: MutableSharedFlow<ErroApp>,
) : FornecedorRepository {

    private fun fornecedores(lojaId: String) =
        firestore.collection("lojas").document(lojaId).collection("fornecedores")

    override fun observarTodos(lojaId: String): Flow<List<Fornecedor>> =
        fornecedores(lojaId).comoFlow().map { consulta ->
            consulta.documents
                .map {
                    Fornecedor(
                        id = it.id,
                        nome = it.getString("nome").orEmpty(),
                        telefone = it.getString("telefone").orEmpty(),
                        email = it.getString("email").orEmpty(),
                        documento = it.getString("documento").orEmpty(),
                        ativo = it.getBoolean("ativo") ?: true,
                    )
                }
                .sortedBy { normalizar(it.nome) }
        }

    override fun salvar(lojaId: String, fornecedor: Fornecedor) {
        val colecao = fornecedores(lojaId)
        val referencia = if (fornecedor.id.isEmpty()) colecao.document() else colecao.document(fornecedor.id)
        firestore.batch()
            .set(
                referencia,
                mapOf(
                    "nome" to fornecedor.nome,
                    "telefone" to fornecedor.telefone,
                    "email" to fornecedor.email,
                    "documento" to fornecedor.documento,
                    "ativo" to fornecedor.ativo,
                ),
            )
            .enviar(erros)
    }

    override fun arquivar(lojaId: String, id: String) {
        firestore.batch().update(fornecedores(lojaId).document(id), "ativo", false).enviar(erros)
    }
}
