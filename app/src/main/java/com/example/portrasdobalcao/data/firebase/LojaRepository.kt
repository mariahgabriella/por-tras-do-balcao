package com.example.portrasdobalcao.data.firebase

import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.ID_LOCAL_PADRAO
import com.example.portrasdobalcao.domain.model.Loja
import com.example.portrasdobalcao.domain.model.Papel
import com.example.portrasdobalcao.domain.model.UsuarioAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.cancellation.CancellationException

const val DIAS_PARADO_PADRAO = 60

/*
 * O que faz: cria, lê e edita a loja.
 * Por que existe: é a raiz de todos os dados na nuvem.
 * O que quebra se sumir: ninguém consegue criar ou editar uma loja.
 */
class LojaRepository(
    private val firestore: FirebaseFirestore,
    private val erros: MutableSharedFlow<ErroApp>,
) {
    private fun referencia(lojaId: String) = firestore.collection("lojas").document(lojaId)

    // Observa os dados da loja.
    fun observar(lojaId: String): Flow<Loja?> = referencia(lojaId).comoFlow().map { doc ->
        if (!doc.exists()) return@map null
        Loja(
            id = doc.id,
            nome = doc.getString("nome").orEmpty(),
            categoria = doc.getString("categoria").orEmpty(),
            diasParado = doc.getLong("diasParado")?.toInt() ?: DIAS_PARADO_PADRAO,
        )
    }

    // Cria a loja. Exige internet, por isso usa await(): as regras precisam ver loja e dono juntos.
    suspend fun criar(
        usuario: UsuarioAuth,
        nome: String,
        categoria: String,
        nomeLocalPadrao: String,
    ): Resultado<Unit> = try {
        val usuarioRef = firestore.collection("usuarios").document(usuario.uid)
        // Esta leitura falha sem internet, antes de qualquer escrita.
        usuarioRef.get(Source.SERVER).await()

        val loja = firestore.collection("lojas").document()
        firestore.batch()
            .set(
                loja,
                mapOf(
                    "nome" to nome,
                    "categoria" to categoria,
                    "donoUid" to usuario.uid,
                    "moeda" to "BRL",
                    "diasParado" to DIAS_PARADO_PADRAO,
                    "criadaEm" to FieldValue.serverTimestamp(),
                ),
            )
            .set(
                loja.collection("membros").document(usuario.uid),
                mapOf(
                    "papel" to Papel.DONO.name,
                    "nome" to usuario.nome,
                    "email" to usuario.email,
                    "entrouEm" to FieldValue.serverTimestamp(),
                ),
            )
            .set(usuarioRef, mapOf("lojaAtualId" to loja.id), SetOptions.merge())
            .commit()
            .await()

        // Segundo lote: a regra de "locais" só enxerga o dono depois que o primeiro foi gravado.
        firestore.batch()
            .set(
                loja.collection("locais").document(ID_LOCAL_PADRAO),
                mapOf("nome" to nomeLocalPadrao, "padrao" to true),
            )
            .enviar(erros)
        Resultado.Sucesso(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Resultado.Falha(MapeadorErro.de(e))
    }

    // Muda nome, categoria e os dias para um produto ser considerado parado. Funciona offline.
    fun atualizar(lojaId: String, nome: String, categoria: String, diasParado: Int) {
        firestore.batch()
            .update(
                referencia(lojaId),
                mapOf("nome" to nome, "categoria" to categoria, "diasParado" to diasParado),
            )
            .enviar(erros)
    }
}
