package com.example.portrasdobalcao.data.firebase

import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.UsuarioAuth
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.tasks.await
import java.util.Date
import kotlin.coroutines.cancellation.CancellationException

const val TAMANHO_CONVITE = 8

/*
 * O que faz: cuida dos membros da loja e dos códigos de convite.
 * Por que existe: permite que outras pessoas usem a mesma loja.
 * O que quebra se sumir: a tela Equipe e a entrada por convite param.
 */
class EquipeRepository(
    private val firestore: FirebaseFirestore,
    private val erros: MutableSharedFlow<ErroApp>,
) {

    private fun membros(lojaId: String) = firestore.collection("lojas").document(lojaId).collection("membros")

    private fun convite(codigo: String) = firestore.collection("convites").document(codigo)

    // Entra em uma loja pelo código. Exige internet porque as regras leem o convite.
    suspend fun entrarPorConvite(usuario: UsuarioAuth, codigo: String): Resultado<Unit> = try {
        val doc = convite(codigo).get(Source.SERVER).await()
        val lojaId = doc.getString("lojaId")
        val papel = doc.getString("papel")
        val expiraEm = doc.getTimestamp("expiraEm")
        if (lojaId == null || papel == null || expiraEm == null || expiraEm.toDate().before(Date())) {
            Resultado.Falha(ErroApp.Validacao(R.string.semloja_erro_convite))
        } else {
            val membro = mapOf(
                "papel" to papel,
                "convite" to codigo,
                "nome" to usuario.nome,
                "email" to usuario.email,
                "entrouEm" to FieldValue.serverTimestamp(),
            )
            firestore.batch()
                .set(membros(lojaId).document(usuario.uid), membro)
                .set(
                    firestore.collection("usuarios").document(usuario.uid),
                    mapOf("lojaAtualId" to lojaId),
                    SetOptions.merge(),
                )
                .commit()
                .await()
            Resultado.Sucesso(Unit)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Resultado.Falha(MapeadorErro.de(e))
    }
}
