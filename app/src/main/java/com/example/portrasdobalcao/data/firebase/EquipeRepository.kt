package com.example.portrasdobalcao.data.firebase

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.Membro
import com.example.portrasdobalcao.domain.model.Papel
import com.example.portrasdobalcao.domain.model.UsuarioAuth
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom
import java.util.Date
import kotlin.coroutines.cancellation.CancellationException

// Sem 0, O, 1 e I, que se confundem quando o código é digitado.
private const val ALFABETO_CONVITE = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
const val TAMANHO_CONVITE = 8
private const val VALIDADE_CONVITE_MS = 48L * 60 * 60 * 1000

/*
 * O que faz: cuida dos membros da loja e dos códigos de convite.
 * Por que existe: permite que outras pessoas usem a mesma loja.
 * O que quebra se sumir: a tela Equipe e a entrada por convite param.
 */
class EquipeRepository(
    private val firestore: FirebaseFirestore,
    private val erros: MutableSharedFlow<ErroApp>,
) {
    private val sorteio = SecureRandom()

    private fun membros(lojaId: String) = firestore.collection("lojas").document(lojaId).collection("membros")

    private fun convite(codigo: String) = firestore.collection("convites").document(codigo)

    // Lista os membros da loja.
    fun observarMembros(lojaId: String): Flow<List<Membro>> = membros(lojaId).comoFlow().map { consulta ->
        consulta.documents.mapNotNull { doc ->
            val papel = Papel.de(doc.getString("papel")) ?: return@mapNotNull null
            Membro(doc.id, doc.getString("nome").orEmpty(), doc.getString("email").orEmpty(), papel)
        }.sortedBy { it.papel }
    }

    // Troca o papel de um membro.
    fun mudarPapel(lojaId: String, uid: String, papel: Papel) {
        firestore.batch().update(membros(lojaId).document(uid), "papel", papel.name).enviar(erros)
    }

    // Tira o membro da loja.
    fun remover(lojaId: String, uid: String) {
        firestore.batch().delete(membros(lojaId).document(uid)).enviar(erros)
    }

    // A própria pessoa sai da loja: apaga o seu documento de membro e limpa a loja atual dela. Funciona offline.
    fun sairDaLoja(lojaId: String, uid: String) {
        firestore.batch()
            .delete(membros(lojaId).document(uid))
            .update(firestore.collection("usuarios").document(uid), "lojaAtualId", FieldValue.delete())
            .enviar(erros)
    }

    // Apaga o que o app guarda da pessoa: o documento de membro (se tiver loja) e o usuarios/{uid}.
    // Usa await() de propósito: a conta só pode ser excluída depois que isso foi confirmado no servidor.
    // As movimentações e vendas continuam, com o nome de quem as fez, porque o histórico é imutável.
    suspend fun apagarDadosDoUsuario(uid: String, lojaId: String?): Resultado<Unit> = try {
        val lote = firestore.batch()
        lojaId?.let { lote.delete(membros(it).document(uid)) }
        lote.delete(firestore.collection("usuarios").document(uid)).commit().await()
        Resultado.Sucesso(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Resultado.Falha(MapeadorErro.de(e))
    }

    // Cria um código de uso único que vale 48 horas e devolve o texto para o dono copiar.
    fun gerarConvite(lojaId: String, papel: Papel, criadoPor: String): String {
        val codigo = buildString {
            repeat(TAMANHO_CONVITE) { append(ALFABETO_CONVITE[sorteio.nextInt(ALFABETO_CONVITE.length)]) }
        }
        val dados = mapOf(
            "lojaId" to lojaId,
            "papel" to papel.name,
            "criadoPor" to criadoPor,
            "expiraEm" to Timestamp(Date(System.currentTimeMillis() + VALIDADE_CONVITE_MS)),
        )
        firestore.batch().set(convite(codigo), dados).enviar(erros)
        return codigo
    }

    // Invalida um código antes do prazo.
    fun apagarConvite(codigo: String) {
        firestore.batch().delete(convite(codigo)).enviar(erros)
    }

    // Entra em uma loja pelo código e gasta o convite. Exige internet porque as regras leem o convite.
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
                // Uso único: o código some junto com a entrada; as regras só deixam apagar se a entrada valer.
                .delete(convite(codigo))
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
